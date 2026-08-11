@echo off
echo ================================
echo  ItemCopy Mod - Build Script
echo ================================
echo.

:: Java 21 kontrol
java -version 2>nul
if %errorlevel% neq 0 (
    echo HATA: Java bulunamadi. Java 21 yukle: https://adoptium.net/
    pause
    exit /b 1
)

:: Gradle wrapper indir (ilk kez)
if not exist "gradlew.bat" (
    echo Gradle wrapper indiriliyor...
    powershell -Command "Invoke-WebRequest -Uri 'https://services.gradle.org/distributions/gradle-8.8-bin.zip' -OutFile 'gradle.zip'"
    powershell -Command "Expand-Archive -Path 'gradle.zip' -DestinationPath '.gradle_dist'"
    copy .gradle_dist\gradle-8.8\bin\gradle.bat gradlew.bat
    del gradle.zip
)

echo.
echo Derleniyor... (ilk sefer 2-3 dakika surebilir, bagimliliklar indirilir)
echo.

call gradlew.bat build

if %errorlevel% equ 0 (
    echo.
    echo ================================
    echo  BASARILI!
    echo  JAR dosyasi: build\libs\itemcopy-mod-1.0.0.jar
    echo  Bu dosyayi .minecraft\mods\ klasorune kopyala.
    echo ================================
) else (
    echo.
    echo HATA: Derleme basarisiz.
)
pause
