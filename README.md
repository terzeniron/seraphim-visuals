# Seraphim Visuals

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.11-2b2f35?style=flat-square)
![Fabric](https://img.shields.io/badge/Loader-Fabric-2b2f35?style=flat-square)
![Version](https://img.shields.io/badge/Version-alpha--1.0-474a51?style=flat-square)
![License](https://img.shields.io/badge/License-ARR-474a51?style=flat-square)

Визуальный мод для Minecraft на Fabric: гибкий HUD, темы оформления, косметика и маркеры событий — в одном моде.

**Сайт:** https://seraphim.seraphimvisuals.workers.dev/
**Discord:** https://discord.com/invite/6dTvPANzM4

---

## Возможности

- **Visuals** — визуальные модули с тонкой настройкой отрисовки и эффектов.
- **HUD** — настраиваемые элементы интерфейса: координаты, броня, эффекты, таймеры, список модулей.
- **Темы** — категория «Темы» в ClickGUI: облегчённый и расширенный режимы, свои цветовые схемы.
- **Косметика** — шляпы, крылья, питомцы и цвета; синхронизация по нику между игроками с модом.
- **Event Marker** — отметки событий на текущей анархии через FunTime Events API.
- **Профили** — сохранение и перенос настроек между сборками.

## Требования

| Компонент | Версия |
|---|---|
| Minecraft | 1.21.11 |
| Fabric Loader | 0.19.5+ |
| Fabric API | 0.141.6+1.21.11 |

## Установка

1. Установите [Fabric Loader](https://fabricmc.net/use/installer/) для Minecraft 1.21.11.
2. Скачайте [Fabric API](https://modrinth.com/mod/fabric-api) и Seraphim Visuals.
3. Поместите оба `.jar` в папку `mods` вашего профиля.
4. Запустите игру и откройте меню мода клавишей `Right Shift`.

## Скачать

Готовые сборки публикуются в разделе [Releases](../../releases/latest).

## Настройки

| Путь | Назначение |
|---|---|
| `SeraphimVisuals/configs/` | Профили и конфиги модулей |
| `SeraphimVisuals/cosmetics_identity.json` | Локальный секрет для синхронизации косметики |

## Косметика

Косметика привязывается к нику и хранится в открытой базе. Клиент читает данные через CDN, а изменения отправляет через защищённый воркер с проверкой claim-токена (SHA-256). Секрет генерируется автоматически при первом запуске и не покидает ваш компьютер в открытом виде.

## Лицензия

**All Rights Reserved (ARR).**

Copyright (c) 2026 Seraphim Visuals

No permission is granted to use, copy, modify, merge, publish, distribute, sublicense, and/or sell copies of this software or its files, except with explicit written permission from the copyright holder.

## Дисклеймер

Проект не связан с Mojang Studios, FunTime или HolyWorld. Minecraft — торговая марка Mojang Studios. Правила серверов различаются: перед использованием сторонних модификаций проверьте правила конкретного сервера.
