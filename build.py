import os, subprocess, zipfile, secrets, shutil, pathlib, tempfile
P=pathlib.Path
os.chdir(P(__file__).parent)
work=P('.work')
jdk=next(work.glob('jdk-17*/bin'))
bt=work/'android-15'
sdk=work/'android-35/android.jar'
def run(*args):
    subprocess.run(list(map(str,args)),check=True)
def java(*args):
    run(jdk/'java.exe','-Xmx512m','-jar',*args)
def key(name):
    file=work/(name+'.p12')
    password=work/(name+'.pass')
    if not file.exists():
        password.write_text(secrets.token_hex(32))
        run(jdk/'keytool.exe','-genkeypair','-keystore',file,'-storepass:file',password,'-alias',name,'-keyalg','RSA','-keysize',3072,'-validity',10000,'-dname','CN=Zero Hour '+name)
    return file,password
if __name__=='__main__':
    run(bt/'aapt2.exe','compile','--dir','res','-o',work/'resources.zip')
    run(bt/'aapt2.exe','link','-I',sdk,'--manifest','AndroidManifest.xml','-o',work/'base.apk',work/'resources.zip','--java',work)
    # Compile each release from scratch so removed views never enter the DEX.
    with tempfile.TemporaryDirectory() as folder:
        classes=P(folder)
        run(jdk/'javac.exe','-encoding','UTF-8','-source','8','-target','8','-bootclasspath',str(sdk)+';'+str(bt/'core-lambda-stubs.jar'),'-d',classes,*P('src').glob('*.java'),work/'app/pulseclock/android/R.java')
        run(jdk/'java.exe','-Xmx512m','-cp',bt/'lib/d8.jar','com.android.tools.r8.D8','--min-api','26','--lib',sdk,'--output',work,*list((classes).rglob('*.class')))
    with zipfile.ZipFile(work/'base.apk','a') as z:z.write(work/'classes.dex','classes.dex')
    run(bt/'zipalign.exe','-f','4',work/'base.apk',work/'aligned.apk')
    file,password=key('release')
    java(bt/'lib/apksigner.jar','sign','--ks',file,'--ks-pass','file:'+str(password),'--out','ZeroHour.apk',work/'aligned.apk')
    java(bt/'lib/apksigner.jar','verify','--verbose','--print-certs','ZeroHour.apk')
