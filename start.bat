@echo off
setlocal

set "ROOT=C:\Users\Lenovo\Desktop\projet JEE"
set "JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot"
set "MAVEN_HOME=C:\Tools\apache-maven-3.9.11"
set "CATALINA_HOME=C:\Tools\apache-tomcat-10.1.50"
set "PG_BIN=C:\Program Files\PostgreSQL\17\bin"
set "PG_DATA=C:\PostgreSQL\17\data"
set "PG_PORT=55432"
set "DB_URL=jdbc:postgresql://127.0.0.1:%PG_PORT%/esen_stages"
set "DB_USER=esen"
set "DB_PASSWORD=esen2026"

set "PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PG_BIN%;%PATH%"

echo Starting PostgreSQL...
"%PG_BIN%\pg_isready.exe" -h 127.0.0.1 -p %PG_PORT% >nul 2>&1
if errorlevel 1 (
    "%PG_BIN%\pg_ctl.exe" -D "%PG_DATA%" -l "C:\PostgreSQL\17\postgres.log" -o "-p %PG_PORT% -h 127.0.0.1" start
    timeout /t 3 /nobreak >nul
)

"%PG_BIN%\pg_isready.exe" -h 127.0.0.1 -p %PG_PORT% >nul 2>&1
if errorlevel 1 (
    echo PostgreSQL did not start. Check C:\PostgreSQL\17\postgres.log
    pause
    exit /b 1
)

echo Preparing the esen_stages database...
"%PG_BIN%\psql.exe" -w -h 127.0.0.1 -p %PG_PORT% -U postgres -d postgres -c "DO $$ BEGIN IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname='esen') THEN CREATE ROLE esen LOGIN PASSWORD 'esen2026'; ELSE ALTER ROLE esen WITH LOGIN PASSWORD 'esen2026'; END IF; END $$;"
if errorlevel 1 (
    echo PostgreSQL authentication or cluster configuration failed.
    pause
    exit /b 1
)

"%PG_BIN%\psql.exe" -w -h 127.0.0.1 -p %PG_PORT% -U postgres -d postgres -tAc "SELECT 1 FROM pg_database WHERE datname='esen_stages'" | findstr /x "1" >nul
if errorlevel 1 (
    "%PG_BIN%\createdb.exe" -w -h 127.0.0.1 -p %PG_PORT% -U postgres -O esen esen_stages
)

"%PG_BIN%\psql.exe" -w -h 127.0.0.1 -p %PG_PORT% -U esen -d esen_stages -f "%ROOT%\stages-app\src\main\resources\db\schema.sql"
"%PG_BIN%\psql.exe" -w -h 127.0.0.1 -p %PG_PORT% -U esen -d esen_stages -f "%ROOT%\stages-app\src\main\resources\db\seed.sql"

if not exist "%ROOT%\stages-app\target\stages-app.war" (
    echo Building stages-app...
    pushd "%ROOT%\stages-app"
    call mvn clean package
    popd
)
if not exist "%ROOT%\stages-stats\target\stages-stats-1.0-SNAPSHOT.jar" (
    echo Building stages-stats...
    pushd "%ROOT%\stages-stats"
    call mvn clean package
    popd
)

echo Deploying stages-app to Tomcat...
copy /y "%ROOT%\stages-app\target\stages-app.war" "%CATALINA_HOME%\webapps\stages-app.war" >nul

echo Starting the web application...
call "%CATALINA_HOME%\bin\startup.bat"

echo Starting the statistics service...
start "Stages Statistics" "%JAVA_HOME%\bin\java.exe" -jar "%ROOT%\stages-stats\target\stages-stats-1.0-SNAPSHOT.jar" --server.port=8081 --spring.datasource.url=%DB_URL% --spring.datasource.username=%DB_USER% --spring.datasource.password=%DB_PASSWORD%

timeout /t 12 /nobreak >nul
start "" "http://localhost:8080/stages-app/login"

echo.
echo Web app: http://localhost:8080/stages-app/login
echo Stats:   http://localhost:8081/stats/approved-count
echo Login:   admin / admin123
echo.
pause
