// Writes the partner, request and admin web pages as they are in services/partner, with sample answers instead of the network.
import { writeFileSync } from "node:fs";
import * as P from "../../services/partner/src/pages.js";
const out = process.argv[2];
const sample = `<script>{const[S,T,F]=location.hash.slice(1).split('.');document.documentElement.dataset.t=T;
let claimed=!S.endsWith('new'),status='pending',msgs=[{id:1,fromAdmin:0,kind:'text',body:'My ride is here early and Sam is not answering. Can you end this one?',sessionId:'s1',at:Date.now()-120000}];
const no=(s,e)=>[s,{error:e}],api=(u,b)=>{const pin=p=>p==='1234'?null:no(403,'That PIN isn’t right. In this preview the PIN is 1234.');
if(/status$/.test(u))return[200,{claimed,name:'Sam'}];if(/claim$/.test(u)){claimed=true;return[200,{ok:true}]}
if(/\\/code$/.test(u))return pin(b.pin)&&!S.endsWith('new')?pin(b.pin):[200,{code:String(100000+Math.floor(Date.now()/30000)*7919%900000),secondsLeft:30-Math.floor(Date.now()/1000)%30,expiresIn:30,request:null}];
if(/api\\/r\\//.test(u)){if(pin(b.pin))return pin(b.pin);if(b.decision)status=b.decision==='allow'?'allowed':'denied';return[200,{status,person:'Tray',minutesLeft:40}]}
if(/admin\\/threads$/.test(u))return[200,{threads:[{accountId:'6WOyqysample',lastAt:Date.now(),unread:1}]}];
if(/reply$/.test(u)){msgs.push({id:msgs.length+1,fromAdmin:1,kind:'text',body:b.body,at:Date.now()});return[200,{ok:true}]}
if(/unlock$/.test(u)){msgs.push({id:msgs.length+1,fromAdmin:1,kind:'unlock',body:'x',sessionId:b.sessionId,at:Date.now()});return[200,{ok:true}]}
if(/admin/.test(u))return[200,{accountId:'6WOyqysample',partnerClaimed:true,unlocksLast30Days:0,messages:msgs}];return no(404,'Not in the preview')};
window.fetch=async(u,o={})=>{const[s,b]=api(String(u),o.body?JSON.parse(o.body):{});await new Promise(r=>setTimeout(r,150));return new Response(JSON.stringify(b),{status:s,headers:{'content-type':'application/json'}})};window.confirm=()=>true;
let armed=false;addEventListener('click',e=>{if(!armed||F==='follow')return;const b=e.target.closest('button'),v=document.getElementById('pin')?.value,ok=S.endsWith('partner-new')?/^\\d{4}$/.test(v):v==='1234';
const to=!b?0:b.id==='signin'?'web-admin':S==='web-partner-new'&&ok?'web-partner-pin':S==='web-partner-pin'&&ok?'web-partner-code':S==='web-request'&&ok?'web-request-answer':/^(allow|deny)$/.test(b.id)&&S==='web-request-answer'?'web-request-done':0;
if(to){e.preventDefault();e.stopImmediatePropagation();parent.postMessage({from:'lockdin',nav:to,stay:true},'*')}},true);
addEventListener('load',()=>setTimeout(async()=>{const $=i=>document.getElementById(i),w=t=>new Promise(r=>setTimeout(r,t)),pin=async()=>{$('pin').value='1234';$('go').click();await w(400)};
if(S==='web-partner-code'||S==='web-request-answer'||S==='web-request-done')await pin();if(S==='web-request-done'){$('allow').click();await w(300)}
if(S==='web-admin'){$('pw').value='sample';$('signin').click();await w(500);document.querySelector('#threads button')?.click();await w(300)}armed=true;parent.postMessage({from:'lockdin',shown:S,missed:''},'*')},300))}</script>`;
for (const [n, h] of [["partner", P.partnerPage("samplelink")], ["request", P.requestPage("samplerequest")], ["admin", P.adminPage()]]) {
  const css = h.replace(/@media \(prefers-color-scheme: ?dark\) ?\{:root(\{[^}]*\})\}/g, ":root[data-t=dark]$1");
  writeFileSync(`${out}/${n}.html`, css.replace("</head>", sample + "</head>"));
}
