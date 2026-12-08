#!/usr/bin/env bash
export PMS_PROJECT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

export PMS_SERVER_PORT="${PMS_SERVER_PORT:-8090}"
export PMS_FRONTEND_PORT="${PMS_FRONTEND_PORT:-8091}"
export PMS_DB_PORT="${PMS_DB_PORT:-3308}"

export PMS_DB_NAME="${PMS_DB_NAME:-pump_marketing_2026}"
export PMS_DB_USER="${PMS_DB_USER:-root}"
export PMS_DB_PASSWORD="${PMS_DB_PASSWORD:-}"
export PMS_DB_URL="${PMS_DB_URL:-jdbc:mysql://127.0.0.1:${PMS_DB_PORT}/${PMS_DB_NAME}?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false}"

export PMS_RUNTIME_DIR="$PMS_PROJECT_DIR/.runtime"
export PMS_MYSQL_HOME="${PMS_MYSQL_HOME:-/opt/homebrew/opt/mysql}"
export PMS_MYSQL_DATA="$PMS_RUNTIME_DIR/mysql"
export PMS_MYSQL_SOCK="/tmp/pms_mysql_${PMS_DB_PORT}.sock"
export PMS_MYSQL_PID="$PMS_RUNTIME_DIR/mysql.pid"
export PMS_MYSQL_LOG="$PMS_RUNTIME_DIR/mysql.log"
export PMS_UPLOAD_DIR="${PMS_UPLOAD_DIR:-$PMS_PROJECT_DIR/uploads}"
export PMS_MYSQL_LIBS="${PMS_MYSQL_LIBS:-/opt/homebrew/Cellar/protobuf/33.4_1/lib:/opt/homebrew/Cellar/abseil/20260107.1/lib}"
export PMS_JAR="$PMS_PROJECT_DIR/target/PumpMarketingServiceSystem.jar"

mysql_cli() {
  "$PMS_MYSQL_HOME/bin/mysql" --protocol=TCP -h127.0.0.1 -P"$PMS_DB_PORT" \
    -u"$PMS_DB_USER" ${PMS_DB_PASSWORD:+--password="$PMS_DB_PASSWORD"} "$@"
}
