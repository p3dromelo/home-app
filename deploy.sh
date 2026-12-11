#!/usr/bin/env bash
set -euo pipefail

# ===== CONFIGURAÇÃO =====
# Valores locais (usuário@IP do servidor etc.) ficam em deploy.env, fora do GitHub.
if [ -f ./deploy.env ]; then
  # shellcheck disable=SC1091
  . ./deploy.env
fi
: "${SERVER:?Defina SERVER em deploy.env (ex.: SERVER=homeserver@100.x.x.x)}"

REMOTE_DIR="${REMOTE_DIR:-/mnt/Storage1/DATA/home-app}"
IMAGE="${IMAGE:-home-app}"
PORT="${PORT:-8085}"
PLATFORM="${PLATFORM:-}"   # ex.: linux/amd64 se o PC for ARM e o servidor for x86
# ========================

usage() {
  echo "Uso:"
  echo "  bash deploy.sh <versão>            build + envio + atualização (ex.: bash deploy.sh 0.2)"
  echo "  bash deploy.sh rollback <versão>   volta para uma versão que já está no servidor"
  exit 1
}

# Troca a tag no docker-compose do servidor e recria o container
switch_remote() {
  local version="$1"
  ssh "$SERVER" bash -s -- "$REMOTE_DIR" "$IMAGE" "$version" <<'EOF'
set -euo pipefail
dir="$1"; image="$2"; version="$3"
cd "$dir"
docker image inspect "$image:$version" >/dev/null   # falha se a imagem não existir no servidor
sed -i "s|image: $image:.*|image: $image:$version|" docker-compose.yml
docker compose up -d
docker ps --filter "name=$image"
EOF
}

[ $# -ge 1 ] || usage

# Modo rollback: só troca a versão, sem rebuild
if [ "$1" = "rollback" ]; then
  [ $# -eq 2 ] || usage
  switch_remote "$2"
  echo "Rollback para $IMAGE:$2 concluído."
  exit 0
fi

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
scp "$TAR" "$SERVER:$REMOTE_DIR/"

echo ">> 4/5 Carregando a imagem e atualizando os containers"
ssh "$SERVER" "docker load -i '$REMOTE_DIR/$TAR' && rm '$REMOTE_DIR/$TAR'"
switch_remote "$VERSION"

echo ">> 5/5 Limpando e verificando (até 60 segundos)"
rm -f "$TAR"
HOST="${SERVER#*@}"
ok=0
for _ in 1 2 3 4 5 6 7 8 9 10 11 12; do
  if curl -fsS "http://$HOST:$PORT/actuator/health" >/dev/null 2>&1; then
    ok=1
    break
  fi
  sleep 5
done

if [ "$ok" -eq 1 ]; then
  echo "Health check: OK"
else
  echo "Aviso: o health check não respondeu. Confira no servidor: docker logs $IMAGE"
fi

echo "Deploy da versão $VERSION concluído."