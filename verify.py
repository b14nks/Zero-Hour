import http.client, threading, json, io
import hashlib, zipfile, http.server
from repository import Handler, P, root, package_id, apk, signed_manifest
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
    package=index['packages'][package_id]
    checked(package['metadata']['icon']['en-US'])
    version=next(iter(package['versions'].values()))
    assert checked(version['file'])==P('ZeroHour.apk').read_bytes()
    assert version['file']['name']=='/'+apk
    assert version['manifest']==signed_manifest(root/apk)
    fetch('/'+package_id+'_0.apk',404)
    fetch('/../.work/release.pass',404)
    fetch('/repository.p12',404)
    server.shutdown()
print('Repository download, hashes, certificate and file restrictions passed.')
