@echo off
title Zikirmatik Bekci
rem Claude "yukle" deyince proje klasorune yukle.istek dosyasi birakir; bekci bunu gorup telefona yukler.
rem Bu pencereyi kucultup acik birakman yeterli.
cd /d "%~dp0"
echo Zikirmatik bekcisi calisiyor. Pencereyi kucultup acik birakabilirsin.
:loop
if exist yukle.istek (
    del /q yukle.istek
    echo [%TIME%] Yukleme istegi geldi, derleniyor...
    call telefona-yukle.bat
    echo [%TIME%] Bitti.
)
timeout /t 2 /nobreak >nul
goto loop
