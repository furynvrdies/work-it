const { app, BrowserWindow, session } = require('electron');
const path = require('path');

const {ipcMain,utilityProcess}=require('electron')
const {pathToFileURL}=require('node:url')
const entry=pathToFileURL(path.join(__dirname,'index.html')).href
let worker, pending, idle
function stopInference() {
  clearTimeout(idle)
  const old=worker
  worker=null
  if(pending)pending.reject(new Error('Inference cancelled'))
  pending=null
  old?.kill()
}
function trusted(e){
  return e.senderFrame===e.sender.mainFrame && e.senderFrame.url===entry
}
ipcMain.on('fury:cancel',e=>{if(trusted(e))stopInference()})
ipcMain.handle('fury:run',(event,job)=>{
  if(!trusted(event)||pending)throw Error('Fury is unavailable or busy')
  const speech=job.kind==='speech'
  if(speech ? !(job.samples instanceof Float32Array && job.samples.length>0 &&
     job.samples.length<=16000*301 && ['auto','hindi','english'].includes(job.language))
     : !(job.kind==='plan' && typeof job.text==='string' && job.text.length<=1800))throw Error('Invalid request')
  clearTimeout(idle)
  if(!worker){
    const child=utilityProcess.fork(path.join(__dirname,'fury.cjs'),[],{serviceName:'Fury AI'})
    worker=child
    child.on('exit',()=>{
      if(worker!==child)return
      worker=null
      pending?.reject(Error('Fury AI stopped'))
      pending=null
    })
    child.on('message',msg=>{
      if(worker!==child||!pending)return
      if(msg.progress){
        if(!pending.sender.isDestroyed())pending.sender.send('fury:progress',msg.progress)
        return
      }
      clearTimeout(idle)
      const request=pending
      pending=null
      if(msg.error)request.reject(Error(msg.error))
      else request.resolve(msg.result)
      idle=setTimeout(stopInference,5*60*1000)
    })
  }
  return new Promise((resolve,reject)=>{
    pending={resolve,reject,sender:event.sender}
    idle=setTimeout(stopInference,15*60*1000)
    worker.postMessage({...job,cache:path.join(app.getPath('userData'),'fury-models')})
  })
})
app.on('before-quit',stopInference)

function createWindow() {
  const win = new BrowserWindow({
    fullscreen: true,
    width: 1180,
    height: 840,
    minWidth: 360,
    minHeight: 520,
    title: 'Work It',
    icon: path.join(__dirname, 'icon.ico'),
    autoHideMenuBar: true,
    backgroundColor: '#09090b',
    webPreferences: {
      preload: path.join(__dirname,'preload.cjs'),
      contextIsolation: true,
      nodeIntegration: false,
      sandbox: true
    }
  });

  win.webContents.on("before-input-event", (event, key) => {
    if (key.type !== "keyDown" || key.isAutoRepeat) return
    if (key.key === "F11") { event.preventDefault(); win.setFullScreen(!win.isFullScreen()) }
  })
  win.webContents.setWindowOpenHandler(() => ({ action: 'deny' }));
  win.webContents.on('will-navigate', (event,url) => {
    event.preventDefault()
    if (['mailto:workfury.net@gmail.com','mailto:workfury.net@gmail.com?subject=Unsubscribe'].includes(url)) {
      require('electron').shell.openExternal(url)
    }
  });
  session.defaultSession.setPermissionRequestHandler((sender, permission, callback, details) => {
    const audioOnly = details.mediaTypes?.length === 1 && details.mediaTypes[0] === 'audio';
    callback(sender === win.webContents && permission === 'media' && audioOnly);
  });

  win.on('closed',stopInference)
  win.webContents.on('did-start-navigation',stopInference)
  win.loadFile(path.join(__dirname, 'index.html'));
}

app.whenReady().then(() => {
  createWindow();

  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') app.quit();
});
