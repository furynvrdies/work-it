const VERSION='workit-mobile-ca30f661d8bd'
const files=['./','./index.html','./manifest.webmanifest','./icon-192.png','./icon-512.png','./apple-touch-icon.png']
self.addEventListener('install', e=>e.waitUntil(caches.open(VERSION).then(c=>c.addAll(files))))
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
