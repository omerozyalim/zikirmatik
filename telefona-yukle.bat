@echo off
setlocal EnableDelayedExpansion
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
if exist anahtar.flag (
    set "OZEL=1"
    del /q anahtar.flag
    for /f "usebackq eol=# tokens=1,* delims==" %%a in ("keystore.properties") do set "KS_%%a=%%b"
    if not exist imza mkdir imza
    if exist imza\zikirmatik-upload.jks (echo ANAHTAR_ZATEN_VAR >> build-log.txt) else (
        "%JAVA_HOME%\bin\keytool.exe" -genkeypair -keystore imza\zikirmatik-upload.jks -storetype PKCS12 -alias upload -keyalg RSA -keysize 4096 -validity 10000 -storepass "!KS_storePassword!" -keypass "!KS_storePassword!" -dname "CN=Appvia Growth, O=Appvia Growth, C=TR" >> build-log.txt 2>&1
        if exist imza\zikirmatik-upload.jks (echo ANAHTAR_OLUSTU >> build-log.txt) else (echo ANAHTAR_HATASI >> build-log.txt)
    )
)
if exist aab.flag (
    set "OZEL=1"
    del /q aab.flag
    call gradlew.bat bundleRelease assembleRelease --console=plain "-Dorg.gradle.java.home=C:/Users/reazy/Tools/jdk17" >> build-log.txt 2>&1
    if errorlevel 1 (echo AAB_HATASI >> build-log.txt) else (
        if not exist magaza mkdir magaza
        copy /y app\build\outputs\bundle\release\app-release.aab magaza\zikirmatik-1.0.1.aab >> build-log.txt
        copy /y app\build\outputs\apk\release\app-release.apk magaza\zikirmatik-1.0.1-test.apk >> build-log.txt
        echo AAB_TAMAM >> build-log.txt
    )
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
