const { app, BrowserWindow, session } = require('electron');
const { ElectronBlocker } = require('@ghostery/adblocker-electron');

app.on('web-contents-created', (_e, contents) => {
  // nessuna finestra nuova: il player si apre dentro l'app
  contents.setWindowOpenHandler(({ url }) => {
    const host = contents.hostWebContents;
    if (host && /^https?:/i.test(url)) {
      const site = u => new URL(u).hostname.split('.').slice(-2).join('.');
      if (site(url) === site(contents.getURL())) contents.loadURL(url);
      else host.executeJavaScript(`offer(${JSON.stringify(url)})`);
    }
    return { action: 'deny' };
  });
});

app.whenReady().then(async () => {
  const web = session.fromPartition('persist:web');
  web.setUserAgent(web.getUserAgent(), 'it-IT,it'); // chiede ai siti la versione italiana
  // niente richieste di notifiche, posizione ecc.
  web.setPermissionRequestHandler((_wc, perm, done) => done(perm === 'fullscreen'));
  try {
    const blocker = await ElectronBlocker.fromPrebuiltAdsAndTracking(fetch);
    blocker.enableBlockingInSession(web);
  } catch (err) {
    console.error('Filtri pubblicità non caricati:', err.message);
  }
  const win = new BrowserWindow({
    width: 1280, height: 800, backgroundColor: '#0a1020',
    autoHideMenuBar: true, title: 'Premium',
    webPreferences: { webviewTag: true }
  });
  win.on('page-title-updated', e => e.preventDefault());
  win.loadFile('index.html');
});

app.on('window-all-closed', () => app.quit());
