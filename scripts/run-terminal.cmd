@echo off
setlocal
cd /d "%~dp0.."
if errorlevel 1 exit /b 1

set "JNOTES_MAVEN="
for %%I in (mvn.cmd) do set "JNOTES_MAVEN=%%~$PATH:I"
if not defined JNOTES_MAVEN (
    for /d %%I in ("%ProgramFiles%\JetBrains\IntelliJ IDEA*") do (
        if exist "%%~fI\plugins\maven-plugin\lib\maven3\bin\mvn.cmd" (
            set "JNOTES_MAVEN=%%~fI\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
        )
    )
)
if not defined JNOTES_MAVEN (
    echo Maven was not found. Add Maven to PATH or use IntelliJ IDEA's bundled Maven.
    exit /b 1
)

if not defined JAVA_HOME (
    for /d %%I in ("%USERPROFILE%\.jdks\openjdk-21*") do (
        if exist "%%~fI\bin\java.exe" set "JAVA_HOME=%%~fI"
    )
)
set "JNOTES_CODEPAGE="
for /f "tokens=2 delims=:" %%I in ('chcp') do set "JNOTES_CODEPAGE=%%I"
if defined JNOTES_CODEPAGE chcp 65001 >nul

set "MAVEN_OPTS=%MAVEN_OPTS% --enable-native-access=ALL-UNNAMED -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8"
echo JNoteSorter Terminal
call "%JNOTES_MAVEN%" -B --no-transfer-progress "-Dstyle.color=always" compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java "-Dexec.mainClass=xyz.lastcoderslab.jnotes.Main"
set "JNOTES_EXIT_CODE=%ERRORLEVEL%"
if defined JNOTES_CODEPAGE chcp %JNOTES_CODEPAGE% >nul
exit /b %JNOTES_EXIT_CODE%
