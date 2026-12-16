// Local helper for Cloudflare Quick Tunnel.
// Cloudflare may rate-limit the direct provisioning request on some networks.
// This tiny local service forwards only POST /tunnel through the system HTTP proxy
// (if one is configured), so cloudflared can still create a normal Quick Tunnel.
const http = require('http');
const { execFileSync, execFile } = require('child_process');

const PORT = Number(process.env.QUICK_PROXY_PORT || 18080);
const API = 'https://api.trycloudflare.com/tunnel';

function readRegValue(name) {
  try {
    const out = execFileSync('reg.exe', ['query', 'HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Internet Settings', '/v', name], { encoding: 'utf8', windowsHide: true });
    const m = out.match(new RegExp(name + '\\s+REG_\\w+\\s+(.+)'));
    return m ? m[1].trim() : '';
  } catch { return ''; }
}

function getUpstreamProxy() {
  if (process.env.QUICK_UPSTREAM_PROXY) return process.env.QUICK_UPSTREAM_PROXY;
  const enabled = readRegValue('ProxyEnable').toLowerCase();
  if (enabled !== '1' && enabled !== '0x1') return '';
  const server = readRegValue('ProxyServer');
  if (!server) return '';
  const first = server.split(';')[0].trim();
  if (!first) return '';
  return /^https?:\/\//i.test(first) ? first : 'http://' + first;
}

const upstreamProxy = getUpstreamProxy();

const server = http.createServer((req, res) => {
  if (req.method !== 'POST' || req.url.split('?')[0] !== '/tunnel') {
    res.writeHead(404, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify({ success: false, errors: [{ code: 404, message: 'Not Found' }] }));
    return;
  }
  const chunks = [];
  req.on('data', c => chunks.push(c));
  req.on('end', () => {
    const body = Buffer.concat(chunks).toString('utf8');
    const args = ['-s', '--max-time', '25'];
    if (upstreamProxy) args.push('-x', upstreamProxy);
    args.push('-X', 'POST', '-H', 'Content-Type: application/json', '--data-binary', body, '-w', '\n__STATUS__%{http_code}', API);
    execFile('curl.exe', args, { encoding: 'utf8', maxBuffer: 2 * 1024 * 1024, windowsHide: true }, (err, stdout) => {
      if (err) {
        console.error('provision request failed:', err.message);
        res.writeHead(502, { 'Content-Type': 'application/json' });
        res.end(JSON.stringify({ success: false, errors: [{ code: 502, message: 'Upstream provisioning request failed' }] }));
        return;
      }
      const marker = stdout.lastIndexOf('\n__STATUS__');
      const status = marker >= 0 ? Number(stdout.slice(marker + 11).trim()) : 502;
      const payload = marker >= 0 ? stdout.slice(0, marker) : stdout;
      console.log('provision status', status, 'via', upstreamProxy || 'direct');
      res.writeHead(Number.isFinite(status) && status >= 200 && status < 600 ? status : 502, { 'Content-Type': 'application/json' });
      res.end(payload);
    });
  });
});

server.listen(PORT, '127.0.0.1', () => {
  console.log(`quick-service-proxy listening on 127.0.0.1:${PORT} (upstream proxy: ${upstreamProxy || 'direct'})`);
});

