# SoundBlocker

Forge 1.8.9 / Fabric 1.21.11 - blocks chosen sounds. GUI with the list of every sound you can mute.

**Minecraft:** 1.8.9 / 1.21.11 · **Лоадер:** Forge / Fabric

## Что делает

- Блокирует выбранные звуки — точечно, по id
- Свой экран со списком звуков (на Fabric — через ModMenu)
- Две версии: 1.8.9 (Forge) и 1.21.11 (Fabric)

## 📦 Готовый файл

| Куда | Файл |
|---|---|
| `1.8.9-forge/bin` | `SoundBlocker-3.0.jar` |
| `1.21.11-fabric/bin` | `soundblocker-1.0.0.jar` |

## 🚀 Установка

1. Поставить **Forge / Fabric** для Minecraft **1.8.9 / 1.21.11**.
2. Для Fabric нужен **Fabric API** в папке `mods`.
3. Кинуть jar из `bin/` в `.minecraft/mods`.

## 🔨 Сборка

```powershell
cd '1.8.9-forge'
.\gradlew.bat build
```

```powershell
cd '1.21.11-fabric'
.\gradlew.bat build
```

Готовый jar появится в `build/libs/`.

> Нужен JDK: **21** для Fabric 1.21.x, **8** для Forge 1.16.5 и 1.8.9 (там ещё старый Gradle 4.5).

## 🗂 Структура

```
1.8.9-forge/   -> исходники + готовый jar
1.21.11-fabric/   -> исходники + готовый jar
```

## 📄 Лицензия

MIT — делай что хочешь, только сохрани копирайт. См. [LICENSE](LICENSE).

---

Часть коллекции **ZimSoft** → [все проекты](https://github.com/Zimberkik)
