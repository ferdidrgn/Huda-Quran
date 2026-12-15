import { spawnSync } from 'node:child_process';
import { readFileSync, lstatSync } from 'node:fs';
import { resolve } from 'node:path';

const argv = process.argv.slice(2);
const mode = argv.includes('--tracked') ? 'tracked' : 'staged';
const repoIndex = argv.indexOf('--repo');
const repo = repoIndex < 0 ? process.cwd() : argv[repoIndex + 1];
if (!repo || (argv.includes('--staged') && argv.includes('--tracked')) || argv.some((arg, index) => !['--staged', '--tracked', '--repo'].includes(arg) && !(repoIndex >= 0 && index === repoIndex + 1))) {
  console.error('Usage: node scripts/check-secrets.mjs [--staged|--tracked] [--repo directory]');
  process.exit(2);
}
function git(args, encoding = 'utf8') {
  const result = spawnSync('git', ['-C', repo, ...args], { encoding, maxBuffer: 64 * 1024 * 1024 });
  if (result.error || result.status !== 0) throw new Error('Unable to read Git file inventory or staged blob');
  return result.stdout;
}
const rules = [
  ['private-key', /-----BEGIN (?:RSA |EC |DSA |OPENSSH |ENCRYPTED )?PRIVATE KEY-----/],
  ['aws-access-key', /\b(?:AKIA|ASIA)[A-Z0-9]{16}\b/],
  ['github-token', /\b(?:gh[pousr]_[A-Za-z0-9]{36,255}|github_pat_[A-Za-z0-9_]{60,255})\b/],
  ['anthropic-secret', /\bsk-ant-[A-Za-z0-9_-]{30,}\b/],
  ['openai-secret', /\bsk-(?:proj-|svcacct-)[A-Za-z0-9_-]{30,}\b/],
];
const forbiddenFile = path => /(?:^|\/)\.env(?:\..+)?$/.test(path) && !/(?:^|\/)\.env\.example$/.test(path)
  || /\.(?:jks|keystore|p12|pfx)$/i.test(path);
try {
  const names = git(mode === 'staged'
    ? ['diff', '--cached', '--name-only', '--diff-filter=ACMR', '-z']
    : ['ls-files', '-z']).split('\0').filter(Boolean);
  let findings = 0;
  let skipped = 0;
  for (const name of names) {
    const report = rule => { console.error(`${JSON.stringify(name)}: ${rule}`); findings++; };
    if (forbiddenFile(name)) { report('sensitive-file'); continue; }
    let bytes;
    try {
      if (mode === 'tracked' && lstatSync(resolve(repo, name)).isSymbolicLink()) { skipped++; continue; }
      bytes = mode === 'staged' ? git(['show', `:${name}`], null) : readFileSync(resolve(repo, name)); }
    catch (error) {
      if (mode === 'tracked' && error.code === 'ENOENT') continue;
      throw error;
    }
    if (bytes.length > 10 * 1024 * 1024 || bytes.includes(0)) { skipped++; continue; }
    const source = bytes.toString('utf8');
    for (const [id, pattern] of rules) if (pattern.test(source)) report(id);
  }
  console.log(`Secret guard: ${names.length} ${mode} paths; ${findings} findings; ${skipped} binary/oversized/symlink skipped.`);
  process.exitCode = findings ? 1 : 0;
} catch {
  // Git stderr or exception messages may contain data; diagnostics deliberately exclude them.
  console.error('Secret guard could not complete. Check Git availability and file access.');
  process.exitCode = 2;
}
