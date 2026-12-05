# SOLO LOCAL - no afecta a produccion (Railway/Vercel).
# Reconstruye y levanta backend + frontend con los últimos cambios.
# Uso: powershell -ExecutionPolicy Bypass -File actualizar-docker.ps1
# O clic derecho > Ejecutar con PowerShell
$ErrorActionPreference = 'Stop'

Set-Location $PSScriptRoot

Write-Host '== SaYana: reconstruyendo imagenes Docker ==' -ForegroundColor Cyan
docker compose up --build -d

Write-Host ''
Write-Host '== Estado ==' -ForegroundColor Cyan
docker compose ps

Write-Host ''
Write-Host 'Listo. Frontend: http://localhost:8081  Backend: http://localhost:8080' -ForegroundColor Green
Write-Host 'Para ver logs del backend: docker logs -f sayana-backend'
