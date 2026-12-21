# Foyer

Каталог фильмов на Kotlin Multiplatform и Compose Multiplatform для Android, Desktop и iOS. Откройте фильм, нажмите на сердце и перейдите в избранное. На ширине от 820 dp выбранная карточка остаётся рядом со списком. В профиле можно переключать русский и английский языки.

## Запуск

Нужны JDK 21, Android SDK Platform 36.1 и Build Tools 35.0.0. Укажите путь к SDK через `ANDROID_HOME` или `sdk.dir` в корневом `local.properties`. Для первой загрузки зависимостей нужен интернет. На Windows используйте `gradlew.bat`. Пример для macOS с SDK в стандартной папке и несколькими JDK.

```sh
git clone https://github.com/alt-qi/foyer-kmp.git
cd foyer-kmp
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export ANDROID_HOME="$HOME/Library/Android/sdk"
./gradlew :desktopApp:run
```

Android, с запущенным эмулятором или подключённым устройством.

```sh
./gradlew :androidApp:assembleDebug :androidApp:installDebug
"$ANDROID_HOME/platform-tools/adb" shell am start -n dev.foyer.android/.MainActivity
```

Для iOS откройте `iosApp/Foyer.xcodeproj` на Mac с Apple Silicon и выберите схему Foyer и симулятор iPhone. Фаза Build FoyerKit собирает и подключает общий фреймворк. В Xcode для физического устройства понадобится выбрать команду подписи. Пример сборки для симулятора с установленным iPhone 16.

```sh
export DEVELOPER_DIR=/Applications/Xcode.app/Contents/Developer
./gradlew :shared:compileKotlinIosArm64
xcodebuild -project iosApp/Foyer.xcodeproj -scheme Foyer -configuration Debug \
  -destination 'platform=iOS Simulator,name=iPhone 16' \
  -derivedDataPath build/ios CODE_SIGNING_ALLOWED=NO build
xcrun simctl bootstatus "iPhone 16" -b
xcrun simctl install "iPhone 16" build/ios/Build/Products/Debug-iphonesimulator/Foyer.app
xcrun simctl launch "iPhone 16" dev.foyer.ios
```

## Источник данных

Без ключа включается **демо** с 17 вымышленными фильмами и рисованными афишами. Для [Kinopoisk API Unofficial](https://kinopoiskapiunofficial.tech/) задайте переменную окружения `KINOPOISK_API_KEY` или добавьте строку `KINOPOISK_API_KEY=ваш_ключ` в исключённый из Git корневой `local.properties`. Повторите команду сборки. Значение попадает в локальный бинарный файл, поэтому не публикуйте его и не добавляйте ключ в Git.

Ktor запрашивает страницы TOP_250_MOVIES и подробности по ID. При ошибке приложение показывает причину и доступные данные из Room. Сетевой каталог и демо используют разные файлы. На Desktop это `~/.foyer/films.db` и `~/.foyer/demo.db`. Чтобы проверить офлайн-режим, сначала сохраните фильм и откройте его детали. Закройте приложение, отключите сеть, запустите снова и удалите фильм из избранного. После ещё одного запуска изменение должно сохраниться. Без локальной копии постера показывается иллюстрация.

## Устройство проекта

- `core/domain` содержит модели, интерфейсы репозиториев и операции чтения и записи. `core/network` преобразует DTO в Film. `core/db` хранит записи и обе схемы Room.
- `shared` объединяет репозитории, Koin и Nav3. Экраны `features/main`, `detail`, `favorites` и `profile` получают состояние через ViewModel и UseCase. В `core/ui` находятся компоненты и Compose Resources.
- При прокрутке каталог получает следующую страницу и обновляет записи по ID в транзакции. Избранное наблюдает упорядоченный диапазон Room с LIMIT и одной дополнительной строкой. После удаления Room заново выдаёт текущий диапазон.

Ветка `main` содержит итог. Ветки `lab-1`…`lab-9` последовательно добавляют платформы, Koin, Ktor, Room, офлайн-кэш и MVVM, пагинацию, Nav3, локализацию и адаптивность. У каждой свой README.

## Проверки

```sh
./gradlew desktopTest :desktopApp:test
./gradlew :androidApp:connectedDebugAndroidTest
```

Первая команда включает тест окна в графической сессии. Для второй нужен эмулятор или устройство. [Сценарии, охват и ограничения](CHECKS.md).
