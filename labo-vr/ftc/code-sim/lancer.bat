@echo off
rem Compile et lance le Control Hub simulé (Java 17 ou plus ; celui de WPILib convient :
rem C:\Users\Public\wpilib\2026\jdk\bin doit être dans le PATH).
cd /d %~dp0
if exist build rmdir /s /q build
mkdir build
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d build @sources.txt || exit /b 1
del sources.txt
java -cp build labo.Simulateur %*
