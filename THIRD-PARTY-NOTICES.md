# Third-party notices

Seraphim Visuals (далее — «проект») распространяется под лицензией
**Source-available / All Rights Reserved** (см. `LICENSE`).

Проект использует и/или включает сторонние компоненты. Они **не** покрываются
лицензией проекта и остаются под своими лицензиями. При распространении сборок
обязательно сохранение их уведомлений об авторских правах.

Дата проверки: 06.12.2026

---

## 1. Компоненты, вложенные в сборку (`src/main/resources/META-INF/jars`)

| Компонент | Версия | Лицензия | Как используется |
|---|---|---|---|
| `club.minnced:java-discord-rpc` | 2.0.2 | **Apache-2.0** | Java-обёртка Discord RPC, вложенный JAR |
| `com.github.MinnDevelopment:discord-rpc-release` (native `discord-rpc`) | 3.3.0 | **MIT** | Нативные библиотеки Discord RPC (dll/dylib/so), вложенный JAR |

Компонентов под AGPL-3.0 в сборке больше нет. Библиотека
`dev.redstones.mediaplayerinfo:media-player-info` удалена; метаданные
медиаплеера считываются собственной реализацией через Windows SMTC/PowerShell,
без сторонних AGPL-зависимостей.

### Обязательства

- **Apache-2.0** (`java-discord-rpc`): сохранять текст лицензии и уведомления,
  указывать изменения. Полный текст: `THIRD-PARTY-LICENSES/Apache-2.0.txt`.
- **MIT** (`discord-rpc`): сохранять уведомление об авторских правах и текст
  лицензии. Полный текст: `THIRD-PARTY-LICENSES/MIT-discord-rpc.txt`.

Вложенные JAR не содержат файлов лицензий, поэтому тексты включены в
репозиторий и в сам JAR (`META-INF/licenses/`), а также должны
распространяться вместе со сборкой.

---

## 2. Зависимости сборки и среды выполнения (не вложены в JAR)

| Компонент | Лицензия | Примечание |
|---|---|---|
| Fabric Loader | Apache-2.0 | загружается отдельно пользователем |
| Fabric API | Apache-2.0 | загружается отдельно пользователем |
| Yarn mappings | CC0-1.0 | маппинги, только для разработки |
| Fabric Loom (Gradle plugin) | Apache-2.0 | инструмент сборки |
| Gradle Wrapper (`gradlew`, `gradle/wrapper`) | Apache-2.0 | стандартный wrapper |

Эти компоненты не распространяются вместе с модом, но требуются для сборки или
работы. Их лицензии применяются к соответствующим файлам и артефактам.

---

## 3. Шрифты и графика

| Файл | Лицензия | Статус |
|---|---|---|
| `assets/seraphimvisuals/fonts/wixmadefortext-medium.ttf`, `fonts/msdf/text.json`, `fonts/msdf/text.png` | **Wix Madefor Text** — SIL OFL 1.1 | основной шрифт интерфейса и его MSDF-атлас; текст лицензии: `assets/seraphimvisuals/fonts/OFL-Wix-Madefor.txt` |
| `assets/seraphimvisuals/fonts/polairis/expensive/inter-*.json`, `inter-*.png` | **Inter** — SIL OFL 1.1 | готовые MSDF-атласы; текст лицензии: `assets/seraphimvisuals/fonts/OFL-Inter.txt` |
| `assets/seraphimvisuals/fonts/icons.ttf`, `icon2.ttf`, `categoryicons.ttf`, `guiicons.ttf` | иконки проекта | созданы для проекта (Glyphter); сторонние коммерческие шрифты не используются |
| Текстуры/иконки проекта | All Rights Reserved | созданы для проекта |
| Ассеты Minecraft | Mojang / Microsoft | не распространяются, права у Mojang |

Коммерческих шрифтов (в частности Suisse Int'l) в исходниках и сборке больше
нет. Все включённые шрифты распространяются по SIL OFL 1.1; их тексты лежат
рядом с файлами шрифтов и в `THIRD-PARTY-LICENSES/`.

---

## 4. Лицензионный статус проекта

Проект распространяется как **Source-available / All Rights Reserved (ARR)**.
Это **не Open Source**: исходный код доступен для просмотра и проверки
безопасности, но копирование, изменение, сборка и распространение без явного
письменного разрешения автора запрещены.

Сторонние компоненты остаются под своими лицензиями. Их наличие не делает
проект Open Source и не меняет лицензию проекта. Компонентов под AGPL, GPL или
SSPL в сборке нет.

---

## 5. Что делать при публикации сборки

1. Не удалять из репозитория и дистрибутива `LICENSE`,
   `THIRD-PARTY-NOTICES.md` и каталог `THIRD-PARTY-LICENSES/`.
2. Сохранять тексты лицензий шрифтов рядом с файлами шрифтов
   (`OFL-Wix-Madefor.txt`, `OFL-Inter.txt`).
3. Сохранять уведомления и тексты лицензий вложенных JAR (Apache-2.0, MIT).
4. При обновлении вложенных JAR или шрифтов обновлять этот файл.
5. В описании релиза указывать, что исходники **доступны для просмотра**, но
   проект **не является Open Source**.
