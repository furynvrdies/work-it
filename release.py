"""Run after mobile.py and android/build.sh to stage a verified Android release."""
from pathlib import Path
from subprocess import check_output
import hashlib, json, re, shutil, zipfile
apk = Path("android/out/Work-It.apk")
sdk = Path("android/sdk/android-15")
certs = check_output([sdk/"apksigner", "verify", "--print-certs", apk], text=True)
if "certificate SHA-256 digest: 3fb1a1f0d08b007e0a5c7eadbce04f2730503868cccc77e12cf0b6b8ff7c3c8b" not in certs:
    raise ValueError("The APK signer must match the WORK IT release.")
permissions = check_output([sdk/"aapt", "dump", "permissions", apk], text=True)
requested = set(re.findall(r"uses-permission[^:]*: name='([^']+)'", permissions))
if requested != {"android.permission.INTERNET", "android.permission.VIBRATE"}:
    raise ValueError("Review permission changes before release.")
with zipfile.ZipFile(apk) as archive:
    if archive.read("assets/index.html") != Path("android/assets/index.html").read_bytes():
        raise ValueError("Rebuild the APK after generating the mobile files.")
info = check_output([sdk/"aapt", "dump", "badging", apk], text=True)
match = re.search(r"package: name='com\.furynvrdies\.workit' versionCode='(\d+)' versionName='(\d+\.\d+\.\d+)'", info)
code, version = match.groups()
out = Path("pages")
meta = dict(version=version, code=int(code), sha256=hashlib.sha256(apk.read_bytes()).hexdigest())
shutil.copyfile(apk, out/f"Work-It-{version}.apk")
(out/"work-it-version.json").write_text(json.dumps(meta,indent=2)+"\n")
# The installed 2.7 updater uses the previous filename. Keep one transition alias.
if version == "2.8.0":
    shutil.copyfile(apk, out/f"Work-It-Fury-{version}.apk")
    shutil.copyfile(out/"work-it-version.json",out/"fury-version.json")
print(meta)
