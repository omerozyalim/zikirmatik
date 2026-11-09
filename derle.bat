@echo off
rem Sadece derler (telefona yuklemez). Cikti: build-log.txt
cd /d "%~dp0"
set "JAVA_HOME=C:\Users\reazy\Tools\jdk17"
echo BASLADI %DATE% %TIME% > build-log.txt
call gradlew.bat assembleDebug --console=plain "-Dorg.gradle.java.home=C:/Users/reazy/Tools/jdk17" >> build-log.txt 2>&1
if errorlevel 1 (echo DERLEME_HATASI >> build-log.txt) else (echo DERLEME_TAMAM >> build-log.txt)
echo BITTI >> build-log.txt
