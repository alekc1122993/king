# Кинг

**Кинг** — лёгкий браузер для Android на WebView: свой поиск, тёмная тема, блокировщик
рекламы и трекеров, свои скрипты и быстрые входы в аккаунты.

![Кинг — браузер без лишнего шума](store/promo/promo-wide-1280x720.png)

<p>
<img alt="Android" src="https://img.shields.io/badge/Android-5.0%2B-3ddc84">
<img alt="ARM" src="https://img.shields.io/badge/ABI-arm64--v8a%20%7C%20armeabi--v7a-blue">
<img alt="Версия" src="https://img.shields.io/badge/версия-3.0-8a2be2">
</p>

## Возможности

- **Поиск «Кинг веб»** и на выбор Google, Яндекс, DuckDuckGo.
- **Вкладки, история, закладки, загрузки** — всё в одном меню.
- **Блокировщик рекламы и трекеров** на уровне запросов (без внешних расширений).
- **Тёмная тема**, свои шрифты и обои, аккуратные системные панели.
- **Перевод сайтов** и переключение «телефон / компьютер» (User-Agent).
- **Свои скрипты**: пользовательские JS-правки страниц.
- **Быстрый вход** в Google, Яндекс, GitHub и VK из настроек.
- **Камера, микрофон, геолокация** — только если сам включил в настройках.
- **Поддержать автора** — Boosty, DonationAlerts, ЮMoney, USDT (TON) и TON прямо в настройках.
- **Реклама** — один баннер внизу экрана; выключается в настройках.
- Без нативного кода: **один APK на ARMv7, ARMv8 (32-бит) и ARM64**.

## Установка

1. Скачай `King.apk` из [Releases](../../releases).
2. Открой файл на телефоне и разреши установку из этого источника.
3. Android 5.0 (API 21) и новее.

Обновления встают поверх: релизы подписаны одним ключом.

## Сборка

Нужны JDK 8+, `android.jar` (platform 33), `r8.jar` и `apksig.jar` из Android SDK
build-tools. Скрипт `tools/fetch.sh` копирует их из установленного SDK:

```sh
export ANDROID_HOME=$HOME/Android/Sdk
./tools/fetch.sh          # android.jar, r8.jar, apksig.jar, debug.keystore
./build.sh                # соберёт и подпишет King.apk (без рекламного SDK)
```

Сборка с рекламой и AAB — через Gradle (нужны SDK 35 и JDK 17):

```sh
gradle :app:assembleRelease   # APK с AdMob
gradle :app:bundleRelease     # AAB для Google Play
```

Структура:

| Путь | Что это |
|---|---|
| `src/ru/king/web/*.java` | Исходники: браузер, настройки, скрипты, обои |
| `app/AndroidManifest.xml` | Манифест (эталон; в сборку идёт `base.apk`) |
| `app/assets/` | Шрифты и прочие ассеты |
| `base.apk` | Оболочка: манифест, иконка, resources.arsc |
| `build.sh` | javac → D8 → упаковка → подпись |
| `app/build.gradle` | Gradle-сборка с Google Mobile Ads и AAB |
| `Sign.java` | Подпись APK схемами v1+v2+v3 |
| `store/promo/` | Промо-картинки и тексты для соцсетей |

## Архитектуры

В приложении нет нативного кода (ни `lib/`, ни `.so`), поэтому DEX одинаков для всех
устройств. Поддерживаются:

- `armeabi-v7a` — ARMv7 и ARMv8 в 32-битном режиме;
- `arm64-v8a` — 64-битные ARM.

Версию и архитектуру устройства видно в настройках → «О программе».

## Лицензия

MIT — см. [LICENSE](LICENSE).
