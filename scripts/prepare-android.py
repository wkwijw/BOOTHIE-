#!/usr/bin/env python3
"""Install boothie's vector/adaptive launcher icons and camera permission."""
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "android" / "app" / "src" / "main" / "res"
MANIFEST = ROOT / "android" / "app" / "src" / "main" / "AndroidManifest.xml"

if not MANIFEST.exists():
    raise SystemExit("AndroidManifest.xml was not found. Run 'npx cap add android' first.")

(RES / "drawable").mkdir(parents=True, exist_ok=True)
(RES / "values").mkdir(parents=True, exist_ok=True)
(RES / "mipmap-anydpi-v26").mkdir(parents=True, exist_ok=True)

legacy_icon = r'''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#FFF0F5" android:pathData="M0,0h108v108h-108z" />
    <path android:fillColor="#E7A4BD" android:strokeColor="#98536F" android:strokeWidth="2.5" android:strokeLineJoin="round"
        android:pathData="M31,39 C31,35 34,32 38,32 H47 L53,25 C54,23 56,22 59,22 H63 C66,22 68,23 70,25 L76,32 H80 C84,32 87,35 87,39 V76 C87,80 84,83 80,83 H38 C34,83 31,80 31,76 Z" />
    <path android:fillColor="#FFFDFE" android:strokeColor="#98536F" android:strokeWidth="2.5" android:pathData="M73,56 A17,17 0,1 1,39 56 A17,17 0,1 1,73 56" />
    <path android:fillColor="#E7A4BD" android:pathData="M64,56 A8,8 0,1 1,48 56 A8,8 0,1 1,64 56" />
    <path android:fillColor="#E7A4BD" android:strokeColor="#98536F" android:strokeWidth="2" android:strokeLineJoin="round"
        android:pathData="M44,25 C33,15 27,17 26,22 C25,27 32,32 45,34 C51,35 52,30 44,25 Z M57,25 C68,15 74,17 75,22 C76,27 69,32 56,34 C50,35 49,30 57,25 Z" />
    <path android:fillColor="#FFF8FB" android:strokeColor="#98536F" android:strokeWidth="1.5" android:pathData="M50,30 A4,4 0,1 1,42 30 A4,4 0,1 1,50 30" />
    <path android:fillColor="#98536F" android:pathData="M56,70 C51,66 47,63 47,59 C47,54 53,52 56,57 C59,52 65,54 65,59 C65,63 61,66 56,70 Z" />
    <path android:fillColor="#FFFFFF" android:pathData="M88,18l2,5 5,2 -5,2 -2,5 -2,-5 -5,-2 5,-2z" />
    <path android:fillColor="#FFFFFF" android:pathData="M20,68l2,4 4,2 -4,2 -2,4 -2,-4 -4,-2 4,-2z" />
</vector>
'''

foreground_icon = r'''<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="108dp" android:height="108dp" android:viewportWidth="108" android:viewportHeight="108">
    <path android:fillColor="#FFFDFE" android:strokeColor="#98536F" android:strokeWidth="4" android:strokeLineJoin="round"
        android:pathData="M19,43 C19,38 23,34 28,34 H39 L46,25 C48,22 51,21 54,21 H61 C64,21 67,22 69,25 L76,34 H80 C85,34 89,38 89,43 V76 C89,81 85,85 80,85 H28 C23,85 19,81 19,76 Z" />
    <path android:fillColor="#F0B6CC" android:strokeColor="#98536F" android:strokeWidth="3" android:pathData="M73,59 A19,19 0,1 1,35 59 A19,19 0,1 1,73 59" />
    <path android:fillColor="#FFF8FB" android:pathData="M64,59 A10,10 0,1 1,44 59 A10,10 0,1 1,64 59" />
    <path android:fillColor="#E7A4BD" android:strokeColor="#98536F" android:strokeWidth="3" android:strokeLineJoin="round"
        android:pathData="M42,25 C29,13 22,16 22,22 C22,29 33,34 45,36 C51,37 52,31 42,25 Z M59,25 C72,13 79,16 79,22 C79,29 68,34 56,36 C50,37 49,31 59,25 Z" />
    <path android:fillColor="#FFF8FB" android:strokeColor="#98536F" android:strokeWidth="2" android:pathData="M57,75 C52,71 49,68 49,64 C49,59 55,57 57,62 C60,57 66,59 66,64 C66,68 62,71 57,75 Z" />
    <path android:fillColor="#FFFFFF" android:pathData="M86,18l2,5 5,2 -5,2 -2,5 -2,-5 -5,-2 5,-2z" />
    <path android:fillColor="#FFFFFF" android:pathData="M17,71l2,4 4,2 -4,2 -2,4 -2,-4 -4,-2 4,-2z" />
</vector>
'''

colors = r'''<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="boothie_icon_background">#FFF0F5</color>
</resources>
'''

adaptive_icon = r'''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/boothie_icon_background" />
    <foreground android:drawable="@drawable/ic_boothie_foreground" />
</adaptive-icon>
'''

(RES / "drawable" / "ic_boothie_legacy.xml").write_text(legacy_icon, encoding="utf-8")
(RES / "drawable" / "ic_boothie_foreground.xml").write_text(foreground_icon, encoding="utf-8")
(RES / "values" / "boothie_icon_colors.xml").write_text(colors, encoding="utf-8")
(RES / "mipmap-anydpi-v26" / "ic_boothie.xml").write_text(adaptive_icon, encoding="utf-8")

manifest = MANIFEST.read_text(encoding="utf-8")
if "android.permission.CAMERA" not in manifest:
    manifest = re.sub(
        r"(<manifest\b[^>]*>)",
        r'\1\n    <uses-permission android:name="android.permission.CAMERA" />\n    <uses-feature android:name="android.hardware.camera.any" android:required="false" />',
        manifest,
        count=1,
    )
manifest = re.sub(
    r'android:icon="[^"]+"',
    'android:icon="@drawable/ic_boothie_legacy"',
    manifest,
    count=1,
)
if "android:roundIcon=" in manifest:
    manifest = re.sub(
        r'android:roundIcon="[^"]+"',
        'android:roundIcon="@mipmap/ic_boothie"',
        manifest,
        count=1,
    )
else:
    manifest = re.sub(
        r'(<application\b)',
        r'\1 android:roundIcon="@mipmap/ic_boothie"',
        manifest,
        count=1,
    )

MANIFEST.write_text(manifest, encoding="utf-8")
print("boothie Android camera permission and launcher icons installed.")