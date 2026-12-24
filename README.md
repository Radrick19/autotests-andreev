# Автотесты Books to Scrape и Wikipedia Android

Два независимых набора UI-тестов на Java и TestNG: веб-каталог [Books to Scrape](https://books.toscrape.com/) в Chrome и официальное приложение Wikipedia на Android.

## Покрытие

| Набор | Сценарии |
|---|---|
| Веб — 5 сценариев, 6 запусков тестов | Главная страница каталога; переход в категорию (Travel и Mystery через `@DataProvider`); карточка книги с названием, ценой и наличием; возврат в категорию через хлебные крошки; переход на вторую страницу каталога и обратно. |
| Android — 4 сценария | Вкладка поиска на главном экране; поиск статьи по части названия `Ada Love`; открытие `Alan Turing` из результатов и проверка заголовка; сообщение `No results` для запроса без совпадений. |

Тесты находятся в `src/test/java/tests/{web,mobile}`, Page Objects — в `src/test/java/pages/{web,mobile}`, наборы TestNG — в `src/test/resources`. Каждый тест запускается в отдельной сессии драйвера. Для элементов используются явные ожидания.

Maven устанавливает зависимости из `pom.xml`: TestNG для сценариев и проверок, Selenium WebDriver и WebDriverManager для Chrome, Appium Java Client для управления Android.

## Веб-тесты

Понадобятся JDK 11+ (рекомендуется 21), Maven 3.9+, Google Chrome и интернет. WebDriverManager при первом запуске скачает подходящий ChromeDriver.

```bash
mvn test
```

По умолчанию Chrome запускается в headless-режиме. Для запуска с окном:

```bash
mvn test -Dweb.headless=false
```

Адрес каталога можно переопределить через `-Dweb.baseUrl=https://books.toscrape.com/`.

## Android-тесты

Дополнительно понадобятся Node.js 22 LTS, npm, Android SDK с Platform-Tools (`adb`), Command-line Tools и Build-Tools. Нужен запущенный эмулятор или Android-устройство с включённой отладкой по USB. Для эмулятора подойдёт образ Android 15 (API 35), Google APIs, с архитектурой хоста (ARM64 для Apple Silicon).

1. Укажите `JAVA_HOME` и `ANDROID_HOME` и добавьте `platform-tools` в `PATH`. Пример для macOS с SDK по стандартному пути:

   ```bash
   export JAVA_HOME="$(/usr/libexec/java_home -v 21)"
   export ANDROID_HOME="$HOME/Library/Android/sdk"
   export PATH="$ANDROID_HOME/platform-tools:$PATH"
   ```

   Запустите эмулятор через Android Studio → Device Manager или подключите разблокированное устройство. Убедитесь, что в списке ADB у него статус `device`:

   ```bash
   adb devices -l
   ```

2. Скачайте [официальный APK Wikipedia 50626-r-2026-12-16](https://releases.wikimedia.org/mobile/android/wikipedia/stable/wikipedia-50626-r-2026-12-16.apk) и установите его. Подставьте серийный номер из `adb devices -l`, если он отличается от примера:

   ```bash
   adb -s emulator-5554 install -r /path/to/wikipedia-50626-r-2026-12-16.apk
   ```

   Для ожидаемых текстов используйте английский язык интерфейса устройства и английский как основной язык Wikipedia. Устройству нужен доступ к `en.wikipedia.org`. Тесты проходят экраны знакомства с приложением и закрывают предложения «Year in Review» и виджета поиска, если они появляются.

3. Установите локальный Appium и драйвер UiAutomator2. Оставьте сервер запущенным:

   ```bash
   npm install -g appium@2.19.0
   appium driver install uiautomator2@4.2.9
   appium --address 127.0.0.1 --port 4723
   ```

4. В другом терминале запустите набор:

   ```bash
   mvn -Pmobile test
   ```

   Серийный номер по умолчанию — `emulator-5554`, адрес сервера — `http://127.0.0.1:4723`. Параметры можно переопределить:

   ```bash
   mvn -Pmobile test -Dmobile.udid=emulator-5556 -Dmobile.serverUrl=http://127.0.0.1:4725
   ```

В IntelliJ IDEA можно импортировать `pom.xml` как Maven-проект и запустить нужный TestNG XML из `src/test/resources`. При запуске через IDE параметры `-D…` задаются в VM options.

## Отчёты

При запуске через Maven каждый набор создаёт одну HTML-страницу с результатами: `target/surefire-reports/web/emailable-report.html` или `target/surefire-reports/mobile/emailable-report.html`.

Оба набора проверены на мак ос

| Набор | Окружение | Итог Maven |
|---|---|---|
| Веб | Chrome 159.0.8154.113, headless и с окном | `Tests run: 6, Failures: 0, Errors: 0, Skipped: 0` |
| Android | Эмулятор Android 15 (API 35), ARM64, Appium 2.19.0, UiAutomator2 4.2.9; с чистыми и сохранёнными данными приложения | `Tests run: 4, Failures: 0, Errors: 0, Skipped: 0` |
