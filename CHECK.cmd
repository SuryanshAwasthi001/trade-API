@echo off
setlocal
pushd "%~dp0" || exit /b 1
if not exist "target" mkdir "target"
if exist "target\trade-progress.txt" del /q "target\trade-progress.txt"
echo Running six Spring checks. The first run may download dependencies.
call mvnw.cmd -B -Dtest=TradeApiTest test > "target\practice.log" 2>&1
set "result=%errorlevel%"
if exist "target\trade-progress.txt" (
  type "target\trade-progress.txt"
) else (
  echo No score yet. Check your JDK, build and startup errors in target\practice.log.
  findstr /i /l /c:"[ERROR]" /c:"Caused by:" /c:"JAVA_HOME" "target\practice.log"
)
if not "%result%"=="0" echo Open target\practice.log for the first failed assertion or build error.
popd
echo.
pause
exit /b %result%
