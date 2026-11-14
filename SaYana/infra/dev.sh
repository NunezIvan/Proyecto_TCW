#!/usr/bin/env bash
# Arranque local del ecosistema SaYana sin Docker (toolchain portable en ~/.local/tools)
set -e

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
TOOLS="${SAYANA_TOOLS:-$HOME/.local/tools}"
export JAVA_HOME="${JAVA_HOME:-$TOOLS/jdk}"
export PATH="$TOOLS/maven/bin:$JAVA_HOME/bin:$PATH"

arrancar_db() {
  "$TOOLS/bin/mysql-sayana.sh" start
}

arrancar_backend() {
  cd "$ROOT/backend"
  mvn -q -DskipTests package
  setsid nohup "$JAVA_HOME/bin/java" -jar target/sayana-backend-0.0.1-SNAPSHOT.jar \
    > /tmp/sayana-backend.log 2>&1 < /dev/null &
  echo "backend iniciando en http://localhost:8080 (log: /tmp/sayana-backend.log)"
}

arrancar_frontend() {
  cd "$ROOT/frontend"
  setsid nohup npm run dev > /tmp/sayana-frontend.log 2>&1 < /dev/null &
  echo "frontend iniciando en http://localhost:5173 (log: /tmp/sayana-frontend.log)"
}

case "${1:-all}" in
  db) arrancar_db ;;
  backend) arrancar_backend ;;
  frontend) arrancar_frontend ;;
  all)
    arrancar_db
    arrancar_backend
    arrancar_frontend
    ;;
  *)
    echo "uso: dev.sh [db|backend|frontend|all]"
    exit 2
    ;;
esac
