# Changelog

All notable changes to QBit Standard Process Trace will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

### Added
- `createDate` and `modifyDate` (`DATE_TIME`, not editable, maintained by QQQ's `CREATE_DATE` and `MODIFY_DATE`
  behaviors) on every table: `processTrace`, `processTraceSummaryLine`, `processTraceSummaryLineRecordInt` and
  `processTraceBackendActivityStats`. All writes go through QQQ's own insert and update actions.

### Upgrade notes
- This QBit ships no schema. A host that writes its own migrations must add the two columns to each table before
  deploying this release. On PostgreSQL, one block per table (shown for `process_trace`; repeat for
  `process_trace_summary_line`, `process_trace_summary_line_record_int` and, when backend activity stats are
  enabled, `process_trace_backend_activity_stats`):
  `ALTER TABLE process_trace ADD COLUMN IF NOT EXISTS create_date TIMESTAMP DEFAULT now();` and
  `ALTER TABLE process_trace ADD COLUMN IF NOT EXISTS modify_date TIMESTAMP DEFAULT now();`
  Nullable with a `now()` default is a metadata-only change on PostgreSQL 11 and later, and is safe while the previous
  release is still running against the same database. Use `"createDate"` and `"modifyDate"` as column names if the
  host does not derive snake_case backend names.

### Added (earlier)
- Comprehensive README documentation following QQQ sub repo standards
- Standard GitHub files (LICENSE, CHANGELOG, CONTRIBUTING, SECURITY, CODE_OF_CONDUCT)
- Proper project structure and documentation

### Changed
- Build the local 0.3.0-RC.5 candidate against QQQ 4.3.0-RC.1 with `qbit-build-parent` 3.0.0-RC.1. Publishing remains disabled.
- Use camel case for the mutable cleanup settings while keeping the existing setters.
- Updated README to follow QQQ framework standards
- Improved project documentation and structure
- Enhanced GitHub repository setup

## [0.30.0-SNAPSHOT] - 2024-01-XX

### Added
- Initial QBit implementation for user role permissions
- Database schema for users, roles, and permissions
- Java classes for User, Role, Permission, UserRole, and RolePermission
- Integration with QQQ Backend Core framework
- H2 database support for testing
- JUnit 5 test framework integration
- AssertJ assertions for testing
- Checkstyle configuration for code quality

### Changed
- Initial public release of QBit User Role Permissions
- Established QBit development standards
- Created modular architecture for permission management

---

## 📚 For Detailed Information

**📖 [Complete Documentation Wiki](https://github.com/Kingsrook/qqq/wiki)** - Start here for comprehensive guides
- **[🏠 Home](https://github.com/Kingsrook/qqq/wiki/Home)** - Project overview and quick start
- **[🚀 Release Flow](https://github.com/Kingsrook/qqq/wiki/Release-Flow)** - Detailed release process
- **[🏷️ Changelog & Tagging](https://github.com/Kingsrook/qqq/wiki/Changelog-and-Tagging)** - Commit conventions and release notes
- **[🔧 Developer Onboarding](https://github.com/Kingsrook/qqq/wiki/Developer-Onboarding)** - Setup and contribution guide

## 🔄 Version Compatibility

QBit User Role Permissions follows semantic versioning:
- **MAJOR** versions may contain breaking changes
- **MINOR** versions add new functionality (backward compatible)
- **PATCH** versions contain bug fixes (backward compatible)

For detailed compatibility information, see [QQQ Compatibility Matrix](https://github.com/Kingsrook/qqq/wiki/Compatibility-Matrix).

---

**Thank you for using QBit User Role Permissions!** 🚀
