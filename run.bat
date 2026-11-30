@echo off
setlocal
if "%MYSQL_CONNECTOR%"=="" set MYSQL_CONNECTOR=mysql-connector-j.jar
if not exist "%MYSQL_CONNECTOR%" (
  echo MySQL Connector/J not found: %MYSQL_CONNECTOR%
  echo Download MySQL Connector/J and place its JAR in this folder,
  echo or set MYSQL_CONNECTOR to the full path of the JAR.
  pause
  exit /b 1
)
javac -cp ".;%MYSQL_CONNECTOR%" *.java
if errorlevel 1 (
  echo Compilation failed. Check the error above.
  pause
  exit /b 1
)
java -cp ".;%MYSQL_CONNECTOR%" ATMApplication
pause
