@echo off
title MedStock UNIFAN - Preview Web (Node.js)
cd /d "%~dp0.."
echo Iniciando visualizacao do MedStock UNIFAN em http://localhost:8080 ...
start "" "http://localhost:8080"
node preview/server.js
pause
