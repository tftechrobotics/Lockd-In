// Loads the app's fonts and pictures, then the app, and passes messages between it and the reviewer.
{
// Keep each drawn frame readable, so a comment can carry a small picture of what was on screen.
let screen=null;const gc=HTMLCanvasElement.prototype.getContext;HTMLCanvasElement.prototype.getContext=function(t,o){if(/webgl/.test(t))screen=this;return gc.call(this,t,/webgl/.test(t)?{...o,preserveDrawingBuffer:true}:o)};
const snap=()=>{try{const c=screen,o=document.createElement('canvas');o.width=240;o.height=Math.round(240*c.height/c.width);o.getContext('2d').drawImage(c,0,0,o.width,o.height);return o.toDataURL('image/jpeg',.72)}catch{return null}};
const wait=document.getElementById('wait'),say=m=>parent.postMessage({from:'lockdin',...m},'*');
let want=null,app=null;
const show=()=>{if(!app||!want)return;document.documentElement.className=document.body.className=want.dark?'dark':'';wait.style.opacity=1;wait.hidden=false;wait.textContent=want.quiet?'':'Opening the page…';app.setFollow(!!want.follow);app.showPage(want.id,want.dark,want.still)};
globalThis.__ready=()=>{say({ready:true});const h=location.hash.slice(1).split('.');if(!want&&h[0])want={id:h[0],dark:h[1]==='dark',still:false};show()};
let down=0,batch=[];addEventListener('pointerdown',()=>down=performance.now(),true);addEventListener('keydown',()=>down=performance.now(),true);
// One tap can touch several places at once: report where it ends up, and only for something the person did.
globalThis.__nav=(id,stay)=>{if(performance.now()-down>1800)return;batch.push(id);if(batch.length===1)setTimeout(()=>{say({nav:batch.includes('setup-unlocked')?'setup-unlocked':batch.at(-1),stay});batch=[]},60)};
globalThis.__shown=(id,missed)=>{wait.style.opacity=0;setTimeout(()=>wait.hidden=true,220);say({shown:id,missed})};
addEventListener('message',e=>{if(e.source!==parent||!e.data||e.data.to!=='lockdin')return;const d=e.data;if(d.snap){say({snap:snap(),key:d.snap});return}if('follow'in d&&!d.id){if(want)want.follow=d.follow;app&&app.setFollow(d.follow);return}if(d.paint){if(screen){screen.style.opacity=screen.style.opacity==='0.999'?'1':'0.999';screen.style.transform=screen.style.transform?'':'translateZ(0)'}return}if(d.back){app&&app.goBack();return}if(d.id){want=d;show()}});
addEventListener('error',e=>{wait.hidden=false;wait.style.opacity=1;wait.textContent='The live app stopped. Press Restart.';say({error:String(e.message).slice(0,300)})});
(async()=>{try{globalThis.__assets=await(await fetch('assets.json')).json();const s=document.createElement('script');s.src='app.js';s.onload=async()=>{app=await globalThis['lockdin-web-preview'];show()};s.onerror=()=>{throw 0};document.body.append(s)}catch(e){wait.textContent='The live app didn’t load. Check your connection and press Restart.';say({error:'load '+e})}})();
}
