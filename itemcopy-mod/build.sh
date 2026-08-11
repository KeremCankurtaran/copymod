#!/bin/bash
echo "================================"
echo " ItemCopy Mod - Build Script"
echo "================================"

# Java kontrolü
if ! command -v java &> /dev/null; then
    echo "HATA: Java bulunamadı. Java 21 gerekli."
    echo "Ubuntu/Debian: sudo apt install openjdk-21-jdk"
    echo "Mac: brew install openjdk@21"
    exit 1
fi

# Gradle wrapper yoksa indir
if [ ! -f "./gradlew" ]; then
    echo "Gradle wrapper indiriliyor..."
    curl -sL https://services.gradle.org/distributions/gradle-8.8-bin.zip -o /tmp/gradle.zip
    unzip -q /tmp/gradle.zip -d /tmp/
    ln -sf /tmp/gradle-8.8/bin/gradle ./gradlew
    chmod +x ./gradlew
fi

echo ""
echo "Derleniyor... (ilk sefer 2-3 dakika sürebilir)"
echo ""

./gradlew build

if [ $? -eq 0 ]; then
    echo ""
    echo "================================"
    echo " BAŞARILI!"
    echo " JAR: build/libs/itemcopy-mod-1.0.0.jar"
    echo " Bu dosyayı ~/.minecraft/mods/ klasörüne kopyala."
    echo "================================"
else
    echo "HATA: Derleme başarısız."
    exit 1
fi
