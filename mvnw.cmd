@REM ----------------------------------------------------------------------------
@REM Maven Wrapper startup batch script, version 3.3.2
@REM ----------------------------------------------------------------------------
@echo off
setlocal

set WRAPPER_JAR=.mvn\wrapper\maven-wrapper.jar
set WRAPPER_PROPERTIES=.mvn\wrapper\maven-wrapper.properties

if exist "%WRAPPER_JAR%" goto RUN

if not exist "%WRAPPER_PROPERTIES%" (
  echo Missing %WRAPPER_PROPERTIES%
  exit /b 1
)

for /f "usebackq tokens=1,2 delims==" %%A in ("%WRAPPER_PROPERTIES%") do (
  if "%%A"=="wrapperUrl" set WRAPPER_URL=%%B
)

if "%WRAPPER_URL%"=="" (
  echo wrapperUrl is not set in %WRAPPER_PROPERTIES%
  exit /b 1
)

if not exist ".mvn\wrapper" mkdir ".mvn\wrapper" >NUL 2>NUL

echo Downloading Maven Wrapper jar from %WRAPPER_URL%
powershell -NoProfile -ExecutionPolicy Bypass -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest -Uri '%WRAPPER_URL%' -OutFile '%WRAPPER_JAR%'" || (
  echo Failed to download Maven Wrapper jar.
  exit /b 1
)

:RUN
set MAVEN_WRAPPER_LAUNCHER=org.apache.maven.wrapper.MavenWrapperMain

set JAVA_EXE=java
if not "%JAVA_HOME%"=="" if exist "%JAVA_HOME%\\bin\\java.exe" set JAVA_EXE="%JAVA_HOME%\\bin\\java.exe"

%JAVA_EXE% -classpath "%WRAPPER_JAR%" -Dmaven.multiModuleProjectDirectory=%CD% %MAVEN_OPTS% %MAVEN_DEBUG_OPTS% %MAVEN_WRAPPER_OPTS% %MAVEN_WRAPPER_LAUNCHER% %*
set EXIT_CODE=%ERRORLEVEL%

endlocal & exit /b %EXIT_CODE%
