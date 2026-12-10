const packager = require('@electron/packager');
packager({
  dir: '.', name: 'Qat', platform: 'win32', arch: 'x64', out: 'release', overwrite: true,
  icon: 'assets/icon.ico', ignore: [/^\/dist/, /^\/release/, /^\/tools/, /\.log$/],
  win32metadata: { 'requested-execution-level': 'requireAdministrator' },
}).then((r) => console.log('Packed:', r.join(', ')), (e) => { console.error(e); process.exit(1); });
