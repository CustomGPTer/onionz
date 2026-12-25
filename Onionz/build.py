#!/usr/bin/env python3
# SPDX-License-Identifier: GPL-3.0-only
# Onionz – Copyright (C) 2026 Jonathan Jackson – torusapps.com
# Forks must keep the torusapps.com credit. See NOTICE.
"""Offline Linux x86_64 build. Pinned tools and dependencies are bundled."""
from pathlib import Path
import os,subprocess,zipfile,shutil,hashlib,json
ROOT=Path(__file__).resolve().parent
TC=ROOT/'toolchain'; BT=TC/'sdk/build-tools/37.0.0'; JAVA=TC/'jdk/bin/java'; JAVAC=TC/'jdk/bin/javac'; PLATFORM=TC/'sdk/platforms/android-37.2/android.jar'; OUT=ROOT/'build'
OUT.mkdir(exist_ok=True)
for directory in [TC/'jdk/bin',BT]:
 for p in directory.iterdir():
  if p.is_file() and not p.suffix:p.chmod(p.stat().st_mode|0o111)
def run(*args):subprocess.run([str(x) for x in args],check=True,cwd=ROOT)
# Tor's upstream Java 24 bytecode is rebuilt from its exact release sources for Java 11.
vendor=OUT/'vendor';vendor.mkdir(exist_ok=True)
with zipfile.ZipFile(ROOT/'deps/tor-sources.jar') as z:
 for n in z.namelist():
  if n.endswith('.java'):z.extract(n,vendor)
for n in ['tor','sqlcipher','localbroadcast','sqlite']:
 with zipfile.ZipFile(ROOT/f'deps/{n}.aar') as z:z.extractall(ROOT/f'deps/{n}')
libs=[ROOT/'deps'/n for n in ['jsoup.jar','okhttp.jar','okio.jar','jtorctl.jar','annotation.jar','sqlcipher/classes.jar','localbroadcast/classes.jar','sqlite/classes.jar']]
run(BT/'aapt2','compile','--dir',ROOT/'res','-o',OUT/'resources.zip')
run(BT/'aapt2','link','-o',OUT/'resources.apk','--manifest',ROOT/'AndroidManifest.xml','-I',PLATFORM,'--java',OUT/'generated','--min-sdk-version','29','--target-sdk-version','35','--version-code','6','--version-name','0.2.3-beta1',OUT/'resources.zip')
classes=OUT/'classes';shutil.rmtree(classes,ignore_errors=True);classes.mkdir()
sources=list((ROOT/'src').rglob('*.java'))+list((OUT/'generated').rglob('*.java'))+list(vendor.rglob('*.java'))
run(JAVAC,'-source','11','-target','11','-encoding','UTF-8','-Xlint:-options','-classpath',os.pathsep.join(map(str,[PLATFORM]+libs)),'-d',classes,*sources)
with zipfile.ZipFile(OUT/'app.jar','w') as z:
 for p in sorted(classes.rglob('*.class')):z.write(p,p.relative_to(classes))
# Annotation declarations are compile-time metadata, not runtime dependencies.
dexlibs=[p for p in libs if p.name!='annotation.jar']
run(JAVA,'-cp',BT/'lib/d8.jar','com.android.tools.r8.D8','--release','--min-api','29','--lib',PLATFORM,'--output',OUT,OUT/'app.jar',*dexlibs)
shutil.copyfile(OUT/'resources.apk',OUT/'unsigned.apk')
with zipfile.ZipFile(OUT/'unsigned.apk','a',compression=zipfile.ZIP_DEFLATED) as z:
 for p in OUT.glob('classes*.dex'):z.write(p,p.name)
 for p in (ROOT/'assets').rglob('*'):
  if p.is_file():z.write(p,'assets/'+str(p.relative_to(ROOT/'assets')))
 for abi in ['arm64-v8a','armeabi-v7a','x86_64']:
  for n in ['tor','sqlcipher']:
   p=ROOT/f'deps/{n}/jni/{abi}/lib{n}.so';z.write(p,f'lib/{abi}/{p.name}')
run(BT/'zipalign','-f','-P','16','4',OUT/'unsigned.apk',OUT/'aligned.apk')
apk=ROOT/'Onionz_0_2_3_beta1.apk'
# The release key is kept privately and is never published. Without it the
# build stops here with an unsigned APK, which is enough to check that a
# published release was built from this source (see .github/verify_apk.py).
if not (ROOT/'signing/Onionz_Release.p12').exists():
 shutil.copyfile(OUT/'aligned.apk',ROOT/'Onionz_0_2_3_beta1-unsigned.apk')
 print('Unsigned APK:',ROOT/'Onionz_0_2_3_beta1-unsigned.apk');raise SystemExit(0)
run(JAVA,'-jar',BT/'lib/apksigner.jar','sign','--ks',ROOT/'signing/Onionz_Release.p12','--ks-key-alias','onionz-release','--ks-pass','file:'+str(ROOT/'signing/password.txt'),'--v1-signing-enabled','true','--v2-signing-enabled','true','--v3-signing-enabled','true','--out',apk,OUT/'aligned.apk')
with open(ROOT/'docs/apk-verification.txt','w') as f:subprocess.run([str(JAVA),'-jar',str(BT/'lib/apksigner.jar'),'verify','--verbose','--print-certs',str(apk)],check=True,stdout=f)
with open(ROOT/'docs/alignment.txt','w') as f:subprocess.run([str(BT/'zipalign'),'-c','-P','16','-v','4',str(apk)],check=True,stdout=f)
(ROOT/'docs/SHA256.txt').write_text(hashlib.sha256(apk.read_bytes()).hexdigest()+'  '+apk.name+'\n')
print('Signed APK:',apk)
