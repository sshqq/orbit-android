<p align="center">
  <img src="TMessagesProj/src/main/ic_launcher-playstore.png" alt="Orbit" width="160">
</p>

# Orbit для Android

Клієнт месенджера Orbit для Android 6.0 і новіших. Працює лише із сервером
Orbit: адреса, DC і публічний ключ вбудовані у застосунок, змінити їх у
налаштуваннях не можна.

- Вхід за номером `+384 XXX XXX XXX`. Номер видає бот
  [@orbit_login_bot](https://t.me/orbit_login_bot), кнопка є на екрані входу.
- Відкриває посилання `orbit://…` і `https://getorbit.click/…`. Посилання
  `t.me` відкриваються у браузері.
- Має власний ідентифікатор `click.getorbit.android`, тому не заважає Telegram
  на тому самому телефоні.
- Не потребує Firebase: сповіщення приходять через власне з'єднання, яке
  тримає фонова служба. Якщо вони зникають, дозвольте Orbit роботу у фоні в
  налаштуваннях телефону.

## Де що налаштовується

| Що | Файл |
|---|---|
| Ідентифікатор застосунку, версія | `APP_PACKAGE`, `APP_VERSION_NAME`, `APP_VERSION_CODE` у [gradle.properties](gradle.properties) |
| Назва | `AppName` у `TMessagesProj/src/main/res/values*/strings.xml` |
| api_id та api_hash | `APP_ID`, `APP_HASH` у `TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java` |
| Код країни +384 | `TMessagesProj/src/main/assets/countries.txt` |
| Посилання, які відкриває застосунок | `TMessagesProj/src/main/AndroidManifest.xml` |
| Іконка | `TMessagesProj/src/main/res/mipmap-*/ic_launcher*` |
| Збірка на GitHub | [.github/workflows/android.yml](.github/workflows/android.yml) |

Як випустити нову версію і як працює перевірка оновлень, описано в
[docs/updates.md](docs/updates.md).

## Збірка на GitHub

Власний комп'ютер для цього не потрібен. Відкрийте Actions → **Android** →
Run workflow і виберіть варіант:

| Варіант | Що робить |
|---|---|
| `java` | лише перевіряє, що код компілюється, APK не створює |
| `arm64-v8a` | APK для перевірки на сучасному телефоні |
| `all` | APK для випуску, підтримує `armeabi-v7a`, `arm64-v8a`, `x86` і `x86_64` |

Готовий APK і файл `SHA256SUMS` будуть в артефактах запуску. Назва
закінчується на `-release.apk`, якщо задано ключ підпису, або на `-test.apk`,
якщо використано тестовий. Як задати ключ, описано в
[docs/updates.md](docs/updates.md#ключ-підпису).

## Збірка на своєму комп'ютері

Потрібні Git, JDK 17 і Android SDK з такими пакетами: `platforms;android-36`,
`build-tools;36.0.0`, `ndk;27.2.12479018`, `cmake;3.22.1`. Gradle може
зайняти до 8 ГБ пам'яті, це задає `org.gradle.jvmargs` у `gradle.properties`.

1. Завантажте код разом із підмодулями:

   ```bash
   git clone https://github.com/sshqq/orbit-android.git
   cd orbit-android
   git submodule update --init --depth=1
   ```

2. Вкажіть шлях до Android SDK у змінній `ANDROID_HOME` або рядком
   `sdk.dir=…` у файлі `local.properties`.

3. Створіть ключ підпису. Для власних проб підійде тестовий, з паролями, які
   вже записані в `gradle.properties`:

   ```bash
   keytool -genkeypair -keystore TMessagesProj/config/release.keystore \
     -alias androidkey -storepass android -keypass android \
     -keyalg RSA -keysize 2048 -validity 3650 -dname "CN=Orbit Test"
   ```

4. Зберіть APK:

   ```bash
   ./gradlew :TMessagesProj_AppStandalone:assembleAfatStandalone
   ```

   У Windows команда починається з `gradlew.bat`.

Результат: `TMessagesProj_AppStandalone/build/outputs/apk/afat/standalone/app.apk`.

## Автор

[sshqq](https://github.com/sshqq)

## Ліцензія

Orbit для Android створений на основі
[Telegram для Android](https://github.com/DrKLO/Telegram) і поширюється за
ліцензією **GNU GPL версії 2 або новішої** ([LICENSE](LICENSE)).
