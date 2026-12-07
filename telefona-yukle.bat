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
    call gradlew.bat assembleDebug --console=plain "-Dorg.gradle.java.home=C:/Users/reazy/Tools/jdk17" >> build-log.txt 2>&1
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
if exist gonder2.flag (
    set "OZEL=1"
    del /q gonder2.flag
    call github-yeni.bat
    echo GONDERME2_BITTI >> build-log.txt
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
        copy /y app\build\outputs\bundle\release\app-release.aab magaza\zikirmatik-1.2.0.aab >> build-log.txt
        copy /y app\build\outputs\apk\release\app-release.apk magaza\zikirmatik-1.2.0-test.apk >> build-log.txt
        echo AAB_TAMAM >> build-log.txt
    )
)
if exist sha.flag (
    set "OZEL=1"
    del /q sha.flag
    for /f "usebackq eol=# tokens=1,* delims==" %%a in ("keystore.properties") do set "KS_%%a=%%b"
    echo DEBUG_SHA >> build-log.txt
    "%JAVA_HOME%\bin\keytool.exe" -list -v -keystore "%USERPROFILE%\.android\debug.keystore" -alias androiddebugkey -storepass android 2>&1 | findstr /i "SHA1 SHA256" >> build-log.txt
    echo UPLOAD_SHA >> build-log.txt
    "%JAVA_HOME%\bin\keytool.exe" -list -v -keystore imza\zikirmatik-upload.jks -alias upload -storepass "!KS_storePassword!" 2>&1 | findstr /i "SHA1 SHA256" >> build-log.txt
)
if exist imza.flag (
    set "OZEL=1"
    del /q imza.flag
    rem Telefondaki Play surumunun gercek imzasini ve son giris hatalarini yazar
    echo PLAY_IMZA >> build-log.txt
    set "APKP="
    for /f "tokens=2 delims=:" %%p in ('"%ADB%" shell pm path co.appvia.zikirmatik') do if not defined APKP set "APKP=%%p"
    echo APK=!APKP! >> build-log.txt
    "%ADB%" pull "!APKP!" play-base.apk >> build-log.txt 2>&1
    set "APKSIGNER="
    for /d %%v in ("%ANDROID_HOME%\build-tools\*") do if exist "%%v\apksigner.bat" set "APKSIGNER=%%v\apksigner.bat"
    call "!APKSIGNER!" verify --print-certs play-base.apk 2>&1 | findstr /i "SHA-1 SHA-256" >> build-log.txt
    echo GIRIS_LOG >> build-log.txt
    "%ADB%" logcat -d -t 2000 2>&1 | findstr /i "credential googleid FirebaseAuth zikirmatik.*error" >> build-log.txt
)
if defined OZEL goto end
rem temiz.flag: test uygulamasinin verilerini siler (sifirdan kurulmus gibi acilir)
if exist temiz.flag (
    del /q temiz.flag
    "%ADB%" uninstall co.appvia.zikirmatik.debug >> build-log.txt 2>&1
    echo VERI_SILINDI >> build-log.txt
)
call gradlew.bat installDebug --console=plain "-Dorg.gradle.java.home=C:/Users/reazy/Tools/jdk17" >> build-log.txt 2>&1
if errorlevel 1 (
    echo DERLEME_HATASI >> build-log.txt
    goto end
)
"%ADB%" shell am force-stop co.appvia.zikirmatik.debug >> build-log.txt 2>&1
"%ADB%" shell am start -W -n co.appvia.zikirmatik.debug/com.example.counter.MainActivity >> build-log.txt 2>&1
"%ADB%" shell dumpsys package co.appvia.zikirmatik.debug | findstr /i "lastUpdateTime versionName" >> build-log.txt 2>&1
echo TELEFONDA_BASLATILDI >> build-log.txt
:end
echo BITTI >> build-log.txt
