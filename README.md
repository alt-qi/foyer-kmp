# Foyer · lab-2

Изолированный граф initKoin объединяет dataModule, domainModule и три feature-модуля. Стартовый экран получает локальный фильм через UseCase. Проверка графа — `./gradlew :shared:desktopTest`.

JDK 21, Android SDK 36.1. Укажите ANDROID_HOME или sdk.dir в локальном local.properties.
На macOS при нескольких JDK можно выполнить `export JAVA_HOME=$( /usr/libexec/java_home -v 21 )`.

- Desktop — `./gradlew :desktopApp:run`
- Android — `./gradlew :androidApp:assembleDebug` или `./gradlew :androidApp:installDebug` с запущенным эмулятором
- iOS — откройте iosApp/Foyer.xcodeproj в Xcode на Mac с Apple Silicon и запустите Foyer на симуляторе iPhone. Сборочная фаза подключает FoyerKit.
