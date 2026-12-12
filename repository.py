from build import P, work, jdk, key, run, zipfile, subprocess, shutil
import hashlib, json, time, socket, sys, webbrowser, http.server, struct, zlib, ipaddress
sys.path.insert(0,str(work/'packages'))
import qrcode
from qrcode.image.svg import SvgPathImage

def fingerprint(alias):
    store,password=key(alias)
    cert=subprocess.check_output([jdk/'keytool.exe','-exportcert','-alias',alias,'-keystore',store,'-storepass:file',password])
    return hashlib.sha256(cert).hexdigest()

def icon():
    def block(tag,data):
        return struct.pack('>I',len(data))+tag+data+struct.pack('>I',zlib.crc32(tag+data))
    def pixel(x,y):
        if 38**2<(x*x+y*y)<44**2 or abs(x)<3 and -27<y<2 or 0<=x<21 and abs(y-.7*x)<4:
            return bytes.fromhex('ff702e')
        return bytes.fromhex('090c0d')
    pixels=b''.join(b'\0'+b''.join(pixel(x,y) for x in range(-48,48)) for y in range(-48,48))
    return b'\x89PNG\r\n\x1a\n'+block(b'IHDR',struct.pack('>IIBBBBB',96,96,8,2,0,0,0))+block(b'IDAT',zlib.compress(pixels))+block(b'IEND',b'')

root=P('repo')
def info(name):
    data=(root/name).read_bytes()
    return dict(name='/'+name,size=len(data),sha256=hashlib.sha256(data).hexdigest())
def save(name,data):
    (root/name).write_text(json.dumps(data),encoding='utf8')
def prepare(url):
    (root/'icons').mkdir(parents=True,exist_ok=True)
    (root/'icons/zerohour.png').write_bytes(icon())
    apk='app.zerohour.android_12.apk'
    shutil.copyfile('ZeroHour.apk',root/apk)
    stamp=int(time.time()*1000)
    details=dict(name={'en-US':'ZeroHour'},description={'en-US':'Local clock, one-time and recurring alarms, stopwatch with laps and countdown timer.'},icon={'en-US':info('icons/zerohour.png')})
    repo=dict(**details,address=url,timestamp=stamp)
    signer=fingerprint('release')
    meta=dict(**details,summary={'en-US':'Offline clock with four modes'},added=stamp,lastUpdated=stamp,preferredSigner=signer)
    perms=[dict(name='android.permission.'+s) for s in ['POST_NOTIFICATIONS','SCHEDULE_EXACT_ALARM','USE_EXACT_ALARM','RECEIVE_BOOT_COMPLETED','VIBRATE','USE_FULL_SCREEN_INTENT','ACCESS_COARSE_LOCATION']]
    perms[1]['maxSdkVersion']=32
    manifest=dict(versionName='2.5',versionCode=12,usesSdk=dict(minSdkVersion=26,targetSdkVersion=35),signer=dict(sha256=[signer]),usesPermission=perms)
    version=dict(added=stamp,file=info(apk),manifest=manifest)
    package=dict(metadata=meta,versions={info(apk)['sha256']:version})
    save('index-v2.json',dict(repo=repo,packages={'app.zerohour.android':package}))
    save('entry.json',dict(timestamp=stamp,version=30000,index=dict(**info('index-v2.json'),numPackages=1),diffs={}))
    jar=root/'entry.jar'
    with zipfile.ZipFile(jar,'w') as z:z.write(root/'entry.json','entry.json')
    store,password=key('repository')
    run(jdk/'jarsigner.exe','-keystore',store,'-storepass:file',password,'-sigalg','SHA256withRSA','-digestalg','SHA-256',jar,'repository')
    run(jdk/'jarsigner.exe','-verify',jar)
    link=url+'?fingerprint='+fingerprint('repository').upper()
    qrcode.make(link,image_factory=SvgPathImage).save('ZeroHour-QR.svg')
    P('Install.html').write_text(f"""<!doctype html><meta charset=utf-8><title>Install ZeroHour</title>
    <body style="background:#090c0d;color:#ffefcf;text-align:center;font:16px monospace;padding:5vh">
    <h1 style="color:#ff702e">ZEROHOUR</h1>
    <p>In F-Droid, open Repositories and scan this code to add ZeroHour.</p>
    <img src="ZeroHour-QR.svg" width="330" style="background:white">
    <p>Keep the server window open until installation finishes.</p>
    <p style="color:#78ffce;overflow-wrap:anywhere">{link}</p>""",encoding='utf8')
    print(link,flush=True)

class Handler(http.server.BaseHTTPRequestHandler):
    def do_HEAD(self):self.serve(False)
    def do_GET(self):self.serve(True)
    def serve(self,body):
        path=self.path.split('?')[0]
        files=['entry.jar','entry.json','index-v2.json','icons/zerohour.png','app.zerohour.android_12.apk']
        if path not in ['/fdroid/repo/'+f for f in files]:
            self.send_error(404)
            return
        data=(root/path[len('/fdroid/repo/'):]).read_bytes()
        self.send_response(200)
        self.send_header('Content-Length',str(len(data)))
        self.send_header('Content-Type','application/octet-stream')
        self.end_headers()
        if body:self.wfile.write(data)

if __name__=='__main__':
    with socket.socket(socket.AF_INET,socket.SOCK_DGRAM) as sock:
        sock.connect(('192.0.2.1',80))
        host=sock.getsockname()[0]
    if not ipaddress.ip_address(host).is_private:raise SystemExit('Connect to a private Wi-Fi network first.')
    base='http://'+host+':8765/fdroid/repo'
    prepare(base)
    if '--prepare' not in sys.argv:
        with http.server.ThreadingHTTPServer((host,8765),Handler) as server:
            webbrowser.open(P('Install.html').resolve().as_uri())
            print('Press Ctrl+C to stop the F-Droid server.')
            server.serve_forever()
