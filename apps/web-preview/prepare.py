#!/usr/bin/env python3
"""Copies the Android app's real interface code into generated/ so it can be compiled for the browser.

Nothing here is a redesign: the screens, theme, engine and state are the app's own files. Android-only
parts are replaced by the stand-ins in src/wasmJsMain (permissions, installed apps, network, audio).
A few imports are redirected with the patches below; a patch that no longer matches stops the build.
"""
import base64, json, os, re, shutil
H = os.path.dirname(os.path.abspath(__file__)); APP = f"{H}/../android/app/src/main"; S = f"{APP}/java/app/lockdin"; G = f"{H}/generated"
shutil.rmtree(G, ignore_errors=True)
files = [f"{d}/{f}" for d in ("ui", "engine", "state") for f in sorted(os.listdir(f"{S}/{d}"))]
files += ["enforce/BlockPolicy.kt", "enforce/EnforcerStatus.kt", "audio/AudioModel.kt"]
PATCH = {
    "state/Store.kt": [(r"@Volatile private var shared: Store", "var shared: Store")],  # the block screen reads the shared store
    "ui/PartnerUi.kt": [(r"(?<![A-Za-z])Dialog\(onDismissRequest", "preview.TrackedDialog(onDismissRequest")],
}
for f in files:
    t = open(f"{S}/{f}").read()
    t = t.replace("import androidx.compose.foundation.layout.safeDrawing", "import preview.safeDrawing")
    t = t.replace("Dispatchers.IO", "Dispatchers.Default")  # one thread in a browser
    for a, b in PATCH.get(f, []):
        t, n = re.subn(a, b, t); assert n, (f, a)
    p = f"{G}/{f}"; os.makedirs(os.path.dirname(p), exist_ok=True); open(p, "w").write(t)
# The block screen lives in an Android activity; take its composable only.
b = open(f"{S}/enforce/BlockActivity.kt").read()
imports = "\n".join(l for l in b.splitlines() if l.startswith("import androidx.compose") or l.startswith("import app.lockdin.ui") or l.startswith("import app.lockdin.engine") or l.startswith("import app.lockdin.state") or l.startswith("import java") or "coroutines" in l).replace("import androidx.compose.foundation.layout.safeDrawing", "import preview.safeDrawing")
i = b.index("@Composable\nprivate fun BlockScreen("); open(f"{G}/enforce/BlockScreen.kt", "w").write("package app.lockdin.enforce\n" + imports + "\n" + b[i:].replace("private fun BlockScreen", "fun BlockScreen", 1))
x = open(f"{APP}/res/drawable/wordmark.xml").read()
paths = re.findall(r'android:pathData="([^"]+)"', x); vw, vh = [float(re.search(rf'viewport{k}="([\d.]+)"', x)[1]) for k in ("Width", "Height")]
imgs = sorted(f[:-5] for f in os.listdir(f"{APP}/res/drawable-nodpi") if f.endswith(".webp")); fonts = sorted(f[:-4] for f in os.listdir(f"{APP}/res/font"))
o = ["package app.lockdin", "object R {", "  object drawable { const val wordmark = 1"]
o += [f"    const val {n} = {10+k}" for k, n in enumerate(imgs)] + ["  }", "  object font {"] + [f"    const val {n} = {100+k}" for k, n in enumerate(fonts)] + ["  }", "}", "object ResNames { val names = mapOf("]
o += [f'  {10+k} to "{n}",' for k, n in enumerate(imgs)] + [f'  {100+k} to "{n}",' for k, n in enumerate(fonts)] + [")", f"  const val wmW = {vw}f; const val wmH = {vh}f", "  val wordmark = listOf(" + ",".join(json.dumps(p) for p in paths) + ")", "}"]
open(f"{G}/R.kt", "w").write("\n".join(o))
A = {n: f"{APP}/res/drawable-nodpi/{n}.webp" for n in imgs} | {n: f"{APP}/res/font/{n}.ttf" for n in fonts} | {"symbols": f"{H}/symbols.ttf"}  # ✓ and arrows, which Android takes from its own fonts
json.dump({k: base64.b64encode(open(v, "rb").read()).decode() for k, v in A.items()}, open(f"{H}/src/wasmJsMain/resources/assets.json", "w"))
print(len(files), "files")
