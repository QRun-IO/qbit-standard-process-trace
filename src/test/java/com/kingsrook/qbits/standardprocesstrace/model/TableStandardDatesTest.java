/*
 * Copyright (c) 2021-2025 Kingsrook, LLC
 * SPDX-License-Identifier: Apache-2.0
 */

/*
 * QQQ - Low-code Application Framework for Engineers.
 * Copyright (C) 2021-2025.  Kingsrook, LLC
 * 651 N Broad St Ste 205 # 6917 | Middletown DE 19709 | United States
 * contact@kingsrook.com
 * https://github.com/Kingsrook/
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.kingsrook.qbits.standardprocesstrace.model;


import java.time.Instant;
import java.util.List;
import com.kingsrook.qbits.standardprocesstrace.BaseTest;
import com.kingsrook.qbits.standardprocesstrace.StandardProcessTraceQBitProducer;
import com.kingsrook.qbits.standardprocesstrace.StandardProcessTraceTestApplication;
import com.kingsrook.qqq.backend.core.actions.processes.QProcessCallbackFactory;
import com.kingsrook.qqq.backend.core.actions.processes.RunProcessAction;
import com.kingsrook.qqq.backend.core.actions.tables.InsertAction;
import com.kingsrook.qqq.backend.core.actions.tables.QueryAction;
import com.kingsrook.qqq.backend.core.actions.tables.UpdateAction;
import com.kingsrook.qqq.backend.core.context.QContext;
import com.kingsrook.qqq.backend.core.model.actions.processes.RunProcessInput;
import com.kingsrook.qqq.backend.core.model.actions.tables.insert.InsertInput;
import com.kingsrook.qqq.backend.core.model.actions.tables.query.QQueryFilter;
import com.kingsrook.qqq.backend.core.model.actions.tables.update.UpdateInput;
import com.kingsrook.qqq.backend.core.model.data.QRecord;
import com.kingsrook.qqq.backend.core.model.metadata.fields.DynamicDefaultValueBehavior;
import com.kingsrook.qqq.backend.core.model.metadata.fields.QFieldMetaData;
import com.kingsrook.qqq.backend.core.model.metadata.fields.QFieldType;
import com.kingsrook.qqq.backend.core.model.metadata.tables.QTableMetaData;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;


/*******************************************************************************
 * Tests that every table this QBit declares follows the table standard: a
 * createDate and a modifyDate, maintained by QQQ's own insert and update actions.
 * (This QBit has no write path of its own that bypasses those actions.)
 *******************************************************************************/
class TableStandardDatesTest extends BaseTest
{

   /***************************************************************************
    *
    ***************************************************************************/
   private List<QTableMetaData> getQBitTables()
   {
      String qBitName = new StandardProcessTraceQBitProducer().getQBitMetaData().getName();
      return (QContext.getQInstance().getTables().values().stream()
         .filter(t -> qBitName.equals(t.getSourceQBitName()))
         .toList());
   }



   /***************************************************************************
    *
    ***************************************************************************/
   @Test
   void testEveryTableDeclaresStandardDates()
   {
      List<QTableMetaData> tables = getQBitTables();
      assertThat(tables).extracting(QTableMetaData::getName).contains(
         ProcessTrace.TABLE_NAME,
         ProcessTraceSummaryLine.TABLE_NAME,
         ProcessTraceSummaryLineRecordInt.TABLE_NAME,
         ProcessTraceBackendActivityStats.TABLE_NAME);

      for(QTableMetaData table : tables)
      {
         QFieldMetaData createDate = table.getField("createDate");
         assertThat(createDate.getType()).as(table.getName() + ".createDate").isEqualTo(QFieldType.DATE_TIME);
         assertThat(createDate.getIsEditable()).as(table.getName() + ".createDate editable").isFalse();
         assertThat(createDate.getBehaviors()).as(table.getName() + ".createDate behaviors").contains(DynamicDefaultValueBehavior.CREATE_DATE);

         QFieldMetaData modifyDate = table.getField("modifyDate");
         assertThat(modifyDate.getType()).as(table.getName() + ".modifyDate").isEqualTo(QFieldType.DATE_TIME);
         assertThat(modifyDate.getIsEditable()).as(table.getName() + ".modifyDate editable").isFalse();
         assertThat(modifyDate.getBehaviors()).as(table.getName() + ".modifyDate behaviors").contains(DynamicDefaultValueBehavior.MODIFY_DATE);
      }
   }



   /***************************************************************************
    * run a traced process, which writes all of this QBit's tables, and check the
    * dates that came out; then update a trace, and check that modifyDate moves
    * but createDate does not.
    ***************************************************************************/
   @Test
   void testDatesWrittenByTracerAndMovedByUpdate() throws Exception
   {
      new InsertAction().execute(new InsertInput(StandardProcessTraceTestApplication.TABLE_NAME_PERSON).withRecords(List.of(
         new QRecord().withValue("id", 100).withValue("firstName", "Homer").withValue("lastName", "Simpson"),
         new QRecord().withValue("id", 102).withValue("firstName", "Mr.").withValue("lastName", "Burns"))));

      RunProcessInput input = new RunProcessInput();
      input.setProcessName(StandardProcessTraceTestApplication.PROCESS_NAME_PLACE_ORDERS);
      input.setCallback(QProcessCallbackFactory.forFilter(new QQueryFilter()));
      input.setFrontendStepBehavior(RunProcessInput.FrontendStepBehavior.SKIP);
      new RunProcessAction().execute(input);

      for(String tableName : List.of(ProcessTrace.TABLE_NAME, ProcessTraceSummaryLine.TABLE_NAME, ProcessTraceSummaryLineRecordInt.TABLE_NAME, ProcessTraceBackendActivityStats.TABLE_NAME))
      {
         List<QRecord> records = QueryAction.execute(tableName, new QQueryFilter());
         assertThat(records).as(tableName).isNotEmpty();
         for(QRecord record : records)
         {
            assertThat(record.getValueInstant("createDate")).as(tableName + ".createDate").isNotNull();
            assertThat(record.getValueInstant("modifyDate")).as(tableName + ".modifyDate").isNotNull();
         }
      }

      QRecord trace         = QueryAction.execute(ProcessTrace.TABLE_NAME, new QQueryFilter()).get(0);
      Instant createDate    = trace.getValueInstant("createDate");
      Instant oldModifyDate = trace.getValueInstant("modifyDate");
      assertThat(oldModifyDate).isAfterOrEqualTo(createDate);

      Thread.sleep(20);
      new UpdateAction().execute(new UpdateInput(ProcessTrace.TABLE_NAME)
         .withRecord(new ProcessTrace().withId(trace.getValueLong("id")).withRecordCount(99).toQRecordOnlyChangedFields(true)));

      QRecord updated = QueryAction.execute(ProcessTrace.TABLE_NAME, new QQueryFilter()).get(0);
      assertThat(updated.getValueInstant("createDate")).isEqualTo(createDate);
      assertThat(updated.getValueInstant("modifyDate")).isAfter(oldModifyDate);
   }

}
