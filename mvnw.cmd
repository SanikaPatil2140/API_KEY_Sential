@REM ----------------------------------------------------------------------------
@REM Maven Wrapper Batch Script for Windows
@REM ----------------------------------------------------------------------------
@IF "%DEBUG%" == "" @ECHO OFF
@SETLOCAL

@REM Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" @setlocal

:BEGIN
set ERROR_CODE=0

@REM Find current directory
set MAVEN_PROJECTBASEDIR=%~dp0
if "%MAVEN_PROJECTBASEDIR:~-1%"=="\" set MAVEN_PROJECTBASEDIR=%MAVEN_PROJECTBASEDIR:~0,-1%

@REM Java command
if not "%JAVA_HOME%" == "" goto SetJavaHome
set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if "%ERRORLEVEL%" == "0" goto OkJava
echo.
echo Error: JAVA_HOME not found in your environment. >&2
goto error

:SetJavaHome
if "%JAVA_HOME:~-4%"=="\bin" set JAVA_HOME=%JAVA_HOME:~0,-4%
set JAVA_EXE="%JAVA_HOME%\bin\java.exe"
if exist %JAVA_EXE% goto OkJava
set JAVA_EXE="%JAVA_HOME%\java.exe"
if exist %JAVA_EXE% goto OkJava
echo.
echo Error: JAVA_HOME is set to an invalid directory: "%JAVA_HOME%" >&2
goto error

:OkJava
set WRAPPER_JAR="%MAVEN_PROJECTBASEDIR%\.mvn\wrapper\maven-wrapper.jar"
set WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

%JAVA_EXE% -classpath %WRAPPER_JAR% "-Dmaven.multiModuleProjectDirectory=%MAVEN_PROJECTBASEDIR%" %WRAPPER_LAUNCHER% %*
if ERRORLEVEL 1 goto error
goto end

:error
set ERROR_CODE=1

:end
@endlocal & set ERROR_CODE=%ERROR_CODE%
exit /B %ERROR_CODE%

