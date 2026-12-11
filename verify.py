import http.client, threading, json, io
from repository import *
with http.server.ThreadingHTTPServer(('127.0.0.1',0),Handler) as server:
    threading.Thread(target=server.serve_forever,daemon=True).start()
    def fetch(name,status=200):
        c=http.client.HTTPConnection(*server.server_address,timeout=5)
        c.request('GET','/fdroid/repo'+name)
        resp=c.getresponse()
        assert resp.status==status
        return resp.read()
    def checked(file):
        data=fetch(file['name'])
        assert len(data)==file['size'] and hashlib.sha256(data).hexdigest()==file['sha256']
        return data
    jar=fetch('/entry.jar')
    assert jar==(root/'entry.jar').read_bytes()
    with zipfile.ZipFile(io.BytesIO(jar)) as z:entry=json.loads(z.read('entry.json'))
    index=json.loads(checked(entry['index']))
    package=index['packages']['app.pulseclock.android']
    checked(package['metadata']['icon']['en-US'])
    version=next(iter(package['versions'].values()))
    assert checked(version['file'])==P('ZeroHour.apk').read_bytes()
    assert version['manifest']['signer']['sha256']==[fingerprint('release')]
    fetch('/../.work/release.pass',404)
    fetch('/repository.p12',404)
    server.shutdown()
print('Repository download, hashes, certificate and file restrictions passed.')
