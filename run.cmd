@echo off
setlocal

set "ROOT_DIR=%~dp0"
if "%ROOT_DIR:~-1%"=="\" set "ROOT_DIR=%ROOT_DIR:~0,-1%"
set "JAR=%ROOT_DIR%\target\workflow-compliance-workbench-jar-with-dependencies.jar"
set "COMMAND=%~1"
if not defined COMMAND set "COMMAND=help"

if /I "%COMMAND%"=="build" goto :build
if /I "%COMMAND%"=="gui" goto :gui
if /I "%COMMAND%"=="cli" goto :cli
if /I "%COMMAND%"=="experiments" goto :experiments
if /I "%COMMAND%"=="experiment" goto :experiments
if /I "%COMMAND%"=="help" goto :help
if "%COMMAND%"=="-h" goto :help
if "%COMMAND%"=="--help" goto :help

echo Unknown command: %COMMAND%
goto :help

:build
where mvn >nul 2>nul || (echo Maven was not found in PATH. & exit /b 1)
pushd "%ROOT_DIR%" || exit /b 1
call mvn --no-transfer-progress clean verify
set "ERR=%ERRORLEVEL%"
popd
exit /b %ERR%

:ensure_jar
if exist "%JAR%" exit /b 0
echo Runnable jar not found; building it first.
call :build
exit /b %ERRORLEVEL%

:gui
where java >nul 2>nul || (echo Java was not found in PATH. & exit /b 1)
call :ensure_jar || exit /b 1
pushd "%ROOT_DIR%" || exit /b 1
java -jar "%JAR%" --gui
set "ERR=%ERRORLEVEL%"
popd
exit /b %ERR%

:cli
where java >nul 2>nul || (echo Java was not found in PATH. & exit /b 1)
call :ensure_jar || exit /b 1
shift
set "CLI_ARG=%~1"
pushd "%ROOT_DIR%" || exit /b 1
if defined CLI_ARG (
  java -jar "%JAR%" "%CLI_ARG%"
) else (
  java -jar "%JAR%"
)
set "ERR=%ERRORLEVEL%"
popd
exit /b %ERR%

:experiments
where java >nul 2>nul || (echo Java was not found in PATH. & exit /b 1)
call :ensure_jar || exit /b 1
shift
set "PRESET=%~1"
if not defined PRESET set "PRESET=small"
set "OUTPUT=%~2"
if not defined OUTPUT set "OUTPUT=results\%PRESET%.csv"
if not "%OUTPUT:~1,1%"==":" set "OUTPUT=%ROOT_DIR%\%OUTPUT%"
for %%I in ("%OUTPUT%") do if not exist "%%~dpI" mkdir "%%~dpI"
pushd "%ROOT_DIR%" || exit /b 1
java -cp "%JAR%" com.zuhaibjahn.workflow.experiments.ExperimentHarnessMain "%PRESET%" "%OUTPUT%"
set "ERR=%ERRORLEVEL%"
popd
exit /b %ERR%

:help
echo Usage:
echo   run.cmd build
echo   run.cmd gui
echo   run.cmd cli [workflow-file]
echo   run.cmd experiments [preset] [output.csv]
exit /b 0
