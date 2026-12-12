const { spawn } = require('child_process');
const path = require('path');

const functionsDir = path.resolve(__dirname, '..');
const firebaseBin = path.join(functionsDir, 'node_modules', 'firebase-tools', 'lib', 'bin', 'firebase.js');
const args = ['emulators:start', '--project', 'demo-student-manager', ...process.argv.slice(2)];
const env = {
  ...process.env,
  FUNCTIONS_DISCOVERY_TIMEOUT: process.env.FUNCTIONS_DISCOVERY_TIMEOUT || '60'
};

const child = spawn(process.execPath, [firebaseBin, ...args], {
  cwd: functionsDir,
  env,
  stdio: 'inherit'
});

for (const signal of ['SIGINT', 'SIGTERM']) {
  process.on(signal, () => {
    if (!child.killed) child.kill(signal);
  });
}

child.on('exit', (code, signal) => {
  if (signal) process.kill(process.pid, signal);
  process.exit(code ?? 1);
});
