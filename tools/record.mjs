import http from 'node:http';
import fs from 'node:fs';

const CDP = 'http://127.0.0.1:9222';
const getJSON = (p) => new Promise((res, rej) => {
  http.get(CDP + p, (r) => { let d = ''; r.on('data', (c) => (d += c)); r.on('end', () => { try { res(JSON.parse(d)); } catch (e) { rej(e); } }); }).on('error', rej);
});

async function firstPage() {
  const ts = await getJSON('/json');
  return ts.find((t) => t.type === 'page');
}

function connect(wsUrl) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(wsUrl);
    let id = 0; const pending = new Map(); const listeners = [];
    ws.onopen = () => resolve({
      send(method, params = {}) { const mid = ++id; return new Promise((res, rej) => { pending.set(mid, { res, rej }); ws.send(JSON.stringify({ id: mid, method, params })); }); },
      on(fn) { listeners.push(fn); }, close() { ws.close(); },
    });
    ws.onerror = reject;
    ws.onmessage = (ev) => { const m = JSON.parse(ev.data); if (m.id && pending.has(m.id)) { const { res, rej } = pending.get(m.id); pending.delete(m.id); m.error ? rej(new Error(JSON.stringify(m.error))) : res(m.result); } else if (m.method) { for (const fn of listeners) fn(m); } };
  });
}

const durationMs = parseInt(process.argv[2] || '8000', 10);
const outPath = process.argv[3] || 'evidence/network.json';
const doReload = process.argv[4] !== 'noreload';

const t = await firstPage();
const c = await connect(t.webSocketDebuggerUrl);
await c.send('Network.enable');
await c.send('Page.enable');

const reqs = new Map(); // requestId -> record
const records = [];
const wsFrames = [];

c.on((m) => {
  if (m.method === 'Network.requestWillBeSent') {
    const r = m.params.request;
    const rec = { requestId: m.params.requestId, url: r.url, method: r.method, resourceType: m.params.type, requestHeaders: r.headers, postData: r.postData || null, timestamp: m.params.timestamp, initiator: m.params.initiator?.type || null };
    reqs.set(m.params.requestId, rec); records.push(rec);
  } else if (m.method === 'Network.responseReceived') {
    const rec = reqs.get(m.params.requestId);
    if (rec) { rec.status = m.params.response.status; rec.statusText = m.params.response.statusText; rec.mimeType = m.params.response.mimeType; rec.responseHeaders = m.params.response.headers; rec.fromDiskCache = m.params.response.fromDiskCache; rec.remoteIP = m.params.response.remoteIPAddress; }
  } else if (m.method === 'Network.loadingFinished') {
    const rec = reqs.get(m.params.requestId);
    if (rec) { rec.encodedDataLength = m.params.encodedDataLength; rec.finished = true; }
  } else if (m.method === 'Network.webSocketCreated') {
    wsFrames.push({ kind: 'created', url: m.params.url });
  } else if (m.method === 'Network.webSocketFrameSent' || m.method === 'Network.webSocketFrameReceived') {
    wsFrames.push({ kind: m.method, opcode: m.params.response?.opcode, payloadData: m.params.response?.payloadData });
  }
});

if (doReload) {
  await c.send('Page.reload', { ignoreCache: true });
}

await new Promise((r) => setTimeout(r, durationMs));

// fetch response bodies for XHR/Fetch JSON/text (best-effort)
for (const rec of records) {
  if (rec.finished && rec.mimeType && (rec.mimeType.includes('json') || rec.mimeType.includes('text') || rec.mimeType.includes('javascript'))) {
    try {
      const { body, base64Encoded } = await c.send('Network.getResponseBody', { requestId: rec.requestId });
      rec.responseBody = base64Encoded ? '<base64>' : (body || '').slice(0, 20000);
    } catch (e) { rec.responseBodyError = String(e.message || e); }
  }
}

c.close();
fs.writeFileSync(outPath, JSON.stringify({ capturedAt: new Date().toISOString(), targetUrl: t.url, count: records.length, records, wsFrames }, null, 2));
console.log(JSON.stringify({ out: outPath, count: records.length, ws: wsFrames.length }));
process.exit(0);