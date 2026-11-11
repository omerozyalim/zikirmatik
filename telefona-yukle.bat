@echo off
rem Tesbih uygulamasini derler, USB ile bagli telefona yukler ve baslatir.
rem Cikti build-log.txt dosyasina yazilir.
cd /d "%~dp0"
set "JAVA_HOME=C:\Users\reazy\Tools\jdk17"
set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"

echo BASLADI %DATE% %TIME% > build-log.txt
echo Derleniyor ve telefona yukleniyor, lutfen bekleyin...
call gradlew.bat installDebug --offline --console=plain "-Dorg.gradle.java.home=C:/Users/reazy/Tools/jdk17" >> build-log.txt 2>&1
if errorlevel 1 (
    echo DERLEME_HATASI >> build-log.txt
    goto end
)
"%ADB%" shell am force-stop co.appvia.zikirmatik >> build-log.txt 2>&1
"%ADB%" shell am start -W -n co.appvia.zikirmatik/com.example.counter.MainActivity >> build-log.txt 2>&1
echo TELEFONDA_BASLATILDI >> build-log.txt
:end
echo BITTI >> build-log.txt
