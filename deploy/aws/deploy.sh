#!/bin/bash
# Reads the database password from Parameter Store and starts the stack.
# The password is passed through the environment and never written to a file.
set -euo pipefail
cd "$(dirname "$0")/../.."

: "${AWS_REGION:?set AWS_REGION}"
DB_PASSWORD_PARAMETER="${DB_PASSWORD_PARAMETER:-/jdscanner/db-password}"

DB_PASSWORD="$(aws ssm get-parameter --region "$AWS_REGION" --name "$DB_PASSWORD_PARAMETER" \
  --with-decryption --query Parameter.Value --output text)"
export DB_PASSWORD

docker compose -f docker-compose.yml -f deploy/aws/docker-compose.aws.yml up -d --build
