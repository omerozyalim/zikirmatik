@echo off
rem Kodu ikinci depoya gonderir (omerozyalim/zikirmatik), su an acik olan dal.
cd /d "%~dp0"
echo BASLADI %DATE% %TIME% > push-log.txt
git remote remove yeni 2>nul
git remote add yeni https://github.com/omerozyalim/zikirmatik.git
git push -u yeni HEAD >> push-log.txt 2>&1
if errorlevel 1 (echo PUSH_HATASI >> push-log.txt) else (echo PUSH_TAMAM >> push-log.txt)
git log --oneline -1 >> push-log.txt
echo BITTI >> push-log.txt
