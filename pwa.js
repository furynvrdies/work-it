if('serviceWorker' in navigator&&location.protocol!=='file:'){
 navigator.serviceWorker.register('./sw.js',{scope:'./',updateViaCache:'none'}).then(reg=>{
  let installing=false,open=false
  const offer=()=>{
   const worker=reg.waiting
   if(!worker||open||!navigator.serviceWorker.controller||document.hidden||Number(localStorage.getItem('updateLater'))>Date.now())return
   if(modal.open||document.activeElement?.matches('input,textarea,select')){setTimeout(offer,8000);return}
   open=true
   const panel=document.createElement('dialog')
   panel.innerHTML='<h2>Update available</h2><p>Refresh Work It to use the latest features. Saved tasks stay on this device.</p><div class="row"><button class="out">Later</button><button class="primary">Install now</button></div>'
   document.body.append(panel)
   panel.querySelector('.out').onclick=()=>panel.close()
   panel.onclose=()=>{open=false;panel.remove();if(!installing)localStorage.setItem('updateLater',Date.now()+86400000)}
   panel.querySelector('.primary').onclick=()=>{
    installing=true;panel.close()
    worker.postMessage('INSTALL')
    setTimeout(()=>{if(!reg.waiting)location.reload();else{installing=false;toast('Update paused. Reopen Work It to retry.')}},6000)
   }
   panel.showModal()
  }
  navigator.serviceWorker.addEventListener('controllerchange',()=>{if(installing)location.reload()})
  const watch=()=>reg.installing?.addEventListener('statechange',()=>setTimeout(offer,100))
  reg.addEventListener('updatefound',watch);watch();offer()
  const check=()=>{if(!document.hidden){reg.update().catch(()=>{});offer()}}
  document.addEventListener('visibilitychange',check);setInterval(check,900000)
 }).catch(()=>{})
}
