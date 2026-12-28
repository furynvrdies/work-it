"""Run after mobile.py and android/build.sh to stage a verified Android release."""
from pathlib import Path
from subprocess import check_output
import hashlib, json, re, shutil, zipfile
apk = Path("android/out/Work-It.apk")
sdk = Path("android/sdk/android-15")
certs = check_output([sdk/"apksigner", "verify", "--print-certs", apk], text=True)
if "certificate SHA-256 digest: f80fffe99d20eff4778e69dc7ad4ff07971a5a807349bb92f96645a967b56c97" not in certs:
    raise ValueError("The APK signer must match the original Work It release.")
permissions = check_output([sdk/"aapt", "dump", "permissions", apk], text=True)
requested = set(re.findall(r"uses-permission[^:]*: name='([^']+)'", permissions))
if requested != {"android.permission.INTERNET", "android.permission.VIBRATE"}:
    raise ValueError("Review permission changes before release.")
with zipfile.ZipFile(apk) as archive:
    if archive.read("assets/index.html") != Path("android/assets/index.html").read_bytes():
        raise ValueError("Rebuild the APK after generating the mobile files.")
info = check_output([sdk/"aapt", "dump", "badging", apk], text=True)
match = re.search(r"package: name='com\.workit\.tracker\.mobile' versionCode='(\d+)' versionName='(\d+\.\d+\.\d+)'", info)
code, version = match.groups()
out = Path("pages")
meta = dict(version=version, code=int(code), sha256=hashlib.sha256(apk.read_bytes()).hexdigest())
shutil.copyfile(apk, out/f"Work-It-{version}.apk")
(out/"version.json").write_text(json.dumps(meta,indent=2)+"\n")
print(meta)
