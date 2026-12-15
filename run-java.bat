@echo off
title MedStock UNIFAN - Backend Java 17
cd /d "%~dp0.."
if not exist "out" mkdir out
echo Compilando projeto Java...
javac -encoding UTF-8 -d out src\main\java\br\edu\unifan\medstock\model\*.java src\main\java\br\edu\unifan\medstock\repository\*.java src\main\java\br\edu\unifan\medstock\service\*.java src\main\java\br\edu\unifan\medstock\server\*.java src\main\java\br\edu\unifan\medstock\Main.java
if errorlevel 1 (
    echo Erro ao compilar. Verifique se o JDK 17+ esta instalado e no PATH.
    pause
    exit /b 1
)
echo Executando MedStock UNIFAN...
java -cp out br.edu.unifan.medstock.Main
pause
