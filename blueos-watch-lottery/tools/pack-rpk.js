// 手工打包 BlueOS rpk：.vru 容器 + zip 外壳 + CERT 哈希
const fs = require('fs');
const path = require('path');
const crypto = require('crypto');
const { execFileSync } = require('child_process');

const ROOT = path.join(__dirname, '..');
const SRC = path.join(ROOT, 'blueos-pack-src');
const OUT = path.join(ROOT, 'dist');
const TMP = path.join(OUT, '_tmp');

const manifest = JSON.parse(fs.readFileSync(path.join(SRC, 'manifest.json'), 'utf8'));
const PKG = manifest.package;
const VRU_NAME = PKG + '.vru';

// 1. 收集 vru 内文件（顺序参考官方：页面在前，manifest 靠后）
const files = [];
function add(rel) { files.push({ name: rel, data: fs.readFileSync(path.join(SRC, rel)) }); }

files.push({ name: 'app.css.json', data: fs.readFileSync(path.join(SRC, 'app.css.json')) });
files.push({ name: 'app.js', data: fs.readFileSync(path.join(SRC, 'app.js')) });
files.push({ name: 'common/icon.vug', data: fs.readFileSync(path.join(SRC, 'common/icon.vug')) });
files.push({ name: 'common/icon.png', data: fs.readFileSync(path.join(SRC, 'common/icon.png')) });
['index.template.json', 'index.css.json', 'index.js'].forEach(function (f) {
  files.push({ name: 'index/' + f, data: fs.readFileSync(path.join(SRC, 'pages/index', f)) });
});
files.push({ name: 'icon.vug', data: fs.readFileSync(path.join(SRC, 'common/icon.vug')) });
files.push({ name: 'manifest.json', data: fs.readFileSync(path.join(SRC, 'manifest.json')) });
files.push({ name: 'packageInfo.json', data: fs.readFileSync(path.join(SRC, 'packageInfo.json')) });

// 2. 组装 TOC
let tocLen = 0;
files.forEach(function (f) { tocLen += 4 + Buffer.byteLength(f.name) + 4 + 4; });
const baseOff = 176 + tocLen;
let dataLen = 0;
files.forEach(function (f) { f.off = baseOff + dataLen; dataLen += f.data.length; });
const total = baseOff + dataLen;

const head = Buffer.alloc(176);
head.write('vivo union file', 0, 'utf8');
head.writeUInt32LE(tocLen, 64);
head.writeUInt32LE(total, 68);
head.write(PKG, 72, 'utf8');

const toc = Buffer.alloc(tocLen);
let p = 0;
files.forEach(function (f) {
  const nameBuf = Buffer.from(f.name, 'utf8');
  toc.writeUInt32LE(nameBuf.length, p); p += 4;
  nameBuf.copy(toc, p); p += nameBuf.length;
  toc.writeUInt32LE(f.off, p); p += 4;
  toc.writeUInt32LE(f.data.length, p); p += 4;
});

const vru = Buffer.concat([head, toc].concat(files.map(function (f) { return f.data; })));

// 3. 落盘
fs.rmSync(TMP, { recursive: true, force: true });
fs.mkdirSync(path.join(TMP, 'META-INF'), { recursive: true });
fs.writeFileSync(path.join(TMP, VRU_NAME), vru);
fs.writeFileSync(path.join(TMP, 'icon.vug'), fs.readFileSync(path.join(SRC, 'common/icon.vug')));
fs.copyFileSync(path.join(SRC, 'common/icon.png'), path.join(TMP, 'icon.png'));
fs.copyFileSync(path.join(SRC, 'manifest.json'), path.join(TMP, 'manifest.json'));

const buildTxt = [
  'originType=native',
  'toolkit=1.0.12-beta.13',
  'buildTime=' + new Date().toISOString().slice(0, 16).replace('T', ' '),
  'node=' + process.version,
  'platform=linux',
  'arch=x64',
  'appCommit=not a git repo.',
  'commit=manual-build'
].join('\n');
fs.writeFileSync(path.join(TMP, 'META-INF/build.txt'), buildTxt);

// 4+5. 用 python zipfile 精确打包 CERT 与 rpk
const distDir = path.join(OUT, 'packages');
fs.mkdirSync(distDir, { recursive: true });
const rpkPath = path.join(distDir, PKG + '-' + manifest.versionName + '.rpk');
execFileSync('python3', [path.join(__dirname, 'make-zip.py'), TMP, rpkPath, PKG], { stdio: 'inherit' });

// 6. 校验
const check = execFileSync('unzip', ['-l', rpkPath], { encoding: 'utf8' });
const need = ['META-INF/CERT', 'icon.vug', 'manifest.json', VRU_NAME, 'META-INF/build.txt'];
const missing = need.filter((n) => check.indexOf(n) === -1);
const size = fs.statSync(rpkPath).size;
const vruSize = vru.length;
const readTotal = vru.readUInt32LE(68);
console.log('vru 内文件:', files.length, '| TOC', tocLen, '| total', total, '| 实际', vruSize, '|', total === vruSize ? '头一致' : '头不一致');
console.log('rpk:', rpkPath, size, 'bytes');
console.log('条目缺失:', missing.length ? missing.join(',') : '无');

// 7. 反向解析自检
const b = fs.readFileSync(rpkPath);
console.log('zip magic:', b.slice(0, 2).toString() === 'PK' ? 'ok' : 'bad');



