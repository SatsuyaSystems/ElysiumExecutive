@echo off
cd C:\Users\Jibril\IdeaProjects\ElysiumExecutive
echo Building ElysiumExecutive...
call mvn clean package -q
if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo BUILD SUCCESSFUL!
    echo ============================================
    echo.
    dir target\*.jar
    echo.
    echo Plugin JAR has been created successfully!
) else (
    echo.
    echo ============================================
    echo BUILD FAILED!
    echo ============================================
    echo.
)
pause

