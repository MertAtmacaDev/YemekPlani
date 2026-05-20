@echo off
setlocal enabledelayedexpansion
title JDK 23 ve jpackage Ayarlama

echo ==========================================================
echo              JDK 23 ve jpackage Otomatik Ayarlama
echo ==========================================================
echo.

echo [1/3] JDK 23 yolu bulunuyor...
for /f "delims=" %%i in ('dir "C:\Program Files\Java\jdk-23*" /b') do set "JDK_PATH=C:\Program Files\Java\%%i"

if not defined JDK_PATH (
    echo HATA: JDK 23 bulunamadi!
    echo Lutfen JDK 23'yu kurun.
    goto :son
)

echo JDK 23 bulundu: !JDK_PATH!

echo [2/3] Sistem ortam degiskenleri ayarlaniyor...
echo JAVA_HOME ayarlaniyor...
reg add "HKLM\SYSTEM\CurrentControlSet\Control\Session Manager\Environment" /v JAVA_HOME /t REG_SZ /d "!JDK_PATH!" /f

echo PATH guncelleniyor...
for /f "tokens=2*" %%a in ('reg query "HKLM\SYSTEM\CurrentControlSet\Control\Session Manager\Environment" /v PATH') do set "CURRENT_PATH=%%b"

echo !JDK_PATH!\bin PATH'e ekleniyor...
reg add "HKLM\SYSTEM\CurrentControlSet\Control\Session Manager\Environment" /v PATH /t REG_EXPAND_SZ /d "!CURRENT_PATH!;!JDK_PATH!\bin" /f

echo [3/3] Degisiklikler yayinlaniyor...
rundll32 sysdm.cpl,EditEnvironmentVariables

echo.
echo Ayarlar tamamlandi!
echo Lutfen bilgisayari yeniden baslatin veya yeni bir komut istemisi acin.
echo.
echo Yeniden baslattiktan sonra asagidaki komutu test edin:
echo jpackage --version
echo.

:son
echo Programi kapatmak icin bir tusa basin...
pause >nul