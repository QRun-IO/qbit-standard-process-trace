# qbit-standard-process-trace

Level: Installed by others

## Before editing

Read [README.md](README.md) for setup and conventions on this branch.

## Where to work

Start in `src/`. Check dependencies and build plugins in `pom.xml`.
Check downstream compatibility before changing a public interface or a managed dependency.

## Checks

Run `mvn verify` from the Maven project root.
Run `git diff --check` and report failed or skipped checks, including any missing prerequisites.

## Differences

This branch has no root Maven wrapper. Check its Maven and JDK requirements before building.
