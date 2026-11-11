@echo off
rem Tesbih uygulamasini derler, USB ile bagli telefona yukler ve baslatir.
rem Cikti build-log.txt dosyasina yazilir.
cd /d "%~dp0"
set "JAVA_HOME=C:\Users\reazy\Tools\jdk17"
set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "ADB=%ANDROID_HOME%\platform-tools\adb.exe"

echo BASLADI %DATE% %TIME% > build-log.txt
rem Bekci uzerinden ozel istekler (telefona yuklemeden): site yayinla -> derle -> GitHub'a gonder
set "OZEL="
if exist yayinla.flag (
    set "OZEL=1"
    del /q yayinla.flag
    call link-kur.bat
    cd /d "%~dp0"
    echo YAYINLAMA_BITTI >> build-log.txt
)
if exist sadece-derle.flag (
    set "OZEL=1"
    del /q sadece-derle.flag
    call gradlew.bat assembleDebug --offline --console=plain "-Dorg.gradle.java.home=C:/Users/reazy/Tools/jdk17" >> build-log.txt 2>&1
    if errorlevel 1 (
        echo DERLEME_HATASI >> build-log.txt
        if exist gonder.flag del /q gonder.flag
    ) else (echo DERLEME_TAMAM >> build-log.txt)
)
if exist gonder.flag (
    set "OZEL=1"
    del /q gonder.flag
    call github-gonder.bat
    echo GONDERME_BITTI >> build-log.txt
)
if defined OZEL goto end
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
