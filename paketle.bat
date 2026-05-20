@echo off
echo Yemek Planlama EXE Olusturuluyor...
echo.

rem JDK 17 kullan (JDK 23 sorun cikartiyor)
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set PATH=%JAVA_HOME%\bin;%PATH"

rem Proje dizinine git
cd /d "%~dp0"

echo Gerekli dosyalar hazirlaniyor...
if not exist "resources" mkdir resources
if not exist "resources\LICENSE.txt" echo. > resources\LICENSE.txt

echo Paketleme basliyor, lutfen bekleyin...
echo.

jpackage --name "Yemek Planlama" ^
--type exe ^
--input target ^
--main-jar YemekPlani-1.0-SNAPSHOT.jar ^
--main-class com.example.yemekplani.HelloApplication ^
--add-modules javafx.controls,javafx.fxml,javafx.graphics,javafx.base ^
--win-dir-chooser ^
--win-menu ^
--win-menu-group "Yemek Planlama" ^
--win-shortcut ^
--app-version 1.0.0 ^
--vendor "Sirket Adi" ^
--description "Haftalık yemek planlama uygulamasi"

if errorlevel 1 (
    echo.
    echo HATA: Paketleme basarisiz!
    echo.
    echo Cozum onerileri:
    echo 1. JDK 17 kurulu mu?
    echo 2. Proje derlendi mi? (mvn clean package)
    echo 3. JAR dosyasi var mi? (target/YemekPlani-1.0-SNAPSHOT.jar)
    echo.
) else (
    echo.
    echo BASARI: Paketleme tamamlandi!
    echo Olusturulan dosya:
    dir *.exe
    echo.
    echo Bu EXE dosyasi Java kurulu olmayan bilgisayarlarda calisir.
    echo Kurulum sihirbazi, baslat menusu kisayolu ve kaldirma ozelligi vardir.
)

pause