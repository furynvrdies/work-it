from pathlib import Path
import json,hashlib
import base64
def secure(html):
    code=html.split('<script>',1)[1].split('</script>',1)[0]
    digest=base64.b64encode(hashlib.sha256(code.encode()).digest()).decode()
    return html.replace("script-src 'unsafe-inline'", "script-src 'sha256-"+digest+"'")

s=Path('index.html').read_text()
s=s.replace('width=device-width,initial-scale=1','width=device-width,initial-scale=1,viewport-fit=cover,interactive-widget=resizes-content')
s=s.replace('</style>',Path('mobile.css').read_text()+'</style>')
s=s.replace("'use strict'", """'use strict'
if(window.WorkItPhone?.topInset)document.documentElement.style.setProperty('--statusInset',window.WorkItPhone.topInset()+'px')
if(!window.structuredClone)window.structuredClone=x=>JSON.parse(JSON.stringify(x))
if(!Array.prototype.at)Object.defineProperty(Array.prototype,'at',{value:function(i){return this[i<0?this.length+i:i]}})
""",1)
s=s.replace('<title>', '<meta name="theme-color" content="#09090a"><title>',1)
s=s.replace("function draw(animate=false){", """function draw(animate=false){
 $('meta[name=theme-color]').content=me.light?'#f3f3f4':'#09090a'
 window.WorkItPhone?.light(!!me.light)
""")
s=s.replace('Shortcuts · N for a task · / to search · F for focus · Esc to close','Slide across the dock to switch tabs. Tap the microphone to open Fury AI.')
s=s.replace("if(window.requestAnimationFrame){", """window.addEventListener('pageshow',()=>{slide();tick()})
document.addEventListener('visibilitychange',()=>{if(!document.hidden){tick();slide()}})
window.visualViewport?.addEventListener('resize',()=>{
 const h=window.visualViewport.height
 document.documentElement.style.setProperty('--keyboard',Math.max(0,window.innerHeight-h-window.visualViewport.offsetTop)+'px')
})
if(window.requestAnimationFrame){""")
s=s.replace('</style>',"""@supports (-webkit-touch-callout:none){dialog[open]{max-height:calc(96dvh - var(--keyboard,0px));bottom:var(--keyboard,0px)}}
</style>""")
web=s.replace("script-src 'unsafe-inline'", "script-src 'unsafe-inline'; worker-src 'self'; manifest-src 'self'; connect-src 'self' https://workit-fury-sync.onwardmile512.chatgpt.site; object-src 'none'; base-uri 'none'; form-action 'none'").replace('img-src data:',"img-src 'self' data:")
web=web.replace('<title>', '''<link rel="manifest" href="./manifest.webmanifest"><link rel="apple-touch-icon" href="./apple-touch-icon.png"><meta name="apple-mobile-web-app-capable" content="yes"><meta name="apple-mobile-web-app-title" content="WORK IT"><meta name="apple-mobile-web-app-status-bar-style" content="black-translucent"><meta name="mobile-web-app-capable" content="yes"><title>''',1)
web=web.replace('</script></body>',Path('pwa.js').read_text()+"""
</script></body>""")
web=secure(web)
p=Path('pages');p.mkdir(exist_ok=True)
(p/'index.html').write_text(web)
(p/'.nojekyll').write_text('\n')
manifest={'name':'WORK IT','short_name':'WORK IT','description':'Task planner, focus timer and Fury AI routine builder','display':'standalone','display_override':['standalone'],'start_url':'./','scope':'./','id':'./','theme_color':'#09090a','background_color':'#09090a','icons':[{'src':f'icon-{n}.png','sizes':f'{n}x{n}','type':'image/png','purpose':'any maskable'} for n in [192,512]]}
(p/'manifest.webmanifest').write_text(json.dumps(manifest,indent=2))
(p/'sw.js').write_text("""const VERSION='workit-mobile-"""+hashlib.sha256(web.encode()).hexdigest()[:12]+"""'
const files=['./','./index.html','./manifest.webmanifest','./icon-192.png','./icon-512.png','./apple-touch-icon.png']
self.addEventListener('install', e=>e.waitUntil(caches.open(VERSION).then(c=>c.addAll(files.map(f=>new Request(new URL(f,self.registration.scope),{cache:'reload'}))))))
self.addEventListener('message',e=>{if(e.data==='INSTALL')e.waitUntil(self.skipWaiting())})
self.addEventListener('activate',e=>e.waitUntil((async()=>{
 for(const key of await caches.keys())if(key.startsWith('workit-mobile-')&&key!==VERSION)await caches.delete(key)
 await self.clients.claim()
})()))
self.addEventListener('fetch',e=>{
 if(e.request.method!=='GET'||!e.request.url.startsWith(self.registration.scope))return
 e.respondWith((async()=>{
 const cache=await caches.open(VERSION)
 const cached=await cache.match(e.request,{ignoreSearch:true})
 if(cached)return cached
 try{return await fetch(e.request)}catch(err){
 if(e.request.mode==='navigate')return cache.match('./')
 throw err
 }
 })())
})
""")
s=s.replace("location.reload()","window.WorkItPhone.reloadApp()")
s=s.replace("function backup(){","""function backup(){
 if(window.WorkItPhone){window.WorkItPhone.saveBackup(JSON.stringify({workIt:2,tasks},null,2),day());return}
""")
s=s.replace("navigator.vibrate?.(8)","window.WorkItPhone.tap()").replace("navigator.vibrate?.(20)","window.WorkItPhone.tap()")
s=s.replace("if(desktop){\n   const stream", """if(window.WorkItPhone){
   reportVoice('Listening with Android speech input…')
   window.WorkItPhone.dictate(speechLang)
   return
  }
  if(desktop){
   const stream""")
s=s.replace('Browser speech may use an online service. Choose the language you speak most.', 'Android speech input may use an online service. Record more to append another phrase.')
s=s.replace("auto',desktop?'Auto · Hinglish':'Hinglish · Hindi mic'", "auto',desktop?'Auto · Hinglish':'Hinglish · Hindi mic'")
s=s.replace("document.onkeydown=e=>{","""window.phoneTranscript=(text,msg)=>{if(speaking)finishSpeech(speaking,text,msg)}
window.mobileBack=()=>{
 if(modal.open){abortSpeech();modal.close();return true}
 if(document.activeElement?.matches('input,textarea,select')){document.activeElement.blur();return true}
 if(authScreen){
  if(document.querySelector('[name=username],[name=code]')){gate('login');return true}
  return false
 }
 if(page!=='tasks'||category||dateFilter||filter!=='All'||search){go('tasks');return true}
 return false
}
document.onkeydown=e=>{""")
assert "window.WorkItPhone.dictate" in s
Path('android/assets').mkdir(exist_ok=True)
s=s.replace("script-src 'unsafe-inline'", "script-src 'unsafe-inline'; connect-src https://workit-fury-sync.onwardmile512.chatgpt.site; base-uri 'none'; form-action 'none'; object-src 'none'")
Path('android/assets/index.html').write_text(secure(s))

