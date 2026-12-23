const test=require('node:test'),assert=require('node:assert/strict'),ts=require('typescript'),fs=require('fs')
const channel='UC5CwaMl1eIgY8h02uZw7u8A',song={video_id:'0123456789A',name:'Sample',start:12,end:40},at=Date.now()
const ok=data=>({ok:true,status:200,json:async()=>data})
const deferred=()=>{let resolve;const promise=new Promise(r=>resolve=r);return {resolve,promise}}
function env(app,fetch,overrides={}){
 const data=new Map(),storage={get:k=>structuredClone(data.get(k)),set:(k,v)=>{data.set(k,structuredClone(v));return true},remove:k=>data.delete(k)}
 const modules={scripting:{fetch},...overrides}
 let key='test-only',now=at
 const keychain={get:()=>key,set:(k,v)=>!!(key=v),remove:()=>{key='';return true}}
 function load(name){
  if(modules[name])return modules[name]
  const path=(fs.existsSync('scripts/VTuber '+app)?'scripts/VTuber '+app:'scripts/vtuber-'+app.toLowerCase())+'/'+name
  const file=[path+'.ts',path+'.tsx'].find(fs.existsSync),exp=modules[name]={}
  const js=ts.transpileModule(fs.readFileSync(file,'utf8')+(name==='./feed'?'\nexport { refresh }':''),{fileName:file,compilerOptions:{target:ts.ScriptTarget.ES2020,module:ts.ModuleKind.CommonJS,jsx:ts.JsxEmit.React}}).outputText
  Function('exports','require','Storage','Keychain','Date',js)(exp,load,storage,keychain,class extends Date{static now(){return now}})
  return exp
 }
 return {load,data,storage,advance:ms=>now+=ms}
}
for(const app of ['Now','Music']){
 test(app+' key change, inflight sharing and cleanup',async()=>{
  const jobs=[]
  const {load}=env(app,()=>{const j=deferred();jobs.push(j);return j.promise})
  const d=load('./dexClient'),a=d.dex('channels'),b=d.dex('channels')
  assert.equal(jobs.length,1)
  assert(d.setDexKey('test-new'))
  const current=d.dex('channels')
  assert.equal(jobs.length,2)
  jobs[0].resolve(ok([]))
  await Promise.all([assert.rejects(a,/连接已变更/),assert.rejects(b,/连接已变更/)])
  const same=d.dex('channels');assert.equal(jobs.length,2)
  jobs[1].resolve(ok([1]));assert.deepEqual(await same,[1]);assert.deepEqual(await current,[1])
 })
 test(app+' 429 cooldown then bad JSON and 401',async()=>{
  let count=0
  const {load,advance}=env(app,async()=>[++count,{status:429,headers:{get:()=>'120'}},{ok:true,json:async()=>{throw Error('html')}},{status:401,text:async()=>''}][count])
  const d=load('./dexClient')
  await assert.rejects(d.dex('channels'),/频繁/);advance(61000)
  await assert.rejects(d.dex('channels'),/频繁/);assert.equal(count,1)
  advance(60000);await assert.rejects(d.dex('channels'),/格式异常/)
  await assert.rejects(d.dex('channels'),/拒绝访问/)
 })
 test(app+' directory A B A: old request cannot replace current roster',async()=>{
  const jobs=[],request=()=>{const j=deferred();jobs.push(j);return j.promise}
  const {load}=env(app,null,{'./dexClient':{dexKey:()=>true,dex:request},'./channelHistory':{record(){}},'./musicData':{moreChannels:request}})
  const org=load('./org'),read=app==='Now'?load('./people').refreshChannels:load('./playback').channels
  const a=read();org.chooseOrg('Nijisanji');const b=read();org.chooseOrg('Hololive');const c=read()
  for(const i of [2,1,0]){
   const list=[{id:channel,name:'Name'+i}]
   jobs[i].resolve(app==='Now'?list:{list,more:false})
   await [a,b,c][i]
  }
  assert.equal((await read())[0].name,'Name2')
 })
}
test('Music late hot songs cannot publish into a different org',async()=>{
 const hot=deferred(),home=deferred(),calls=[]
 const {load}=env('Music',url=>url.includes('/songs/hot')?hot.promise:home.promise)
 const m=load('./musicData'),promise=m.musicHome(false,undefined,x=>calls.push(x))
 load('./org').chooseOrg('Nijisanji');hot.resolve(ok([song]));home.resolve(ok({channels:[{id:channel,name:'x'}]}))
 await assert.rejects(promise,/团体已切换/);assert.equal(calls.length,0)
})
test('Music partial failure does not renew old data',async()=>{
 const {load,data}=env('Music',async url=>ok(url.includes('/songs/hot')?[]:{channels:[{id:channel,name:'x'}]}))
 const m=load('./musicData'),id='dex_public_v3_home',prior=load('./musicModel').discovery({},[song])
 data.set(id,{value:prior,at:at-700000,format:5})
 assert.equal((await m.musicHome()).hot.length,1);assert.equal(data.get(id).at,at-700000)
})
test('Music scoped playlist eviction, corrupt page and search privacy',async()=>{
 const {load,data}=env('Music',async url=>ok(url.includes('elasticsearch')?{responses:[{hits:{hits:[]}}]}:{id:url.split('/').pop(),type:'ugp',title:'test',content:[song]}))
 load('./org').chooseOrg('Nijisanji')
 const m=load('./musicData')
 for(let i=0;i<21;i++)await m.readSequence({id:'id'+i,kind:'community',tracks:[]})
 assert.equal([...data.keys()].filter(k=>k.includes('::list_')).length,18)
 data.set('dex_public_v3_bad',{format:5,value:{},at});assert.equal(m.cache('bad'),undefined)
 await m.songSearch('not-persistent')
 assert(!JSON.stringify([...data]).includes('not-persistent'))
})
test('Now partial activity cannot overwrite complete history',async()=>{
 const {load,data}=env('Now',async()=>ok({items:[],total:20}))
 const key='vt_activity_v1_Hololive_30',old={at:at-4e6,events:[],complete:true}
 data.set(key,old)
 assert.deepEqual(await load('./activity').activity('Hololive',30),old)
 assert.deepEqual(data.get(key),old)
})
test('Music reject malformed queue, preserve original',()=>{
 const {load,data}=env('Music')
 const model=load('./musicModel'),order=load('./order')
 const q=order.start(model.playable('test',model.cuts([song])))
 order.storeQueue(q);assert.equal(order.restoreQueue().song.start,12)
 q.manual.push(null);order.storeQueue(q)
 assert.equal(order.restoreQueue(),undefined);assert.deepEqual(data.get('dex_queue_v1'),q)
})
test('Now: failed shared feed write never advances widget freshness',async()=>{
 const {load,data,storage}=env('Now',null,{
  './dexClient':{dexKey:()=> 'test',livePath:()=> 'live',dex:async()=>[{id:'0123456789A',status:'live',channel:{name:'foo'},title:'new'}]},
  './people':{directory:()=>[],refreshChannels:async()=>[]},'./notifications':{},'./data':{loadFollowed:()=>[]}
 })
 const save=storage.set
 storage.set=(k,v)=>k==='latest_streams'?false:save(k,v)
 assert.equal((await load('./feed').refresh(true))[0].title,'new')
 assert.equal(data.has('holo_updated'),false)
})
