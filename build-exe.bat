@echo off
set JPACKAGE="C:\Users\lenovo\.jdks\openjdk-27\bin\jpackage.exe"

if exist dist rmdir /s /q dist

%JPACKAGE% --type app-image --name CreditAdvisor --icon icon.ico --input out\artifacts\Kyrsach_jar --main-jar Kyrsach.jar --main-class Main --dest dist --add-modules java.desktop,java.sql,java.logging,java.prefs,jdk.unsupported

echo.
echo Done. The program is in dist\CreditAdvisor
pause