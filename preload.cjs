const {contextBridge,ipcRenderer}=require('electron')
contextBridge.exposeInMainWorld('furyDesktop',{
  transcribe:(samples,language)=>ipcRenderer.invoke('fury:run',{kind:'speech',samples,language}),
  segment:text=>ipcRenderer.invoke('fury:run',{kind:'plan',text}),
  cancel:()=>ipcRenderer.send('fury:cancel'),
  onProgress:fn=>ipcRenderer.on('fury:progress',(_,message)=>fn(message))
})
