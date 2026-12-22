#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APK="$ROOT/app/build/outputs/apk/release/PasaMusicPlayer.apk"
DIST="$ROOT/dist"
VERSION_NAME="$("$ROOT/scripts/read-version.sh" name)"
ANDROID_HOME="${ANDROID_HOME:-$HOME/Android/Sdk}"
APKSIGNER="$(ls -1 "$ANDROID_HOME"/build-tools/*/apksigner 2>/dev/null | sort -V | tail -n 1 || true)"

if [[ ! -f "$APK" ]]; then
  echo "Нет файла $APK. Сначала выполните make release." >&2
  exit 1
fi

if [[ -z "$APKSIGNER" ]]; then
  echo "Не найден apksigner в $ANDROID_HOME/build-tools" >&2
  exit 1
fi

"$APKSIGNER" verify --verbose "$APK" >/dev/null

mkdir -p "$DIST"
cp -f "$APK" "$DIST/PasaMusicPlayer.apk"
(
  cd "$DIST"
  sha256sum PasaMusicPlayer.apk > PasaMusicPlayer.apk.sha256
)

cat > "$DIST/RELEASE_NOTES.txt" <<EOF
Pasa Music Player ${VERSION_NAME}

Офлайн-проигрыватель локальной музыки для Android.

Файл: PasaMusicPlayer.apk
Контрольная сумма: см. PasaMusicPlayer.apk.sha256

Установка:
1. Скачайте PasaMusicPlayer.apk.
2. Разрешите установку неизвестных приложений для программы, которой открываете файл.
3. Откройте APK и установите его.

Обновление ставится поверх уже установленного приложения, если APK подписан тем же ключом.
EOF

echo "Готово к выкладке, файлы лежат локально:"
echo "  $DIST/PasaMusicPlayer.apk"
echo "  $DIST/PasaMusicPlayer.apk.sha256"
echo "  $DIST/RELEASE_NOTES.txt"
echo
sha256sum "$DIST/PasaMusicPlayer.apk"
