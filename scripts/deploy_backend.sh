#!/usr/bin/env bash
set -euo pipefail

# 用途: 构建并启动后端服务
# 示例:
#   APP_PROFILE=vm APP_PORT=8080 bash scripts/deploy_backend.sh

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
BACKEND_DIR="$PROJECT_ROOT/backend"

APP_NAME="${APP_NAME:-hr-datacenter}"
APP_PROFILE="${APP_PROFILE:-vm}"
APP_PORT="${APP_PORT:-8080}"
JAVA_OPTS="${JAVA_OPTS:--Xms512m -Xmx1024m}"
LOG_DIR="${LOG_DIR:-/opt/hrdatacenter/logs}"
RUN_DIR="${RUN_DIR:-/opt/hrdatacenter/run}"
SKIP_TESTS="${SKIP_TESTS:-true}"

mkdir -p "$LOG_DIR" "$RUN_DIR"

if [[ ! -d "$BACKEND_DIR" ]]; then
  echo "[deploy_backend] backend dir not found: $BACKEND_DIR" >&2
  exit 1
fi

cd "$BACKEND_DIR"

echo "[deploy_backend] building backend ..."
if [[ "$SKIP_TESTS" == "true" ]]; then
  mvn clean package -DskipTests
else
  mvn clean package
fi

JAR_PATH="$(ls target/*.jar | head -n 1)"
if [[ -z "${JAR_PATH:-}" ]]; then
  echo "[deploy_backend] jar not found in target/" >&2
  exit 1
fi

PID_FILE="$RUN_DIR/${APP_NAME}.pid"
LOG_FILE="$LOG_DIR/${APP_NAME}.log"

if [[ -f "$PID_FILE" ]]; then
  OLD_PID="$(cat "$PID_FILE" || true)"
  if [[ -n "${OLD_PID:-}" ]] && kill -0 "$OLD_PID" 2>/dev/null; then
    echo "[deploy_backend] stopping old process pid=$OLD_PID"
    kill "$OLD_PID" || true
    sleep 3
  fi
fi

echo "[deploy_backend] starting backend ..."
nohup java $JAVA_OPTS -jar "$JAR_PATH" \
  --server.port="$APP_PORT" \
  --spring.profiles.active="$APP_PROFILE" \
  > "$LOG_FILE" 2>&1 &

NEW_PID=$!
echo "$NEW_PID" > "$PID_FILE"

echo "[deploy_backend] started pid=$NEW_PID"
echo "[deploy_backend] log_file=$LOG_FILE"
echo "[deploy_backend] health_check=http://127.0.0.1:${APP_PORT}/api/system/runtime/profile"
