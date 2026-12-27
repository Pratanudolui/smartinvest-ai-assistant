#!/usr/bin/env bash
# Splits the finished project into logical commits. Run once, in Git Bash.
set -e
[ -d .git ] && { echo "Already a git repo. Stopping."; exit 1; }
git init -b main
c() { m="$1"; shift; git add "$@"; git commit -m "$m"; }
c "Set up Maven project" pom.xml mvnw.cmd .gitignore
c "Add deterministic calculator and advisor" src/main/java/in/smartinvest/core
c "Add unit tests for limits, risk and exit rules" src/test
c "Add database, migrations and REST API" docker-compose.yml src/main/resources/application.yml src/main/resources/db src/main/java
c "Add web dashboard" src/main/resources/static
c "Add documentation" README.md AI_USAGE_NOTE.md COMMIT_PLAN.sh
git status --short
