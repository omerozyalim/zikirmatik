@echo off
rem Davet linki sayfasini Firebase Hosting'e yukler (zikirmatik-f05b2.web.app).
cd /d "%~dp0hosting"
echo BASLADI %DATE% %TIME% > "%~dp0link-log.txt"
node -v >> "%~dp0link-log.txt" 2>&1
rem Kullanim istatistigi sorusunu atla (konsola yazamadigimiz icin)
set "CS=%USERPROFILE%\.config\configstore"
if not exist "%CS%\firebase-tools.json" (
    mkdir "%CS%" 2>nul
    > "%CS%\firebase-tools.json" echo {"usage": false}
)
echo GIRIS >> "%~dp0link-log.txt"
call npx -y firebase-tools@13.29.1 login >> "%~dp0link-log.txt" 2>&1
echo YUKLEME >> "%~dp0link-log.txt"
call npx -y firebase-tools@13.29.1 deploy --only hosting --project zikirmatik-f05b2 --non-interactive >> "%~dp0link-log.txt" 2>&1
echo BITTI >> "%~dp0link-log.txt"
