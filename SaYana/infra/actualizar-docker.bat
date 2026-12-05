@echo off
REM SOLO LOCAL - no afecta a produccion (Railway/Vercel).
REM Reconstruye y levanta backend + frontend con los ultimos cambios.
REM Uso: doble clic o ejecutar desde cmd en esta carpeta.
cd /d "%~dp0"
echo == SaYana: reconstruyendo imagenes Docker ==
docker compose up --build -d
echo.
echo == Estado ==
docker compose ps
echo.
echo Listo. Frontend: http://localhost:8081  Backend: http://localhost:8080
echo Para ver logs del backend: docker logs -f sayana-backend
pause
