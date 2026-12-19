#!/usr/bin/env bash
# 从源码重建「体脂自动同步至小米健康」Xposed 模块 APK。
# 大部分使用者无需运行；仓库已附签名产物 apk/bodyfat-sync-mihealth-v30-debug.apk。
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

# ====== 按本机环境修改 ======
ANDROID_JAR="${ANDROID_JAR:-/opt/android-sdk/platforms/android-37.0/android.jar}"
BT="${BT:-/opt/android-sdk/build-tools/37.0.0}"
XPOSED_API="${XPOSED_API:-$ROOT/app/libs/api-82.jar}"
APKTOOL="${APKTOOL:-$ROOT/tools/apktool.jar}"
BAKSMALI="${BAKSMALI:-$ROOT/tools/baksmali-3.0.3.jar}"
KEYSTORE="${KEYSTORE:-$ROOT/scripts/debug.jks}"
KS_PASS="${KS_PASS:-android}"
KS_ALIAS="${KS_ALIAS:-androiddebugkey}"

OUT="$ROOT/build"
rm -rf "$OUT" && mkdir -p "$OUT/classes"

echo "[1/5] javac"
find app/src/main/java app/stubs -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 -cp "$ANDROID_JAR:$XPOSED_API:app/stubs" \
      -d "$OUT/classes" @"$OUT/sources.txt"

echo "[2/5] d8"
find "$OUT/classes" -name '*.class' > "$OUT/classes.txt"
"$BT/d8" --lib "$ANDROID_JAR" --output "$OUT/classes.dex" @"$OUT/classes.txt"

echo "[3/5] baksmali (dex -> smali)"
java -jar "$BAKSMALI" d "$OUT/classes.dex" -o "$OUT/smali"

echo "[4/5] 合并进壳工程并 apktool b"
# 壳工程由 `apktool d <基准APK> -o build/shell` 得到；首次需自行解包一次。
if [ ! -d "$OUT/shell/smali" ]; then
  echo "请先准备壳工程：apktool d <base.apk> -o $OUT/shell" >&2
  exit 1
fi
cp -r "$OUT/smali/." "$OUT/shell/smali/"
cp app/src/main/AndroidManifest.xml "$OUT/shell/AndroidManifest.xml"
cp -r app/src/main/assets/. "$OUT/shell/assets/"
cp -r app/src/main/res/. "$OUT/shell/res/"
java -jar "$APKTOOL" b "$OUT/shell" -o "$OUT/unsigned.apk"

echo "[5/5] zipalign + apksigner"
"$BT/zipalign" -p -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
"$BT/apksigner" sign --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" \
    --ks-key-alias "$KS_ALIAS" --key-pass "pass:$KS_PASS" \
    --out apk/bodyfat-sync-mihealth-v30-debug.apk "$OUT/aligned.apk"

echo "完成：apk/bodyfat-sync-mihealth-v30-debug.apk"
