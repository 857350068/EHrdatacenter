#!/usr/bin/env bash
set -euo pipefail

# 用途: 初始化 MySQL 与 Hive 结构/种子数据
# 示例:
#   MYSQL_HOST=127.0.0.1 MYSQL_PORT=3306 MYSQL_USER=root MYSQL_PASSWORD=123456 \
#   HIVE_BIN=/usr/bin/hive \
#   bash scripts/init_db.sh

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"

MYSQL_HOST="${MYSQL_HOST:-127.0.0.1}"
MYSQL_PORT="${MYSQL_PORT:-3306}"
MYSQL_USER="${MYSQL_USER:-root}"
MYSQL_PASSWORD="${MYSQL_PASSWORD:-123456}"
MYSQL_DB="${MYSQL_DB:-hr_datacenter}"
HIVE_BIN="${HIVE_BIN:-hive}"
WITH_SEED="${WITH_SEED:-true}"

MYSQL_DDL="$PROJECT_ROOT/databases/mysql/01_hr_datacenter_mysql_ddl.sql"
MYSQL_SEED="$PROJECT_ROOT/databases/mysql/02_hr_datacenter_mysql_seed.sql"
MYSQL_OPT="$PROJECT_ROOT/databases/mysql/03_索引优化与视图脚本.sql"
HIVE_DDL="$PROJECT_ROOT/databases/hive/01_hr_datacenter_hive_ddl.sql"

echo "[init_db] project_root=$PROJECT_ROOT"
echo "[init_db] mysql_host=$MYSQL_HOST mysql_port=$MYSQL_PORT mysql_db=$MYSQL_DB"

if [[ ! -f "$MYSQL_DDL" ]]; then
  echo "[init_db] missing file: $MYSQL_DDL" >&2
  exit 1
fi

if [[ ! -f "$HIVE_DDL" ]]; then
  echo "[init_db] missing file: $HIVE_DDL" >&2
  exit 1
fi

echo "[init_db] apply mysql ddl ..."
mysql -h"$MYSQL_HOST" -P"$MYSQL_PORT" -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" < "$MYSQL_DDL"

if [[ "$WITH_SEED" == "true" ]]; then
  if [[ -f "$MYSQL_SEED" ]]; then
    echo "[init_db] apply mysql seed ..."
    mysql -h"$MYSQL_HOST" -P"$MYSQL_PORT" -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DB" < "$MYSQL_SEED"
  else
    echo "[init_db] seed file not found, skip."
  fi
fi

if [[ -f "$MYSQL_OPT" ]]; then
  echo "[init_db] apply mysql index/view optimization ..."
  mysql -h"$MYSQL_HOST" -P"$MYSQL_PORT" -u"$MYSQL_USER" -p"$MYSQL_PASSWORD" "$MYSQL_DB" < "$MYSQL_OPT"
fi

echo "[init_db] apply hive ddl ..."
"$HIVE_BIN" -f "$HIVE_DDL"

echo "[init_db] done."
