import http from 'node:http';
import fs from 'node:fs';

const CDP = 'http://127.0.0.1:9222';
const getJSON = (p) => new Promise((res, rej) => { http.get(CDP + p, (r) => { let d = ''; r.on('data', (c) => (d += c)); r.on('end', () => { try { res(JSON.parse(d)); } catch (e) { rej(e); } }); }).on('error', rej); });
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));

async function firstPage() { const ts = await getJSON('/json'); return ts.find((t) => t.type === 'page'); }
function connect(wsUrl) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(wsUrl); let id = 0; const pending = new Map();
    ws.onopen = () => resolve({ send(method, params = {}) { const mid = ++id; return new Promise((res, rej) => { pending.set(mid, { res, rej }); ws.send(JSON.stringify({ id: mid, method, params })); }); }, close() { ws.close(); } });
    ws.onerror = reject;
    ws.onmessage = (ev) => { const m = JSON.parse(ev.data); if (m.id && pending.has(m.id)) { const { res, rej } = pending.get(m.id); pending.delete(m.id); m.error ? rej(new Error(JSON.stringify(m.error))) : res(m.result); } };
  });
}

// args: name width height dpr mobile(0/1) url outPng [full]
const [name, w, h, dpr, mob, url, outPng, full] = process.argv.slice(2);
const t = await firstPage();
const c = await connect(t.webSocketDebuggerUrl);
await c.send('Emulation.setDeviceMetricsOverride', { width: +w, height: +h, deviceScaleFactor: +dpr, mobile: mob === '1' });
await c.send('Page.enable');
await c.send('Page.navigate', { url });
await sleep(5000);
const metrics = await c.send('Runtime.evaluate', { expression: 'JSON.stringify({iw:innerWidth,ih:innerHeight,dpr:devicePixelRatio})', returnByValue: true });
const shot = await c.send('Page.captureScreenshot', { format: 'png', captureBeyondViewport: !!full });
fs.writeFileSync(outPng, Buffer.from(shot.data, 'base64'));
const dom = await c.send('Runtime.evaluate', { expression: 'JSON.stringify({text:document.body.innerText.slice(0,1200),w:innerWidth,h:innerHeight})', returnByValue: true });
c.close();
console.log(JSON.stringify({ name, metrics: JSON.parse(metrics.result.value), out: outPng }));
process.exit(0);