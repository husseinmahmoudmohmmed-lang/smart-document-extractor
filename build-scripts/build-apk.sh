#!/usr/bin/env bash
# بناء APK للتطوير أو الإصدار. يتطلب JDK 17 و Android SDK مثبتين.
set -euo pipefail
cd "$(dirname "$0")/.."

MODE="${1:-debug}"
case "$MODE" in
  debug)   TASK=":app:assembleDebug" ;;
  release) TASK=":app:assembleRelease" ;;
  *) echo "الاستخدام: $0 [debug|release]"; exit 1 ;;
esac

if [ ! -f local.properties ] && [ -z "${ANDROID_HOME:-}${ANDROID_SDK_ROOT:-}" ]; then
  echo "تنبيه: لم يُعثر على Android SDK. ضع ANDROID_HOME أو أنشئ local.properties."
fi

./gradlew --no-daemon clean "$TASK"
echo "تم. ملف APK:"
find app/build/outputs/apk -name "*.apk" -print
