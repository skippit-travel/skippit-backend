#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p .plans/scratch
./mvnw -q -DskipTests clean compile dependency:build-classpath -Dmdep.outputFile=.plans/scratch/storage-classpath
exec java -cp "target/classes:$(cat .plans/scratch/storage-classpath)" com.skippit.service.file.storage.StorageTool "$@"
