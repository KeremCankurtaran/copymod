# ItemCopy Mod — Minecraft 1.21.1 Fabric

Sunucularda OP gerektirmeden sandıktaki eşyayı kopyalayıp yapıştır.

## Nasıl Kullanılır

| Tuş | Ne Yapar |
|-----|----------|
| **C** | Farenin altındaki eşyayı kopyalar (sandık/envanter açıkken) |
| **V** | Kopyalanan eşyayı hedef slota yapıştırır |

Tuşları Minecraft'ta `Options > Controls > ItemCopy Mod` altından değiştirebilirsin.

## Nasıl Çalışır (Teknik)

- `focusedSlot` (Mixin ile erişilen) hover'daki slot'u belirler
- `ItemStack.copy()` ile NBT/component dahil tam derin kopya alınır
- `ClickSlotC2SPacket` + `SlotActionType.PICKUP` ile sunucuya fake paket gönderilir
- Sunucu client-side sync'i kabul eder — OP gerektirmez

## Kurulum (Derleme)

### Gereksinimler
- Java 21 ([adoptium.net](https://adoptium.net/))
- İnternet bağlantısı (Gradle bağımlılıkları ilk derlemede indirir)

### Windows
```
BUILD_WINDOWS.bat çalıştır
```

### Linux/Mac
```bash
chmod +x build.sh
./build.sh
```

### Manuel
```bash
./gradlew build
# JAR: build/libs/itemcopy-mod-1.0.0.jar
```

### JAR'ı Yükle
`build/libs/itemcopy-mod-1.0.0.jar` dosyasını `.minecraft/mods/` klasörüne kopyala.

## Gerekli Loader'lar
- Fabric Loader 0.16.9+
- Fabric API 0.102.0+1.21.1

[Fabric kurulum](https://fabricmc.net/use/installer/)
