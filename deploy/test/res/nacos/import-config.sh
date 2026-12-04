#!/usr/bin/env bash
# ================================================================
# Nacos 配置批量导入脚本
#
# 直接修改下方「导入参数」后执行：
#   bash deploy/test/res/nacos/import-config.sh
#
# 脚本只导入当前目录下的 *.yaml，不依赖环境变量文件或模板。
# Windows 请在 Git Bash 中执行。
# ================================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# ==================== 导入参数（开发者按环境修改） ====================
# Nacos 服务地址：必须带 http://，末尾不要加 /
NACOS_ADDR="http://你的服务器IP:8848"
# Nacos 登录用户名
NACOS_USERNAME="nacos"
# Nacos 登录密码；留空时执行脚本会交互输入
NACOS_PASSWORD="ysk@123"
# 目标命名空间 ID（是 ID，不是命名空间显示名称）
NACOS_NAMESPACE="frameworkjava-test"
# 命名空间描述（仅在自动创建命名空间时使用）
NACOS_NAMESPACE_DESC="脚手架项目开发"
# 配置分组，通常为 DEFAULT_GROUP
NACOS_GROUP="DEFAULT_GROUP"
# 是否开启 Nacos 鉴权；true 时先登录获取 accessToken
NACOS_AUTH_ENABLED="true"
# 命名空间不存在时是否自动创建
CREATE_NAMESPACE="true"
# 待导入 YAML 所在目录，默认当前脚本目录
CONFIG_DIR="$SCRIPT_DIR"

NACOS_ADDR="${NACOS_ADDR%/}"

API="$NACOS_ADDR/nacos"
TOKEN=""

die()  { echo "[ERROR] $*" >&2; exit 1; }
info() { echo "[INFO]  $*"; }

command -v curl >/test/null 2>&1 || die "未找到 curl，请先安装或在 Git Bash 中执行"
[ -d "$CONFIG_DIR" ] || die "配置目录不存在: $CONFIG_DIR"

# 1. 登录 Nacos（鉴权开启时）
if [ "$NACOS_AUTH_ENABLED" = "true" ]; then
  if [ -z "$NACOS_PASSWORD" ]; then
    if [ -t 0 ]; then
      read -r -s -p "Nacos password for $NACOS_USERNAME: " NACOS_PASSWORD
      echo
    else
      die "请通过环境变量 NACOS_PASSWORD 提供 Nacos 密码"
    fi
  fi

  info "登录 Nacos: $NACOS_ADDR"
  LOGIN_RESP="$(curl -fsS -X POST "$API/v1/auth/login" \
    --data-urlencode "username=$NACOS_USERNAME" \
    --data-urlencode "password=$NACOS_PASSWORD")" \
    || die "Nacos 登录请求失败，请检查 NACOS_ADDR、网络和 8848 端口"

  TOKEN="$(printf '%s' "$LOGIN_RESP" \
    | sed -n 's/.*"accessToken"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p')"
  [ -n "$TOKEN" ] || die "Nacos 登录失败: $LOGIN_RESP"
  info "登录成功"
else
  info "跳过登录（NACOS_AUTH_ENABLED=false）"
fi

AUTH_QS=""
[ -n "$TOKEN" ] && AUTH_QS="?accessToken=$TOKEN"

# 2. 创建命名空间（已存在则跳过）
if [ "$CREATE_NAMESPACE" = "true" ]; then
  info "检查命名空间: $NACOS_NAMESPACE"
  NAMESPACES="$(curl -fsS "$API/v1/console/namespaces$AUTH_QS")" \
    || die "查询命名空间失败，请检查 Nacos 地址和鉴权配置"

  if printf '%s' "$NAMESPACES" \
      | grep -Eq "\"namespace\"[[:space:]]*:[[:space:]]*\"$NACOS_NAMESPACE\""; then
    info "命名空间已存在，跳过创建"
  else
    RESP="$(curl -fsS -X POST "$API/v1/console/namespaces$AUTH_QS" \
      --data-urlencode "customNamespaceId=$NACOS_NAMESPACE" \
      --data-urlencode "namespaceName=$NACOS_NAMESPACE" \
      --data-urlencode "namespaceDesc=$NACOS_NAMESPACE_DESC")" \
      || die "创建命名空间失败"
    [ "$RESP" = "true" ] || die "创建命名空间失败: $RESP"
    info "命名空间创建成功"
  fi
fi

# 3. 逐文件导入配置
info "开始导入: dir=$CONFIG_DIR namespace=$NACOS_NAMESPACE group=$NACOS_GROUP"

TOTAL=0
OK=0
FAIL=0

while IFS= read -r -d '' FILE; do
  DATA_ID="$(basename "$FILE")"
  case "$DATA_ID" in
    *.yaml|*.yml) ;;
    *) continue ;;
  esac

  TOTAL=$((TOTAL + 1))
  RESP="$(curl -fsS -X POST "$API/v1/cs/configs$AUTH_QS" \
    --data-urlencode "dataId=$DATA_ID" \
    --data-urlencode "group=$NACOS_GROUP" \
    --data-urlencode "tenant=$NACOS_NAMESPACE" \
    --data-urlencode "type=yaml" \
    --data-urlencode "content@$FILE" 2>&1)" || {
      echo "  [FAIL] $DATA_ID: $RESP"
      FAIL=$((FAIL + 1))
      continue
    }

  if [ "$RESP" = "true" ]; then
    echo "  [OK]   $DATA_ID"
    OK=$((OK + 1))
  else
    echo "  [FAIL] $DATA_ID: $RESP"
    FAIL=$((FAIL + 1))
  fi
done < <(find "$CONFIG_DIR" -type f -print0 | sort -z)

info "导入完成: total=$TOTAL ok=$OK fail=$FAIL"

if [ "$FAIL" -gt 0 ]; then
  exit 1
fi

# 4. 回读一条配置验证
VERIFY_DATA_ID="share-mysql-test.yaml"
VERIFY_QS="dataId=$VERIFY_DATA_ID&group=$NACOS_GROUP&tenant=$NACOS_NAMESPACE"
[ -n "$TOKEN" ] && VERIFY_QS="$VERIFY_QS&accessToken=$TOKEN"
info "回读验证: $VERIFY_DATA_ID"
curl -fsS "$API/v1/cs/configs?$VERIFY_QS" | head -5
info "全部完成"
