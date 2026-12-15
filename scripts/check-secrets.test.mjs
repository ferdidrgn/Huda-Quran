import { test } from 'node:test';
import assert from 'node:assert/strict';
import { mkdtempSync, writeFileSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { join, resolve, dirname, basename } from 'node:path';
import { spawnSync } from 'node:child_process';
const scanner = resolve('scripts/check-secrets.mjs');
function fixture(body) {
  const repo = mkdtempSync(join(tmpdir(), 'huda-secret-guard-'));
  const git = (...args) => { const r = spawnSync('git', ['-C', repo, ...args]); assert.equal(r.status, 0); };
  const scan = mode => spawnSync(process.execPath, [scanner, mode, '--repo', repo], { encoding: 'utf8' });
  try { git('init', '-q'); body({ repo, git, scan }); }
  finally {
    assert.equal(dirname(resolve(repo)), resolve(tmpdir()));
    assert.ok(basename(repo).startsWith('huda-secret-guard-'));
    rmSync(repo, { recursive: true, force: true });
  }
}
test('staged contents, rather than later working-tree edits, are scanned without disclosing values', () => fixture(({ repo, git, scan }) => {
  const fake = 'AKIA' + 'A'.repeat(16);
  writeFileSync(join(repo, 'credential.txt'), fake); git('add', 'credential.txt');
  writeFileSync(join(repo, 'credential.txt'), 'clean working tree');
  const result = scan('--staged');
  assert.equal(result.status, 1);
  assert.match(result.stderr, /aws-access-key/);
  assert.ok(!result.stdout.includes(fake) && !result.stderr.includes(fake));
  assert.equal(scan('--tracked').status, 0);
}));
test('ignored and untracked files are excluded while public SDK identifiers are accepted', () => fixture(({ repo, git, scan }) => {
  writeFileSync(join(repo, '.gitignore'), '.env\n');
  writeFileSync(join(repo, '.env'), 'not part of the inventory');
  writeFileSync(join(repo, 'public.txt'), 'goog_publicSDKIdentifier\nAIzaPublicClientIdentifier\nAPI key configuration documentation');
  git('add', '.gitignore', 'public.txt');
  assert.equal(scan('--tracked').status, 0);
  assert.equal(scan('--staged').status, 0);
}));
test('private-key headers are rejected and binary inputs are skipped', () => fixture(({ repo, git, scan }) => {
  const marker = ['-----BEGIN ', 'PRIVATE KEY-----'].join('');
  writeFileSync(join(repo, 'private.pem'), marker + '\nSYNTHETIC_TEST_ONLY');
  writeFileSync(join(repo, 'image.bin'), Buffer.from([0, 1, 2, 3]));
  git('add', 'private.pem', 'image.bin');
  const result = scan('--tracked');
  assert.equal(result.status, 1);
  assert.match(result.stderr, /private-key/);
  assert.ok(!result.stderr.includes(marker));
  assert.match(result.stdout, /1 binary\/oversized\/symlink skipped/);
}));
test('forced staging of secret containers fails, while the example file remains permitted', () => fixture(({ repo, git, scan }) => {
  writeFileSync(join(repo, '.env'), 'SYNTHETIC_TEST_ONLY');
  writeFileSync(join(repo, '.env.example'), 'KEY=your-key-here');
  git('add', '.env', '.env.example');
  const result = scan('--staged');
  assert.equal(result.status, 1);
  assert.match(result.stderr, /sensitive-file/);
  assert.ok(!result.stderr.includes('.env.example'));
}));

test('unknown flags and conflicting inventory modes fail closed', () => {
  for (const args of [['--bogus'], ['--staged', '--tracked'], ['--repo']]) {
    const result = spawnSync(process.execPath, [scanner, ...args], { encoding: 'utf8' });
    assert.equal(result.status, 2);
  }
});
