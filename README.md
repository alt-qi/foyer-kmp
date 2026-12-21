# Foyer · lab-6

У каталога и избранного отдельные состояния прокрутки и пагинации. В демо 17 фильмов, по 6 на страницу. Прокрутите вниз, добавьте больше 12 фильмов и удалите шестой. Проверки границ, сбоя, повтора и перезапуска — `./gradlew :shared:desktopTest`.

JDK 21, Android SDK 36.1. Укажите ANDROID_HOME или sdk.dir в локальном local.properties.
На macOS при нескольких JDK можно выполнить `export JAVA_HOME=$( /usr/libexec/java_home -v 21 )`.

- Desktop — `./gradlew :desktopApp:run`
- Android — `./gradlew :androidApp:assembleDebug` или `./gradlew :androidApp:installDebug` с запущенным эмулятором
- iOS — откройте iosApp/Foyer.xcodeproj в Xcode на Mac с Apple Silicon и запустите Foyer на симуляторе iPhone. Сборочная фаза подключает FoyerKit.

Без ключа включается деморежим. Для Кинопоиска задайте KINOPOISK_API_KEY в окружении или корневом local.properties и пересоберите приложение. Не распространяйте сборку с личным ключом. Тесты — `./gradlew desktopTest`.
