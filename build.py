from pathlib import Path
import hashlib,os,subprocess,zipfile
os.chdir(Path(__file__).resolve().parent)
sdk=Path(os.environ['ANDROID_HOME'])
bt=sdk/'build-tools/35.0.0'
def run(*a):subprocess.run([str(s) for s in a],check=True)
apk=Path('build/expressive.apk')
if not apk.exists():
 apk.parent.mkdir(exist_ok=True)
 run('curl.exe','-fLsS','https://github.com/denson9874/ExpressiveLauncher/releases/download/qa-v5.3.2-95/ExpressiveLauncherL3.5.3.2.expressive.release.apk','-o',apk)
if hashlib.sha256(apk.read_bytes()).hexdigest()!='0c431d9c8a34a892716a3a7f608e2510a6caadf2e9ae3f7977fa42cf9d92ff44':
 raise ValueError('Unexpected Expressive APK SHA-256')
run(bt/'apksigner.bat','verify',apk)
aapt=bt/'aapt2.exe'
run(aapt,'compile','--dir','rro/res','-o','build/res.zip')
run(aapt,'link','-I',sdk/'platforms/android-37.0/android.jar','--manifest','rro/AndroidManifest.xml','-o','build/raw.apk','build/res.zip')
run(bt/'zipalign.exe','-f','4','build/raw.apk','build/aligned.apk')
run(bt/'apksigner.bat','sign','--ks',Path.home()/'.android/debug.keystore','--ks-pass','pass:android','--v4-signing-enabled','false','--out','build/Recents.apk','build/aligned.apk')
run(bt/'apksigner.bat','verify','build/Recents.apk')
with zipfile.ZipFile('X7U-Recents-1.0.0.zip','w',zipfile.ZIP_DEFLATED) as z:
 z.write('LICENSE','notices/GPL-3.0.txt')
 for notice in Path('notices').glob('*'):
  if notice.is_file():z.write(notice,notice.as_posix())
 for p in Path('mod').rglob('*'):
  if p.is_file():z.writestr(p.relative_to('mod').as_posix(),p.read_bytes().replace(b'\r\n',b'\n'))
 z.write(apk,'layer/apps/X7UExpressive/Expressive.apk')
 z.write('build/Recents.apk','layer/overlay/X7URecents.apk')
