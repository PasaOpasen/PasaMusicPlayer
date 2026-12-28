# Проверка на телефоне

Эта папка хранит локальные команды для повторной проверки Pasa Music Player по USB. Код приложения сюда не кладётся.

## Что нужно перед сессией

1. Телефон подключён, отладка по USB включена, `adb devices` показывает `device`.
2. На телефоне стоит debug-сборка `com.pasa.musicplayer`.
3. Музыка играет.
4. В настройках включена «Не гасить экран».
5. Телефон разблокирован. Если появился PIN, его вводит человек.

Debug и release сейчас имеют один пакет и разные подписи. Поверх релиза debug не ставится. Пока отдельного debug-пакета нет, не удаляйте установленный релиз ради проверки.

## Быстрый старт

```bash
cd /home/pasa/Hobby/PasaMusicPlayer
python3 device-debug/pasa_adb.py prepare
python3 device-debug/pasa_adb.py status
python3 device-debug/pasa_adb.py dump
python3 device-debug/pasa_adb.py shot songs
python3 device-debug/pasa_adb.py tab Песни
python3 device-debug/pasa_adb.py settings
python3 device-debug/pasa_adb.py toggle "Компактный список"
```

Скриншоты и XML складываются в `device-debug/out/`. Исходные значения настроек этой сессии лежат в `SETTINGS_BASELINE.md`.

## Полезные системные проверки

```bash
adb shell pidof com.pasa.musicplayer
adb shell dumpsys media_session
adb shell dumpsys window | grep -E "isKeyguardShowing|mCurrentFocus"
adb shell dumpsys window windows | grep KEEP_SCREEN_ON
adb shell dumpsys activity services com.pasa.musicplayer
```

`state=3` значит, что плеер играет. `state=2` значит пауза.

## Как смотреть экран

Сначала `dump`, потом `shot`. После нажатия вкладки или пункта настроек подождите около секунды: дерево доступности иногда обновляется раньше картинки.

`adb shell input text` кириллицу не вводит. Ищите элемент через dump и нажимайте по координатам.

Нижние вкладки листаются свайпом по полосе около `y=1416`. Мини-плеер находится около `y=1280`. Не делайте длинный свайп от центра экрана вниз: он может открыть шторку или задеть системный жест.

## Чего не делать без отдельной просьбы

- Не останавливайте музыку во время длинной проверки.
- Не выключайте «Не гасить экран».
- Не закрывайте приложение кнопкой «Закрыть приложение», если это не цель проверки.
- Не удаляйте очереди, станции, теги и бекап пользователя.
- Не угадывайте PIN.
