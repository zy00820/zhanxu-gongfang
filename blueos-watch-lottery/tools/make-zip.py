import hashlib, json, os, sys, zipfile

tmp = sys.argv[1]
out = sys.argv[2]
pkg = sys.argv[3]
vru = pkg + '.vru'

paths = ['icon.vug', 'icon.png', 'manifest.json', vru, 'META-INF/build.txt']

def sha(p):
    return hashlib.sha256(open(p, 'rb').read()).hexdigest()

digests = {name: sha(os.path.join(tmp, name)) for name in paths}
cert_dir = os.path.join(os.path.dirname(out), '_cert')
os.makedirs(cert_dir, exist_ok=True)
hash_json = os.path.join(cert_dir, 'hash.json')
with open(hash_json, 'w', encoding='utf-8') as f:
    f.write(json.dumps({'algorithm': 'SHA-256', 'digests': digests}, separators=(',', ':')))

cert = os.path.join(tmp, 'META-INF', 'CERT')
with zipfile.ZipFile(cert, 'w', zipfile.ZIP_DEFLATED) as z:
    z.write(hash_json, 'hash.json')

os.makedirs(os.path.dirname(out), exist_ok=True)
with zipfile.ZipFile(out, 'w', zipfile.ZIP_DEFLATED) as z:
    z.writestr('META-INF/', '')
    z.write(cert, 'META-INF/CERT')
    z.write(os.path.join(tmp, 'icon.vug'), 'icon.vug')
    z.write(os.path.join(tmp, 'icon.png'), 'icon.png')
    z.write(os.path.join(tmp, 'manifest.json'), 'manifest.json')
    z.write(os.path.join(tmp, vru), vru)
    z.write(os.path.join(tmp, 'META-INF', 'build.txt'), 'META-INF/build.txt')

print('rpk written:', out, os.path.getsize(out), 'bytes')
