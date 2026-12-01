import http from 'node:http';
import fs from 'node:fs';

const CDP = 'http://127.0.0.1:9222';

function getJSON(path) {
  return new Promise((resolve, reject) => {
    http.get(CDP + path, (res) => {
      let d = '';
      res.on('data', (c) => (d += c));
      res.on('end', () => {
        try { resolve(JSON.parse(d)); } catch (e) { reject(e); }
      });
    }).on('error', reject);
  });
}

export async function listTargets() {
  return getJSON('/json');
}

export async function firstPageTarget() {
  const ts = await listTargets();
  return ts.find((t) => t.type === 'page');
}

function connect(wsUrl) {
  return new Promise((resolve, reject) => {
    const ws = new WebSocket(wsUrl);
    let id = 0;
    const pending = new Map();
    const events = [];
    const listeners = [];
    ws.onopen = () => resolve({
      send(method, params = {}) {
        const mid = ++id;
        return new Promise((res, rej) => {
          pending.set(mid, { res, rej });
          ws.send(JSON.stringify({ id: mid, method, params }));
        });
      },
      on(fn) { listeners.push(fn); },
      close() { ws.close(); },
    });
    ws.onerror = (e) => reject(e);
    ws.onmessage = (ev) => {
      const msg = JSON.parse(ev.data);
      if (msg.id && pending.has(msg.id)) {
        const { res, rej } = pending.get(msg.id);
        pending.delete(msg.id);
        if (msg.error) rej(new Error(JSON.stringify(msg.error)));
        else res(msg.result);
      } else if (msg.method) {
        for (const fn of listeners) fn(msg);
      }
    };
  });
}

export async function navigate(url, { waitMs = 1500 } = {}) {
  const t = await firstPageTarget();
  if (!t) throw new Error('no page target');
  const c = await connect(t.webSocketDebuggerUrl);
  await c.send('Page.enable');
  await c.send('Page.navigate', { url });
  await new Promise((r) => setTimeout(r, waitMs));
  c.close();
  return t.id;
}

export async function screenshot(outPath, { full = false } = {}) {
  const t = await firstPageTarget();
  const c = await connect(t.webSocketDebuggerUrl);
  const params = { format: 'png' };
  if (full) params.captureBeyondViewport = true;
  const { data } = await c.send('Page.captureScreenshot', params);
  c.close();
  fs.writeFileSync(outPath, Buffer.from(data, 'base64'));
  return outPath;
}

export async function evalJS(expr) {
  const t = await firstPageTarget();
  const c = await connect(t.webSocketDebuggerUrl);
  const r = await c.send('Runtime.evaluate', { expression: expr, returnByValue: true, awaitPromise: true });
  c.close();
  return r.result?.value;
}

export async function setDeviceMetrics({ width, height, deviceScaleFactor = 1, mobile = false }) {
  const t = await firstPageTarget();
  const c = await connect(t.webSocketDebuggerUrl);
  await c.send('Emulation.setDeviceMetricsOverride', { width, height, deviceScaleFactor, mobile });
  c.close();
}

export async function click(x, y) {
  const t = await firstPageTarget();
  const c = await connect(t.webSocketDebuggerUrl);
  await c.send('Input.dispatchMouseEvent', { type: 'mousePressed', x, y, button: 'left', clickCount: 1 });
  await c.send('Input.dispatchMouseEvent', { type: 'mouseReleased', x, y, button: 'left', clickCount: 1 });
  c.close();
}

export async function setExtraHeaders(headers) {
  const t = await firstPageTarget();
  const c = await connect(t.webSocketDebuggerUrl);
  await c.send('Network.setExtraHTTPHeaders', { headers });
  c.close();
}

export async function clearDeviceMetrics() {
  const t = await firstPageTarget();
  const c = await connect(t.webSocketDebuggerUrl);
  await c.send('Emulation.clearDeviceMetricsOverride');
  c.close();
}

// CLI dispatch
const [cmd, ...args] = process.argv.slice(2);
const fns = { navigate, screenshot, evalJS, setDeviceMetrics, click, listTargets, clearDeviceMetrics, setExtraHeaders };
if (cmd && fns[cmd]) {
  const arg = args[0] ? JSON.parse(args[0]) : undefined;
  const out = await fns[cmd](arg, args[1] ? JSON.parse(args[1]) : undefined);
  console.log(JSON.stringify(out));
} else if (cmd === 'eval') {
  console.log(JSON.stringify(await evalJS(args[0])));
} else if (cmd === 'shot') {
  console.log(JSON.stringify(await screenshot(args[0], args[1] ? JSON.parse(args[1]) : undefined)));
} else {
  console.log(JSON.stringify(await listTargets(), null, 2));
}