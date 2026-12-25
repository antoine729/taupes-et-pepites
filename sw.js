// Garde le jeu disponible hors connexion ; la version en ligne passe en premier.
const C='hiver-18',F=['./','index.html','tiles.js','a1.js','a2.js','a3.js','e2.js','e3.js','a7.js','e4.js','e5.js','manifest.webmanifest','icon-192.png','icon-512.png','icon-180.png'];
self.addEventListener('install',e=>{self.skipWaiting();e.waitUntil(caches.open(C).then(c=>c.addAll(F)))});
self.addEventListener('activate',e=>e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>/^(hiver|valbourg|taupes|barrage)-/.test(x)&&x!==C).map(x=>caches.delete(x)))).then(()=>self.clients.claim())));
self.addEventListener('fetch',e=>{if(e.request.method!=='GET')return;const own=new URL(e.request.url).origin===location.origin&&e.request.mode!=='navigate';e.respondWith(fetch(e.request,own?{cache:'no-cache'}:{}).then(r=>{if(r.ok||r.type==='opaque'){const k=r.clone();caches.open(C).then(c=>c.put(e.request,k))}return r}).catch(()=>caches.match(e.request,{ignoreSearch:true}).then(r=>r||Response.error())))});
