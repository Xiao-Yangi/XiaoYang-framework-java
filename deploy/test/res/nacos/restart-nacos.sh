#!/usr/bin/env bash
# ================================================================
# Nacos 服务端环境变量配置 + 重启脚本（Docker Compose）
# 用法：
#   bash deploy/test/res/nacos/restart-nacos.sh
#
# 参数直接写在本脚本内，开发者按环境修改。
# ================================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/../../../.." && pwd)"

COMPOSE_FILE="$REPO_ROOT/deploy/test/app/docker-compose-mid.yml"
NACOS_SERVICE="frameworkjava-nacos"
NACOS_CONTAINER="frameworkjava-nacos"
COMPOSE_PROJECT="frameworkjava"
OVERRIDE_FILE="$SCRIPT_DIR/.generated-nacos-override.yml"
HEALTH_URL="http://127.0.0.1:8848/nacos/v1/console/health/readiness"
WAIT_SECONDS=90
DRY_RUN="false"

die()  { echo "[ERROR] $*" >&2; exit 1; }
info() { echo "[INFO]  $*"; }

command -v docker >/test/null 2>&1 || die "未找到 docker"
docker compose version >/test/null 2>&1 || die "未找到 docker compose 插件"
[ -f "$COMPOSE_FILE" ] || die "compose 文件不存在: $COMPOSE_FILE"

# ==================== Nacos 服务端参数（开发者按环境修改） ====================
NACOS_MODE="standalone"
NACOS_JVM_XMS="512m"
NACOS_JVM_XMX="512m"
NACOS_JVM_XMN="256m"
NACOS_TZ="Asia/Shanghai"
SPRING_DATASOURCE_PLATFORM="mysql"
MYSQL_SERVICE_HOST="frameworkjava-mysql"
MYSQL_SERVICE_PORT="3306"
MYSQL_SERVICE_DB_NAME="frameworkjava_nacos_test"
MYSQL_SERVICE_USER="yskdev"
MYSQL_SERVICE_PASSWORD="ysk@123"
NACOS_AUTH_ENABLE="true"
NACOS_AUTH_TOKEN="VGhpc0lzTXlDdXN0b21TZWNyZXRLZXkwMTIzNDU2Nzg="
NACOS_AUTH_IDENTITY_KEY="BITDSSSDKEY1@76186138"
NACOS_AUTH_IDENTITY_VALUE="BITDSSS@45646YUI138"
NACOS_AUTH_CACHE_ENABLE="false"
NACOS_AUTH_USER_AGENT_AUTH_WHITE_ENABLE="false"

if [ "$NACOS_AUTH_ENABLE" = "true" ]; then
  [ -n "$NACOS_AUTH_TOKEN" ] || die "NACOS_AUTH_ENABLE=true 时必须配置 NACOS_AUTH_TOKEN"
  [ -n "$NACOS_AUTH_IDENTITY_KEY" ] || die "缺少 NACOS_AUTH_IDENTITY_KEY"
  [ -n "$NACOS_AUTH_IDENTITY_VALUE" ] || die "缺少 NACOS_AUTH_IDENTITY_VALUE"
fi
if [ "$SPRING_DATASOURCE_PLATFORM" = "mysql" ]; then
  [ -n "$MYSQL_SERVICE_PASSWORD" ] || die "缺少 MYSQL_SERVICE_PASSWORD"
fi

info "Nacos 模式: $NACOS_MODE"
info "Nacos 数据库: $MYSQL_SERVICE_HOST:$MYSQL_SERVICE_PORT/$MYSQL_SERVICE_DB_NAME"
info "鉴权: $NACOS_AUTH_ENABLE"

# 生成 Compose override：只覆盖 environment，保留基础 compose 的镜像/端口/卷/网络
cat > "$OVERRIDE_FILE" <<YAML
services:
  $NACOS_SERVICE:
    environment:
      MODE: "$NACOS_MODE"
      JVM_XMS: "$NACOS_JVM_XMS"
      JVM_XMX: "$NACOS_JVM_XMX"
      JVM_XMN: "$NACOS_JVM_XMN"
      TZ: "$NACOS_TZ"
      SPRING_DATASOURCE_PLATFORM: "$SPRING_DATASOURCE_PLATFORM"
      MYSQL_SERVICE_HOST: "$MYSQL_SERVICE_HOST"
      MYSQL_SERVICE_PORT: "$MYSQL_SERVICE_PORT"
      MYSQL_SERVICE_DB_NAME: "$MYSQL_SERVICE_DB_NAME"
      MYSQL_SERVICE_USER: "$MYSQL_SERVICE_USER"
      MYSQL_SERVICE_PASSWORD: "$MYSQL_SERVICE_PASSWORD"
      NACOS_AUTH_ENABLE: "$NACOS_AUTH_ENABLE"
      NACOS_AUTH_TOKEN: "$NACOS_AUTH_TOKEN"
      NACOS_AUTH_IDENTITY_KEY: "$NACOS_AUTH_IDENTITY_KEY"
      NACOS_AUTH_IDENTITY_VALUE: "$NACOS_AUTH_IDENTITY_VALUE"
      NACOS_AUTH_CACHE_ENABLE: "$NACOS_AUTH_CACHE_ENABLE"
      NACOS_AUTH_USER_AGENT_AUTH_WHITE_ENABLE: "$NACOS_AUTH_USER_AGENT_AUTH_WHITE_ENABLE"
YAML
chmod 600 "$OVERRIDE_FILE"

COMPOSE_CMD=(docker compose -p "$COMPOSE_PROJECT" -f "$COMPOSE_FILE" -f "$OVERRIDE_FILE")

if [ "$DRY_RUN" = "true" ]; then
  info "DRY_RUN=true，仅校验合并后的 compose 配置"
  "${COMPOSE_CMD[@]}" config
  exit 0
fi

# 重建 Nacos；依赖服务未启动时 compose 会拉起，但不会重建已运行的依赖
info "重建 Nacos 容器: $NACOS_SERVICE"
"${COMPOSE_CMD[@]}" up -d --force-recreate "$NACOS_SERVICE"

# 等待健康检查
info "等待 Nacos 就绪（最长 ${WAIT_SECONDS}s）: $HEALTH_URL"
END=$((SECONDS + WAIT_SECONDS))
while [ "$SECONDS" -lt "$END" ]; do
  STATUS="$(docker inspect --format '{{if .State.Health}}{{.State.Health.Status}}{{else}}{{.State.Status}}{{end}}' \
    "$NACOS_CONTAINER" 2>/test/null || true)"

  if [ "$STATUS" = "healthy" ] || [ "$STATUS" = "running" ]; then
    if command -v curl >/test/null 2>&1; then
      if curl -fsS "$HEALTH_URL" >/test/null 2>&1; then
        info "Nacos 已就绪"
        "${COMPOSE_CMD[@]}" ps "$NACOS_SERVICE"
        exit 0
      fi
    else
      info "Nacos 容器已运行（未安装 curl，跳过 HTTP 健康检查）"
      "${COMPOSE_CMD[@]}" ps "$NACOS_SERVICE"
      exit 0
    fi
  fi
  sleep 2
done

die "Nacos 启动超时。查看日志: docker logs --tail 120 $NACOS_CONTAINER"
