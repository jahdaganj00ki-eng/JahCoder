import http from 'node:http';
import fs from 'node:fs';

const CDP = 'http://127.0.0.1:9222';
const getJSON = (p) => new Promise((res, rej) => { http.get(CDP + p, (r) => { let d = ''; r.on('data', (c) => (d += c)); r.on('end', () => { try { res(JSON.parse(d)); } catch (e) { rej(e); } }); }).on('error', rej); });
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
async function firstPage() { const ts = await getJSON('/json'); return ts.find((t) => t.type === 'page'); }
function connect(wsUrl) { return new Promise((resolve, reject) => { const ws = new WebSocket(wsUrl); let id = 0; const pending = new Map(); ws.onopen = () => resolve({ send(method, params = {}) { const mid = ++id; return new Promise((res, rej) => { pending.set(mid, { res, rej }); ws.send(JSON.stringify({ id: mid, method, params })); }); }, close() { ws.close(); } }); ws.onerror = reject; ws.onmessage = (ev) => { const m = JSON.parse(ev.data); if (m.id && pending.has(m.id)) { const { res, rej } = pending.get(m.id); pending.delete(m.id); m.error ? rej(new Error(JSON.stringify(m.error))) : res(m.result); } }; }); }

const [w, h, mob, outJson] = process.argv.slice(2);
const t = await firstPage();
const c = await connect(t.webSocketDebuggerUrl);
await c.send('Emulation.setDeviceMetricsOverride', { width: +w, height: +h, deviceScaleFactor: mob === '1' ? 2.625 : 1, mobile: mob === '1' });
await c.send('Page.enable');
await c.send('Page.navigate', { url: 'https://arena.ai/agent' });
await sleep(5000);

const expr = `(()=>{
  const txt = el => (el?.innerText||'').trim().replace(/\\s+/g,' ').slice(0,80);
  const cs = (el,props)=>{if(!el)return null;const s=getComputedStyle(el);const o={};props.forEach(p=>o[p]=s[p]);return o;};
  const btns=[...document.querySelectorAll('button')].map(b=>({t:txt(b),aria:b.getAttribute('aria-label'),testid:b.getAttribute('data-testid'),cls:b.className.slice(0,120)}));
  const inputs=[...document.querySelectorAll('input,textarea,select')].map(i=>({tag:i.tagName,type:i.type,ph:i.placeholder,aria:i.getAttribute('aria-label'),name:i.name}));
  const links=[...document.querySelectorAll('a')].map(a=>({t:txt(a),href:a.getAttribute('href')}));
  const heads=[...document.querySelectorAll('h1,h2,h3')].map(h=>({tag:h.tagName,t:txt(h)}));
  const sidebar=document.querySelector('[data-testid=app-shell-skeleton] > div, [data-testid=app-shell-skeleton] > *');
  const main=document.querySelector('main, [data-testid=app-shell-skeleton]');
  const bodyStyle=cs(document.body,['fontFamily','fontSize','lineHeight','color','backgroundColor']);
  // find visible fixed/absolute bottom bars
  const fixed=[...document.querySelectorAll('*')].filter(e=>{const s=getComputedStyle(e);return (s.position==='fixed'||s.position==='sticky')&&s.display!=='none'&&e.getBoundingClientRect().width>0;}).slice(0,10).map(e=>({tag:e.tagName,cls:e.className.slice(0,80),pos:getComputedStyle(e).position,rect:e.getBoundingClientRect()}));
  return JSON.stringify({viewport:{w:innerWidth,h:innerHeight,dpr:devicePixelRatio},bodyStyle,btns,inputs,links,heads,sidebarStyle:cs(sidebar,['display','width','backgroundColor','borderRightColor']),fixedCount:fixed.length,fixed:fixed.map(f=>({tag:f.tag,cls:f.cls,pos:f.pos,top:Math.round(f.rect.top),left:Math.round(f.rect.left),w:Math.round(f.rect.width),h:Math.round(f.rect.height)}))});
})()`;
const r = await c.send('Runtime.evaluate', { expression: expr, returnByValue: true });
c.close();
fs.writeFileSync(outJson, r.result.value);
console.log(JSON.stringify({ out: outJson, bytes: r.result.value.length }));
process.exit(0);