@echo off
echo GluonFX ile Yemek Planlama Paketleniyor...
echo.

echo [1/3] Proje derleniyor...
echo Lutfen bekleyin, bu islem biraz surebilir...
echo.

mvn clean compile
if errorlevel 1 (
    echo.
    echo HATA: Derleme basarisiz!
    echo Lutfen yukaridaki hata mesajlarini kontrol edin.
    echo.
    echo Cozum onerileri:
    echo 1. Maven kurulu mu? (mvn -version ile kontrol edin)
    echo 2. Java surumu uyumlu mu? (Java 11 veya 17 gerekli)
    echo 3. Internet baglantisi var mi? (Maven bagimliliklari indirir)
    echo.
    pause
    exit /b
)

echo [2/3] GluonFX build calistiriliyor...
echo Lutfen bekleyin, bu islem uzun surebilir...
echo.

mvn gluonfx:build
if errorlevel 1 (
    echo.
    echo HATA: GluonFX build basarisiz!
    echo.
    pause
    exit /b
)

echo [3/3] Native image olusturuluyor...
echo Lutfen bekleyin, bu islem cok uzun surebilir (10-15 dakika)...
echo.

mvn gluonfx:link -Dgluonfx.target=win
if errorlevel 1 (
    echo.
    echo HATA: Native image olusturulamadi!
    echo.
    pause
    exit /b
)

echo.
echo BASARI: Paketleme tamamlandi!
echo Olusturulan dosyalar:
dir target\gluonfx\bin\*.exe

pause