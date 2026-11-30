#!/usr/bin/env bash
set -euo pipefail
# Start Flowable UI 6.8.1 (exploded flowable-ui.war) against GaussDB M mode.
#
# Prereqs:
#   1. ui/adapter.jar and the GaussDB JDBC driver are in $UI_HOME/WEB-INF/lib
#   2. sql/ui-6.8.1-m/liquibase-meta.sql was executed once in the target DB
#   3. The 45 engine tables exist, or the DB is lctn=0 and you let Flowable
#      create them on first start
#
# Environment:
#   UI_HOME      exploded war directory   (default ./flowable-ui)
#   DB_HOST      GaussDB host             (default 127.0.0.1)
#   DB_PORT      GaussDB port             (default 6432)
#   DB_NAME      database name            (default flowable_ui_m)
#   DB_USER      database user            (default admin)
#   DB_PASSWORD  database password        (required)
#   PORT         HTTP port                (default 18091)
UI_HOME=${UI_HOME:-./flowable-ui}
DB_HOST=${DB_HOST:-127.0.0.1}
DB_PORT=${DB_PORT:-6432}
DB_NAME=${DB_NAME:-flowable_ui_m}
DB_USER=${DB_USER:-admin}
DB_PASSWORD=${DB_PASSWORD:?set DB_PASSWORD}
PORT=${PORT:-18091}

exec java -cp "$UI_HOME/WEB-INF/classes:$UI_HOME/WEB-INF/lib/*:$UI_HOME/WEB-INF/lib-provided/*" \
  org.flowable.ui.application.FlowableUiApplication \
  --server.port="$PORT" \
  --spring.datasource.driver-class-name=com.huawei.gaussdb.jdbc.Driver \
  --spring.datasource.url="jdbc:gaussdb://$DB_HOST:$DB_PORT/$DB_NAME" \
  --spring.datasource.username="$DB_USER" \
  --spring.datasource.password="$DB_PASSWORD" \
  --spring.datasource.hikari.connection-test-query="select 1"