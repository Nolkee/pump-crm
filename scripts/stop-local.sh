#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/env.sh"

for name in frontend backend; do
  pidfile="$PMS_RUNTIME_DIR/${name}.pid"
  if [[ -f "$pidfile" ]]; then
    pid="$(cat "$pidfile")"
    kill "$pid" 2>/dev/null || true
    rm -f "$pidfile"
    echo "已停止 ${name} (PID=${pid})"
  fi
done

if [[ -f "$PMS_MYSQL_PID" ]]; then
  "$PMS_MYSQL_HOME/bin/mysqladmin" --protocol=TCP -h127.0.0.1 -P"$PMS_DB_PORT" -u"$PMS_DB_USER" shutdown 2>/dev/null || kill "$(cat "$PMS_MYSQL_PID")" 2>/dev/null || true
  rm -f "$PMS_MYSQL_PID" "$PMS_MYSQL_SOCK"
  echo "已停止隔离 MySQL (:${PMS_DB_PORT})"
fi
