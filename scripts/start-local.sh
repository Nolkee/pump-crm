#!/usr/bin/env bash
set -euo pipefail
source "$(dirname "$0")/env.sh"
cd "$PMS_PROJECT_DIR"
mkdir -p "$PMS_RUNTIME_DIR" "$PMS_UPLOAD_DIR"

echo "==> [1/4] 检查隔离 MySQL (127.0.0.1:${PMS_DB_PORT})"
if ! "$PMS_MYSQL_HOME/bin/mysqladmin" --protocol=TCP -h127.0.0.1 -P"$PMS_DB_PORT" -u"$PMS_DB_USER" ping >/dev/null 2>&1; then
  if [[ ! -d "$PMS_MYSQL_DATA/mysql" ]]; then
    echo "    首次初始化 MySQL 数据目录..."
    env DYLD_LIBRARY_PATH="$PMS_MYSQL_LIBS" "$PMS_MYSQL_HOME/bin/mysqld" --no-defaults \
      --initialize-insecure --basedir="$PMS_MYSQL_HOME" --datadir="$PMS_MYSQL_DATA"
  fi
  env DYLD_LIBRARY_PATH="$PMS_MYSQL_LIBS" "$PMS_MYSQL_HOME/bin/mysqld" --no-defaults \
    --basedir="$PMS_MYSQL_HOME" --datadir="$PMS_MYSQL_DATA" \
    --port="$PMS_DB_PORT" --bind-address=127.0.0.1 --mysqlx=0 \
    --socket="$PMS_MYSQL_SOCK" --pid-file="$PMS_MYSQL_PID" \
    --log-error="$PMS_MYSQL_LOG" --daemonize
  for _ in $(seq 1 30); do
    "$PMS_MYSQL_HOME/bin/mysqladmin" --protocol=TCP -h127.0.0.1 -P"$PMS_DB_PORT" -u"$PMS_DB_USER" ping >/dev/null 2>&1 && break
    sleep 1
  done
fi
mysql_cli -e "CREATE DATABASE IF NOT EXISTS \`${PMS_DB_NAME}\` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
echo "    MySQL 就绪: ${PMS_DB_NAME}"

echo "==> [2/4] 构建 Spring Boot 可执行包"
NEED_BUILD=0
if [[ ! -f "$PMS_JAR" || "${1:-}" == "--rebuild" ]]; then
  NEED_BUILD=1
elif [[ -n "$(find src pom.xml -type f -newer "$PMS_JAR" 2>/dev/null | head -n 1)" ]]; then
  NEED_BUILD=1
fi
if [[ "$NEED_BUILD" == "1" ]]; then
  find target -name '._*' -delete 2>/dev/null || true
  mvn -q -DskipTests package
fi
echo "    构建产物: $PMS_JAR"

echo "==> [3/4] 启动 Spring Boot 后端 (:${PMS_SERVER_PORT})"
if ! curl -fsS --noproxy '*' "http://127.0.0.1:${PMS_SERVER_PORT}/api/health" >/dev/null 2>&1; then
  PMS_DB_URL="$PMS_DB_URL" PMS_DB_USER="$PMS_DB_USER" PMS_DB_PASSWORD="$PMS_DB_PASSWORD" \
  PMS_UPLOAD_DIR="$PMS_UPLOAD_DIR" PMS_SERVER_PORT="$PMS_SERVER_PORT" \
  python3 - <<'PY'
import os, subprocess
root = os.environ['PMS_PROJECT_DIR']
log = open(os.path.join(root, '.runtime', 'backend.log'), 'ab')
p = subprocess.Popen(
    ['java', '-jar', os.environ['PMS_JAR'], '--server.port=' + os.environ['PMS_SERVER_PORT']],
    cwd=root, stdin=subprocess.DEVNULL, stdout=log, stderr=log,
    start_new_session=True, env=dict(os.environ))
open(os.path.join(root, '.runtime', 'backend.pid'), 'w').write(str(p.pid))
PY
  for _ in $(seq 1 40); do
    curl -fsS --noproxy '*' "http://127.0.0.1:${PMS_SERVER_PORT}/api/health" >/dev/null 2>&1 && break
    sleep 1
  done
fi
curl -fsS --noproxy '*' "http://127.0.0.1:${PMS_SERVER_PORT}/api/health"
echo

echo "==> [4/4] 启动 Vue 3 前端静态站点 (:${PMS_FRONTEND_PORT})"
if ! curl -fsS --noproxy '*' "http://127.0.0.1:${PMS_FRONTEND_PORT}/" >/dev/null 2>&1; then
  python3 - <<'PY'
import os, subprocess
root = os.environ['PMS_PROJECT_DIR']
log = open(os.path.join(root, '.runtime', 'frontend.log'), 'ab')
p = subprocess.Popen(
    ['python3', '-m', 'http.server', os.environ['PMS_FRONTEND_PORT'], '--bind', '0.0.0.0'],
    cwd=os.path.join(root, 'frontend'), stdin=subprocess.DEVNULL, stdout=log, stderr=log,
    start_new_session=True)
open(os.path.join(root, '.runtime', 'frontend.pid'), 'w').write(str(p.pid))
PY
  sleep 1
fi

printf '\n========== 重庆水泵厂营销及服务一体化管理系统已启动 ==========\n'
printf '前端地址 : http://127.0.0.1:%s/\n' "$PMS_FRONTEND_PORT"
printf '后端健康 : http://127.0.0.1:%s/api/health\n' "$PMS_SERVER_PORT"
printf '数据库   : mysql://127.0.0.1:%s/%s\n' "$PMS_DB_PORT" "$PMS_DB_NAME"
printf '演示账号 : admin / manager / sales / service (密码均为 123456)\n'
printf '停止服务 : bash scripts/stop-local.sh\n'
printf '============================================================\n'
