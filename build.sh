#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
rm -rf classes dex signclasses
mkdir -p classes dex signclasses
javac -source 8 -target 8 -classpath tools/android.jar -d classes $(find src -name '*.java')
java -cp tools/r8.jar com.android.tools.r8.D8 --min-api 21 --lib tools/android.jar --output dex $(find classes -name '*.class')
javac -cp tools/apksig.jar -d signclasses Sign.java
python3 - <<'PY'
import os, zipfile, shutil
shutil.copy('base.apk', 'app-unsigned.apk')
with zipfile.ZipFile('app-unsigned.apk', 'a') as z:
    z.write('dex/classes.dex', 'classes.dex', zipfile.ZIP_DEFLATED)
    for base, dirs, files in os.walk('app/assets'):
        for f in files:
            full = os.path.join(base, f)
            arc = os.path.relpath(full, 'app')
            comp = zipfile.ZIP_STORED if f.lower().endswith('.ttf') else zipfile.ZIP_DEFLATED
            z.write(full, arc, comp)
PY
java -cp tools/apksig.jar:signclasses Sign tools/debug.keystore app-unsigned.apk King.apk
ls -lh King.apk
