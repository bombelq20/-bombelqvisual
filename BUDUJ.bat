@echo off
cd /d "%~dp0"
java -version >nul 2>&1 || (echo Zainstaluj Java 21 JDK z https://adoptium.net i uruchom ponownie. & pause & exit /b 1)
if not exist gradle-8.12 (
  echo Pobieram Gradle...
  powershell -NoProfile -Command "$ProgressPreference='SilentlyContinue'; Invoke-WebRequest https://services.gradle.org/distributions/gradle-8.12-bin.zip -OutFile gradle.zip; Expand-Archive gradle.zip . -Force"
  if errorlevel 1 (echo Nie udalo sie pobrac Gradle. & pause & exit /b 1)
)
call gradle-8.12\bin\gradle.bat build > log.txt 2>&1
if errorlevel 1 (echo BLAD - wyslij mi plik log.txt & pause & exit /b 1)
echo GOTOWE! Mod jest w: build\libs\bombelqvisuals-1.0.0.jar
explorer build\libs
pause
