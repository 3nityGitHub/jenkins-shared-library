#!/usr/bin/env bash
set -euo pipefail
VERSION="$1"; REGISTRY="$2"; COMPOSE_URL="$3"; R=eu-west-2
APP=/opt/java-mysql-app; P=/talium/java-mysql-app
mkdir -p "$APP" && cd "$APP"
trap 'rm -f .env.new docker-compose.new.yaml' EXIT   # a failed deploy leaves no trace
aws ecr get-login-password --region $R | docker login --username AWS --password-stdin "$REGISTRY"
curl -fsSL "$COMPOSE_URL" -o docker-compose.new.yaml
get() { aws ssm get-parameter --region $R --with-decryption --name "$P/$1" --query Parameter.Value --output text; }
umask 077
cat > .env.new <<ENV
REGISTRY=$REGISTRY
APP_TAG=$VERSION
DB_USER=$(get DB_USER)
DB_PWD=$(get DB_PWD)
DB_NAME=$(get DB_NAME)
MYSQL_ROOT_PASSWORD=$(get MYSQL_ROOT_PASSWORD)
ENV
# 1. Verify: pull using the NEW files. If the image doesn't exist, stop here.
docker compose -f docker-compose.new.yaml --env-file .env.new pull -q
# 2. Promote: only now replace the live files
mv docker-compose.new.yaml docker-compose.yaml
mv .env.new .env
docker compose up -d
for i in $(seq 1 30); do
  if curl -fs -o /dev/null http://localhost:8080; then echo "DEPLOYED $VERSION - healthy"; docker compose ps; exit 0; fi
  sleep 5
done
echo "UNHEALTHY $VERSION after 150s"; docker compose ps; docker compose logs --tail 40 java-app; exit 1
