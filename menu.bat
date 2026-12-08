@echo off
title Gerenciador Minecraft - cat_dog

set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-21.0.7.6-hotspot"
set "PATH=%JAVA_HOME%\bin;%PATH%"

:MENU
cls
echo ==========================================
echo        PROJETO: cat_dog (Multiversion)
echo ==========================================
echo  1. Compilar TODOS os .JAR (build)
echo  2. Rodar Client - 1.20.1 Fabric
echo  3. Rodar Client - 1.20.1 Forge
echo  4. Rodar Client - 1.21.1 Fabric
echo  5. Rodar Client - 1.21.1 NeoForge
echo  6. Sair
echo ==========================================
set /p opcao="Escolha uma opcao (1-6): "

if "%opcao%"=="1" goto BUILD
if "%opcao%"=="2" goto FABRIC_120
if "%opcao%"=="3" goto FORGE_120
if "%opcao%"=="4" goto FABRIC_121
if "%opcao%"=="5" goto NEOFORGE_121
if "%opcao%"=="6" exit
goto MENU

:BUILD
cls
echo Compilando todos os subprojetos...
call gradlew.bat build --info
pause
goto MENU

:FABRIC_120
set "MODULO=:1.20.1-fabric"
goto RUN

:FORGE_120
set "MODULO=:1.20.1-forge"
goto RUN

:FABRIC_121
set "MODULO=:1.21.1-fabric"
goto RUN

:NEOFORGE_121
set "MODULO=:1.21.1-neoforge"
goto RUN

:RUN
cls
echo Iniciando Minecraft Client para %MODULO%...
echo (Aguarde o download inicial do Gradle 8.8 se for a primeira vez...)
call gradlew.bat %MODULO%:runClient
pause
goto MENU