@echo off
setlocal
rem Build ui\adapter.jar from ui\src against an exploded flowable-ui.war.
rem Run from the kit root: ui\build-adapter.bat
if "%UI_HOME%"=="" set UI_HOME=.\flowable-ui
if "%OUT%"=="" set OUT=.\ui\out
if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%"
javac -encoding UTF-8 -nowarn -cp "%UI_HOME%\WEB-INF\lib\*" -d "%OUT%" ui\src\com\example\flowablegauss\*.java || exit /b 1
xcopy /e /i /q ui\resources\META-INF "%OUT%\META-INF" >nul
jar cf ui\adapter.jar -C "%OUT%" .
echo built ui\adapter.jar