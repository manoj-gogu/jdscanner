'use strict';

const path = require('path');
const addon = require(path.join(__dirname, 'build', 'Release', 'keyword_engine'));
const express = require('express');

const app = express();
app.use(express.json());

app.post('/keywords', (req, res) => {
  const { text, top_n = 30 } = req.body;
  if (!text || typeof text !== 'string') {
    return res.status(400).json({ error: 'text (string) is required' });
  }
  const start = process.hrtime.bigint();
  const keywords = addon.extractKeywords(text, top_n);
  const latencyMs = Number(process.hrtime.bigint() - start) / 1e6;
  res.json({ keywords, latency_ms: latencyMs.toFixed(3) });
});

app.get('/health', (_req, res) => res.json({ status: 'ok' }));

const PORT = process.env.PORT || 3001;
const server = app.listen(PORT, () => console.log(`keyword-engine listening on :${PORT}`));
// Outlive the API's idle connections so a pooled connection is not closed mid-request.
server.keepAliveTimeout = 65000;
server.headersTimeout = 66000;
