@echo off
title InnSync - Hotel Management & Booking System

:: Enable ANSI colour support and UTF-8 code page
chcp 65001 > nul
reg add HKCU\Console /v VirtualTerminalLevel /t REG_DWORD /d 1 /f > nul 2>&1

echo.
echo  Compiling sources...

javac -cp "lib/sqlite-jdbc.jar" -d bin src/exception/*.java src/model/*.java src/service/*.java src/Main.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo  [ERROR] Compilation failed. Fix errors above and try again.
    pause
    exit /b 1
)

echo  Compilation successful. Launching...
echo.

java --enable-native-access=ALL-UNNAMED -cp "bin;lib/sqlite-jdbc.jar" Main

echo.
echo  Session ended.
pause
