from pathlib import Path
import os, subprocess, zipfile, hashlib, shutil, tempfile

os.chdir(Path(__file__).resolve().parent)
sdk = Path(os.environ["ANDROID_HOME"])
tools = sdk / "build-tools/35.0.0"
android = sdk / "platforms/android-35/android.jar"
def run(*args):
    subprocess.run(list(map(str,args)),check=True)

build = Path("build")
build.mkdir(exist_ok=True)
api = build / "api.jar"
if not api.exists():
    run("curl.exe","-fsSL","https://api.xposed.info/de/robv/android/xposed/api/82/api-82.jar","-o",api)
if hashlib.sha256(api.read_bytes()).hexdigest() != "f48c635f1c7469fdec0e00ad2ea0b7a6b2f5b55065784a35b7ca3a84615e8e25":
    raise ValueError("Xposed API hash mismatch")
key = Path.home()/".android/debug.keystore"
if not key.exists():
    key.parent.mkdir(exist_ok=True)
    run("keytool","-genkeypair","-keystore",key,"-alias","androiddebugkey","-storepass","android","-keypass","android","-keyalg","RSA","-validity","10000","-dname","CN=Android Debug")
apk = Path("Expressive-ColorOS-1.4.0.apk")
with tempfile.TemporaryDirectory(dir=build) as tmp:
    w = Path(tmp)
    classes = w/"classes"
    run("javac","--release","8","-encoding","UTF-8","-cp",str(android)+os.pathsep+str(api),"-d",classes,*Path("src").glob("*.java"))
    run(tools/"d8.bat","--min-api","28","--lib",android,"--classpath",api,"--output",w,*classes.rglob("*.class"))
    run(tools/"aapt2.exe","compile","--dir","res","-o",w/"res.zip")
    raw = w/"raw.apk"
    run(tools/"aapt2.exe","link","-I",android,"--manifest","AndroidManifest.xml","-A","assets","-o",raw,w/"res.zip")
    with zipfile.ZipFile(raw,"a") as z:
        z.write(w/"classes.dex","classes.dex")
    run(tools/"zipalign.exe","4",raw,w/"aligned.apk")
    sign = tools/"apksigner.bat"
    run(sign,"sign","--ks",key,"--ks-pass","pass:android","--ks-key-alias","androiddebugkey","--v4-signing-enabled","false","--out",apk,w/"aligned.apk")
    run(sign,"verify","--verbose",apk)
    with zipfile.ZipFile(apk) as z:
        assert z.read("assets/xposed_init").strip() == b"local.x7u.recentscompat.Entry"
        assert b"Llocal/x7u/recentscompat/Entry;" in z.read("classes.dex")
print(apk, hashlib.sha256(apk.read_bytes()).hexdigest())
