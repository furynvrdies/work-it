const VERSION='workit-mobile-2ad6890247fc'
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
