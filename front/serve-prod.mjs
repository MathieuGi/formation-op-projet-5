import { createReadStream, promises as fs } from 'node:fs';
import { createServer, request as httpRequest } from 'node:http';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const frontendPort = 4200;
const backendUrl = new URL('http://localhost:8080');
const root = path.join(path.dirname(fileURLToPath(import.meta.url)), 'dist', 'front', 'browser');

const mimeTypes = {
  '.avif': 'image/avif',
  '.css': 'text/css; charset=utf-8',
  '.html': 'text/html; charset=utf-8',
  '.ico': 'image/x-icon',
  '.js': 'text/javascript; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.png': 'image/png',
  '.svg': 'image/svg+xml',
  '.webp': 'image/webp',
  '.woff2': 'font/woff2',
};

const proxyApiRequest = (request, response) => {
  const proxyRequest = httpRequest(
    {
      hostname: backendUrl.hostname,
      port: backendUrl.port,
      method: request.method,
      path: request.url,
      headers: {
        ...request.headers,
        host: backendUrl.host,
      },
    },
    (proxyResponse) => {
      response.writeHead(proxyResponse.statusCode ?? 502, proxyResponse.headers);
      proxyResponse.pipe(response);
    },
  );

  proxyRequest.on('error', () => {
    response.writeHead(502, { 'Content-Type': 'text/plain; charset=utf-8' });
    response.end('Unable to reach the backend server.');
  });
  request.pipe(proxyRequest);
};

const sendFile = async (response, filePath) => {
  const stat = await fs.stat(filePath);
  response.writeHead(200, {
    'Content-Length': stat.size,
    'Content-Type': mimeTypes[path.extname(filePath)] ?? 'application/octet-stream',
  });
  createReadStream(filePath).pipe(response);
};

const server = createServer(async (request, response) => {
  if (request.url?.startsWith('/api')) {
    proxyApiRequest(request, response);
    return;
  }

  const pathname = decodeURIComponent(new URL(request.url ?? '/', 'http://localhost').pathname);
  const requestedPath = path.resolve(root, `.${pathname}`);

  if (requestedPath !== root && !requestedPath.startsWith(`${root}${path.sep}`)) {
    response.writeHead(403);
    response.end();
    return;
  }

  try {
    const filePath = pathname === '/' ? path.join(root, 'index.html') : requestedPath;
    const stat = await fs.stat(filePath);
    await sendFile(response, stat.isDirectory() ? path.join(filePath, 'index.html') : filePath);
  } catch {
    await sendFile(response, path.join(root, 'index.html'));
  }
});

server.listen(frontendPort, 'localhost', () => {
  console.log(`Production frontend: http://localhost:${frontendPort}`);
  console.log(`API proxy: ${backendUrl.origin}/api`);
});
