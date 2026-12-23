const ts=require('typescript'),fs=require('fs'),assert=require('node:assert/strict'),test=require('node:test')
const root=fs.existsSync('scripts/VTuber Now')?'scripts/VTuber Now':'scripts/vtuber-now'
const state=new Map(),disk=new Map()
let now=Date.now(),calls=0,offline=false
const url='https://i.ytimg.com/vi/abcdefghijk/mqdefault.jpg'
const storage={get:k=>structuredClone(state.get(k)),set:(k,v)=>state.set(k,structuredClone(v)),
 keys:()=>[...disk.keys()],getData:k=>disk.get(k),setData:(k,v)=>disk.set(k,v),remove:k=>disk.delete(k)}
const ops={fetch:async()=>{calls++;if(offline)throw Error('offline');return {ok:true,headers:{get:k=>k==='content-type'?'image/jpeg':'500'},data:async()=>({length:500}),json:async()=>({title:'saved',author_url:'https://www.youtube.com/@test'})}}}
function load(name,api={},deps={}){
 const code=ts.transpileModule(fs.readFileSync(root+'/'+name,'utf8'),{fileName:name,compilerOptions:{module:ts.ModuleKind.CommonJS,target:ts.ScriptTarget.ES2020,jsx:ts.JsxEmit.React}}).outputText
 const exp={},env={exports:exp,require:key=>key==='scripting'?{...ops,createContext:()=>({}),...api}:deps[key]||{},Storage:storage,UIImage:{fromData:d=>d},Date:class extends Date{static now(){return now}},setTimeout:f=>f(),Device:{isMac:false},Animation:{spring:x=>x,linear:x=>x},React:{createElement:(type,props,...children)=>({type,props,children})}}
 Function(...Object.keys(env),code)(...Object.values(env))
 return exp
}
test('drag follows finger, short pull resets, flick opens, horizontal drag ignored',()=>{
 let idx=0,slots=[],compact=false,closed=false
 const api={VStack:'v',useRef:v=>slots[idx++]??={current:v},useState:v=>{const i=idx++;return [slots[i],v=>slots[i]=v]},useEffect(){},useMemo:f=>f(),DragGesture:()=>({onChanged(f){this.change=f;return this},onEnded(f){this.end=f;return this}})}
 const {VideoWindow}=load('videoWindow.tsx',api)
 const render=()=>{idx=0;return VideoWindow({height:800,width:395,compactHeight:322,compact,resize:v=>compact=v,close:()=>closed=true})}
 const gesture=()=>render().children[0].props.simultaneousGesture
 const pan=(dy,vy=0,dx=0)=>({translation:{height:dy,width:dx},startLocation:{x:54,y:144},velocity:{height:vy}})
 const offset=()=>render().props.offset.y
 const g=gesture()
 for(const y of [14,30,63,74]){g.change(pan(y));assert.equal(offset(),y)}
 g.end(pan(74));assert.equal(offset(),0)
 g.change(pan(35,0,80));g.end(pan(230));assert.equal(offset(),0)
 g.change(pan(210));g.end(pan(210));assert.equal(offset(),478)
 const up=gesture()
 up.change(pan(-45));assert.equal(offset(),433)
 up.end(pan(-45,-1200));assert.equal(offset(),0)
 assert.equal(closed,false)
 assert.equal(render().children[1].props.simultaneousGesture,undefined)
})
test('artwork merges reads, survives restart and offline refresh, recovers missing file',async()=>{
 calls=0;offline=false
 const picture=load('picture.tsx').picture
 const get=f=>f(url,()=>{},()=>true)
 const [a,b]=await Promise.all([get(picture),get(picture)])
 assert.ok(a);assert.equal(a,b);assert.equal(calls,1)
 assert.equal(await get(load('picture.tsx').picture),a);assert.equal(calls,1)
 now+=86400001;offline=true
 assert.equal(await get(load('picture.tsx').picture),a)
 offline=false;disk.clear()
 assert.notEqual(await get(picture),a);assert.equal(calls,3)
})
test('artwork bounded by file count and concurrent requests',async()=>{
 let active=0,peak=0
 const picture=load('picture.tsx',{fetch:async()=>{
   active++;peak=Math.max(peak,active)
   await new Promise(resolve=>setImmediate(resolve))
   active--;return ops.fetch()
 }}).picture
 for(let i=0;i<252;i+=6)await Promise.all(Array.from({length:6},(_,j)=>picture(url+'?v='+(i+j),()=>{},()=>true)))
 assert.equal(disk.size,240)
 assert.equal(peak,3)
})
test('byte limit and expired entries',async()=>{
 disk.clear()
 const picture=load('picture.tsx',{fetch:async()=>({...await ops.fetch(),data:async()=>({length:3*1024*1024})})}).picture
 for(let i=0;i<10;i++)await picture(url+'?v='+i,()=>{},()=>true)
 assert.equal(disk.size,8)
 now+=15*86400000
 await load('picture.tsx').picture(url,()=>{},()=>true)
 assert.equal(disk.size,1)
})
test('metadata merges repeated lookups and survives a cold launch',async()=>{
 calls=0
 const id='abcdefghijk',feed=load('feed.ts')
 await Promise.all([feed.videoInfo(id),feed.videoInfo(id)])
 assert.equal((await load('feed.ts').videoInfo(id)).title,'saved');assert.equal(calls,1)
})
test('clip links persist, live rows excluded, creator channel and timestamp retained',async()=>{
 const item={id:'12345678901',clip:true}
 const row={id:'abcdefghijk',title:'source',author:'A',clip:false,seconds:80,channel:'UC5CwaMl1eIgY8h02uZw7u8A'}
 const deps={'./dexClient':{dex:async()=>({})},'./relations':{holodexLinks:()=>[row]}}
 await load('player.tsx',{},deps).readRelations(item)
 assert.deepEqual(load('player.tsx').cachedRelations(item).rows,[row])
 row.kind='stream'
 await load('player.tsx',{},deps).readRelations(item,true)
 assert.equal(load('player.tsx').cachedRelations(item),undefined)
})
