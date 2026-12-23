const ts=require('typescript'),test=require('node:test'),assert=require('node:assert/strict'),fs=require('fs')
const path=fs.existsSync('scripts/VTuber Now')?'scripts/VTuber Now':'scripts/vtuber-now'
const src=fs.readFileSync(path+'/library.tsx','utf8')
const code=ts.transpile(src.slice(src.indexOf('type RequestSlot='),src.indexOf('function MediaSkeleton(')),{target:ts.ScriptTarget.ES2020})
const channel='UC5CwaMl1eIgY8h02uZw7u8A'
const tick=()=>new Promise(r=>setImmediate(r))
function setup(){
 const pages=new Map(),timers=new Map(),urls=[]
 let complete,backup,signal
 const ctx={pages,AbortController,getOrg:()=> 'Hololive',channelOK:id=>id===channel,yt:'https://www.youtube.com',archiveRows:v=>v,sortClips(){},remember:(k,v)=>pages.set(k,v),
 setTimeout(fn,ms){timers.set(ms,fn);return ms},clearTimeout:id=>timers.delete(id),
 readArchive:(k,f,n,s)=>{signal=s;return new Promise(r=>complete=()=>r({rows:[{id:'main'}],count:1,more:false}))},
 fetch:url=>{urls.push(url);return new Promise(r=>backup=()=>r({ok:true,text:async()=>''}))},parseMedia:()=>[{id:'backup'}]}
 const {page,release}=Function(...Object.keys(ctx),code+';return {page,release}')(...Object.values(ctx))
 const owner={}
 return {pages,urls,start:(kind='回放',filter={})=>page(kind,'id',false,owner,{channel,...filter},false,undefined,'星街すいせい'),cancel:()=>release(owner),fire:ms=>timers.get(ms)?.(),done:()=>complete(),alt:()=>backup(),aborted:()=>signal.aborted}
}
for(const kind of ['回放','视频'])test(kind+' slow primary uses matching tab, ignores late result',async()=>{
 const h=setup(),result=h.start(kind)
 h.fire(3000)
 assert.deepEqual(h.urls,['https://www.youtube.com/channel/'+channel+(kind==='回放'?'/streams':'/videos')])
 h.alt()
 assert.equal((await result).items[0].id,'backup')
 h.done();await tick()
 assert.equal(h.pages.get(kind+'|id').items[0].id,'backup')
})
test('both stalled: timeout releases slot and retry succeeds',async()=>{
 const h=setup(),result=h.start()
 h.fire(3000);h.fire(12000);await assert.rejects(result,/超时/)
 assert.ok(h.aborted())
 const retry=h.start();h.done()
 assert.equal((await retry).items[0].id,'main')
 h.fire(3000);assert.equal(h.urls.length,1)
})
test('switching tabs cancels late preview and archive writes',async()=>{
 const h=setup(),result=h.start()
 h.fire(3000);h.cancel();h.alt();h.done()
 await assert.rejects(result);assert.equal(h.pages.size,0)
})
for(const [kind,f] of [['烤肉',{}],['视频',{oldest:true}],['回放',{term:'x'}]])test(kind+JSON.stringify(f)+' no mixed preview',async()=>{
 const h=setup(),result=h.start(kind,f)
 h.fire(3000);assert.equal(h.urls.length,0)
 h.fire(12000);await assert.rejects(result,/超时/)
})
