#!/usr/bin/env bash
set -euo pipefail

# 用途: 构建并发布前端静态文件到Nginx目录
# 示例:
#   FRONTEND_API_BASE=http://192.168.116.131:8080/api \
#   NGINX_ROOT=/usr/share/nginx/html \
#   bash scripts/deploy_frontend.sh

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
FRONTEND_DIR="$PROJECT_ROOT/frontend"

NGINX_ROOT="${NGINX_ROOT:-/usr/share/nginx/html}"
DIST_DIR="$FRONTEND_DIR/dist"
FRONTEND_API_BASE="${FRONTEND_API_BASE:-http://127.0.0.1:8080/api}"
NPM_BUILD_CMD="${NPM_BUILD_CMD:-build}"
RESTART_NGINX="${RESTART_NGINX:-true}"

if [[ ! -d "$FRONTEND_DIR" ]]; then
  echo "[deploy_frontend] frontend dir not found: $FRONTEND_DIR" >&2
  exit 1
fi

cd "$FRONTEND_DIR"

echo "[deploy_frontend] install dependencies ..."
npm install

echo "[deploy_frontend] build frontend ..."
# 如项目支持环境变量注入，可在此传递 VITE_* 变量
export VITE_API_BASE="$FRONTEND_API_BASE"
npm run "$NPM_BUILD_CMD"

if [[ ! -d "$DIST_DIR" ]]; then
  echo "[deploy_frontend] dist dir not found after build." >&2
  exit 1
fi

echo "[deploy_frontend] publish dist to $NGINX_ROOT ..."
mkdir -p "$NGINX_ROOT"
cp -r "$DIST_DIR/"* "$NGINX_ROOT/"

if [[ "$RESTART_NGINX" == "true" ]]; then
  echo "[deploy_frontend] restart nginx ..."
  systemctl restart nginx
  systemctl status nginx --no-pager | sed -n '1,8p'
fi

echo "[deploy_frontend] done."
