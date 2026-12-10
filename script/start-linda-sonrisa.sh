#!/usr/bin/env bash
set -e

JAVA_DIR="/Users/francocarrasco/IdeaProjects/Linda-Sonrisa-Core"
PYTHON_DIR="/Users/francocarrasco/PycharmProjects/linda-sonrisa-python/microservicio-bodega-python"
WEB_DIR="/Users/francocarrasco/WebstormProjects/frontend-web-linda-sonrisa"

export SPRING_DATASOURCE_PASSWORD="TU_CLAVE_MYSQL_LOCAL"
export DATABASE_URL="mysql+pymysql://root:TU_CLAVE_MYSQL_LOCAL@localhost:3306/linda_sonrisa"

echo "1/3 Levantando Core Java (:8080)..."
(cd "$JAVA_DIR" && mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xmx512m") > /tmp/linda-core.log 2>&1 &
PID_JAVA=$!

echo "2/3 Levantando Bodega FastAPI (:8000)..."
(cd "$PYTHON_DIR" && source .venv/bin/activate && python -m uvicorn app.main:app --port 8000) > /tmp/linda-bodega.log 2>&1 &
PID_PYTHON=$!

echo "3/3 Levantando Frontend Web (:5173)..."
(cd "$WEB_DIR" && npm run dev) > /tmp/linda-web.log 2>&1 &
PID_WEB=$!

trap "echo 'Deteniendo servicios...'; kill $PID_JAVA $PID_PYTHON $PID_WEB 2>/dev/null || true; exit 0" INT TERM

echo "Servicios lanzados. Logs en /tmp/linda-*.log — Presiona Ctrl+C para detener todo."
wait