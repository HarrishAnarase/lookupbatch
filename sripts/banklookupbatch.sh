#!/usr/bin/env bash

echo "Executing EDP Bank Lookup Script"

# Load environment variables
SCRIPT_DIR="$(cd -- "$(dirname "$(command -v -- "$0")")" && pwd -P)"
source "${SCRIPT_DIR}/setenv-batch.sh"

echo "Determine user and country"
OWNER_USER=$(id | cut -d "(" -f2 | cut -d")" -f1)

# Derive country code
COUNTRY_CODE_LOWER=$(echo "${OWNER_USER}" | cut -c7-8)
COUNTRY_CODE=$(echo "${COUNTRY_CODE_LOWER}" | tr '[:lower:]' '[:upper:]')

echo "Country code derived is ${COUNTRY_CODE}"

export JAVA_HOME=${java_bin_17}
export BATCH_HOME=${base_dir}/batch

echo "Batch home is set to ${BATCH_HOME}"

# Run Spring Batch job
"${JAVA_HOME}/java" -jar \
    -Dspring.config.location=file:"${BATCH_HOME}/conf/cewbanklookupbatch/application.properties" \
    -Dspring.config.import=classpath:eai.yml \
    -Dbatchlogdir=file:"${BATCH_HOME}/Logs" \
    -Dbatchappname=cewbanklookupbatch \
    -Dbatchlogmaxhistory=7 \
    -Dbatchlogmaxfilesize=10MB \
    -Dbatchlogtotalsizecap=100MB \
    "${BATCH_HOME}/cew-bank-lookup-batch-1.0.0.jar" \
    --job-config-file="${BATCH_HOME}/conf/cewbanklookupbatch/jobs.xml"

RC=$?

# Validate job result
if [ $RC -eq 0 ]; then
    echo "Batch job successful with RC=${RC}"
else
    echo "Batch job failed with RC=${RC}"
    exit 1
fi
