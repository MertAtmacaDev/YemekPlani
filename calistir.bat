@echo off
echo Yemek Planlama Uygulamasi baslatiliyor...
set JFX_PATH=C:\Program Files\Java\javafx-sdk-17.0.16\lib

java --module-path "%JFX_PATH%" --add-modules javafx.controls,javafx.fxml -jar YemekPlani.jar
pause