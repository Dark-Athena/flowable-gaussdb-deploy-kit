@echo off
setlocal
rem Start Flowable UI 6.8.1 (exploded flowable-ui.war) against GaussDB M mode.
rem Prereqs: ui\adapter.jar and the GaussDB JDBC driver in %UI_HOME%\WEB-INF\lib,
rem          sql\ui-6.8.1-m\liquibase-meta.sql executed once in the target DB.
rem Env: UI_HOME DB_HOST DB_PORT DB_NAME DB_USER DB_PASSWORD PORT
if "%UI_HOME%"=="" set UI_HOME=.\flowable-ui
if "%DB_HOST%"=="" set DB_HOST=127.0.0.1
if "%DB_PORT%"=="" set DB_PORT=6432
if "%DB_NAME%"=="" set DB_NAME=flowable_ui_m
if "%DB_USER%"=="" set DB_USER=admin
if "%DB_PASSWORD%"=="" (
  echo set DB_PASSWORD first
  exit /b 1
)
if "%PORT%"=="" set PORT=18091

java -cp "%UI_HOME%\WEB-INF\classes;%UI_HOME%\WEB-INF\lib\*;%UI_HOME%\WEB-INF\lib-provided\*" ^
  org.flowable.ui.application.FlowableUiApplication ^
  --server.port=%PORT% ^
  --spring.datasource.driver-class-name=com.huawei.gaussdb.jdbc.Driver ^
  --spring.datasource.url=jdbc:gaussdb://%DB_HOST%:%DB_PORT%/%DB_NAME% ^
  --spring.datasource.username=%DB_USER% ^
  --spring.datasource.password=%DB_PASSWORD% ^
  --spring.datasource.hikari.connection-test-query="select 1"