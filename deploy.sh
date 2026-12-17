#!/usr/bin/env bash
set -euo pipefail

# ===== CONFIGURAÇÃO =====
# Valores locais (usuário@IP do servidor etc.) ficam em deploy.env, fora do GitHub.
if [ -f ./deploy.env ]; then
  # shellcheck disable=SC1091
  . ./deploy.env
fi
: "${SERVER:?Defina SERVER em deploy.env (ex.: SERVER=homeserver@100.x.x.x)}"

COMPOSE_FILE="${COMPOSE_FILE:-/var/lib/casaos/apps/home-app/docker-compose.yml}"
SERVICE="${SERVICE:-home-app}"
IMAGE="${IMAGE:-home-app}"
PORT="${PORT:-8085}"
PLATFORM="${PLATFORM:-}"        # ex.: linux/amd64 se o PC for ARM e o servidor for x86
UPLOAD_DIR="${UPLOAD_DIR:-/tmp}"
# ========================

usage() {
  echo "Uso:"
  echo "  bash deploy.sh <versão>            build + envio + atualização (ex.: bash deploy.sh 0.3)"
  echo "  bash deploy.sh rollback <versão>   volta para uma versão que já está no servidor"
  echo "  bash deploy.sh status              lista as versões no servidor e mostra a ativa"
  exit 1
}

# Aponta a etiqueta latest para a versão e recria só o container do site
switch_remote() {
  local version="$1"
  ssh "$SERVER" bash -s -- "$COMPOSE_FILE" "$SERVICE" "$IMAGE" "$version" <<'EOF'
set -euo pipefail
compose="$1"; service="$2"; image="$3"; version="$4"
docker image inspect "$image:$version" >/dev/null   # falha se a versão não existir no servidor
docker tag "$image:$version" "$image:latest"
sudo -n /usr/bin/docker compose -f "$compose" up -d --no-deps --force-recreate "$service"
docker ps --filter "name=$service" --format '{{.Names}}  {{.Status}}'
EOF
}

health_check() {
  local host="${SERVER#*@}"
  local ok=0
  for _ in 1 2 3 4 5 6 7 8 9 10 11 12; do
    if curl -fsS "http://$host:$PORT/actuator/health" >/dev/null 2>&1; then
      ok=1
      break
    fi
    sleep 5
  done
  if [ "$ok" -eq 1 ]; then
    echo "Health check: OK"
  else
    echo "Aviso: o health check não respondeu. Confira no servidor: docker logs $SERVICE"
  fi
}

[ $# -ge 1 ] || usage

case "$1" in
  status)
    echo "Versões no servidor (a ativa é a que tem o mesmo ID da latest):"
    ssh "$SERVER" "docker images $IMAGE --format '{{.Tag}}  {{.ID}}  {{.CreatedSince}}'"
    exit 0
    ;;
  rollback)
    [ $# -eq 2 ] || usage
    switch_remote "$2"
    health_check
    echo "Rollback para $IMAGE:$2 concluído."
    exit 0
    ;;
esac

VERSION="$1"
TAR="$IMAGE-$VERSION.tar"

# Avisa se há alterações sem commit
if [ -n "$(git status --porcelain)" ]; then
  echo "Aviso: há alterações sem commit."
  read -r -p "Continuar mesmo assim? (s/N) " resp
  [ "$resp" = "s" ] || exit 1
fi

echo ">> 1/5 Construindo a imagem $IMAGE:$VERSION"
if [ -n "$PLATFORM" ]; then
  docker build --platform "$PLATFORM" -t "$IMAGE:$VERSION" .
else
  docker build -t "$IMAGE:$VERSION" .
fi

echo ">> 2/5 Exportando para $TAR"
docker save -o "$TAR" "$IMAGE:$VERSION"

echo ">> 3/5 Enviando para o servidor"
scp "$TAR" "$SERVER:$UPLOAD_DIR/"

echo ">> 4/5 Carregando a imagem e recriando o site"
ssh "$SERVER" "docker load -i '$UPLOAD_DIR/$TAR' && rm '$UPLOAD_DIR/$TAR'"
switch_remote "$VERSION"

echo ">> 5/5 Limpando e verificando (até 60 segundos)"
rm -f "$TAR"
health_check

echo "Deploy da versão $VERSION concluído."