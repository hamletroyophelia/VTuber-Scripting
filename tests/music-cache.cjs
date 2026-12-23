const ts=require('typescript'),fs=require('fs'),assert=require('node:assert/strict'),test=require('node:test')
const root=fs.existsSync('scripts/VTuber Music')?'scripts/VTuber Music':'scripts/vtuber-music'
const read=name=>fs.readFileSync(root+'/'+name,'utf8')
const db=new Map(),storage={get:k=>structuredClone(db.get(k)),set:(k,v)=>db.set(k,structuredClone(v))}
let now=Date.now()
function load(name,deps={},src=read(name)){
 const code=ts.transpileModule(src,{fileName:name,compilerOptions:{module:ts.ModuleKind.CommonJS,target:ts.ScriptTarget.ES2020,jsx:ts.JsxEmit.React}}).outputText
 const exp={}
 Function('exports','require','Storage','Date',code)(exp,k=>deps[k]||{},storage,class extends Date{static now(){return now}})
 return exp
}
test('bounded metadata survives restart, rejects invalid values and expires',()=>{
 const open=()=>load('publicCache.ts').publicCache('test',2,Number.isFinite,100)
 const c=open()
 c.put('a',1);c.put('b',2);c.put('c',3);c.put('c',null)
 assert.equal(open().get('a'),undefined)
 assert.equal(open().get('c').value,3)
 now+=100
 assert.equal(open().get('c'),undefined)
})
test('album requests coalesce and restore after restart and refresh failure',async()=>{
 const s=read('index.tsx')
 const src='import {fetch,publicCache,officialSong,release,albumRef} from "scripting";'+s.slice(s.indexOf('const profiles='),s.indexOf('const formatCount='))+s.slice(s.indexOf('async function retrieve('),s.indexOf('const dockItems='))+'\nexport {retrieve}'
 let calls=0
 const open=()=>load('index.tsx',{scripting:{...load('publicCache.ts'),officialSong:()=>true,albumRef:()=>undefined,
 release:()=>({tracks:[{name:'A'}],links:[['Spotify','https://open.spotify.com/album/test']]}),
 fetch:async()=>{if(++calls>1)throw Error('offline');return {ok:true,text:async()=>''}}}},src).retrieve
 const get=open(),song={url:'https://hololive.hololivepro.com/en/music/test/'}
 await Promise.all([get(song),get(song)])
 assert.equal((await open()(song)).tracks[0].name,'A')
 assert.equal(calls,1)
 now+=86400001
 assert.equal((await open()(song)).links[0][0],'Spotify')
 assert.equal(calls,2)
})
test('matching is cached per performance mode and artist',async()=>{
 const singer={id:'UC5CwaMl1eIgY8h02uZw7u8A',name:'Test',alias:'',photo:''}
 let calls=0
 const org=load('org.ts'),model=load('musicModel.ts',{'./org':org})
 const open=()=>load('playback.tsx',{'./publicCache':load('publicCache.ts'),'./org':org,'./musicModel':model,
 './musicData':{moreChannels:async()=>({list:[singer]}),songSearch:async(title,n,mode,channel)=>{
 calls++;return {tracks:[{id:'1',title,channel,mv:mode==='MV',start:10,video:'abcdefghijk',art:'',artist:'Test'}]}
 }}}).resolveTrack
 assert.equal((await open()('Sample','Test'))[0].mv,true)
 assert.equal((await open()('Sample','Test'))[0].mv,true)
 assert.equal(calls,1)
 assert.deepEqual(await open()('Sample','Other'),[])
 assert.equal((await open()('Sample','Test','','',true))[0].mv,false)
 assert.equal(calls,2)
})
test('drag cover to collapse, protect MV, queue and seek controls',()=>{
 const s=read('playerMotion.tsx')
 const src='import {DragGesture,useState,useMemo,useRef,useEffect,AppEvents} from "scripting";'+s.slice(s.indexOf('const motion='),s.indexOf('  const t=phase'))+'return gesture}'
 const player=load('playerMotion.tsx',{scripting:{useRef:current=>({current}),useMemo:f=>f(),useEffect:()=>{},useState:()=>[undefined,()=>{}],
 DragGesture:()=>({onChanged(f){this.change=f;return this},onEnded(f){this.end=f;return this}})}},'const setTimeout=f=>f();'+src).PlayerMotion
 function drag(y,props={}){
 let closed=false
 const g=player({trigger:{},mini:false,width:375,height:750,bottom:46,side:300,gap:8,collapse:()=>closed=true,...props})
 const translation={height:340,width:0}
 g.change({startLocation:{x:150,y},translation});g.end({translation})
 return closed
 }
 assert.ok(drag(160))
 assert.ok(!drag(160,{video:true})&&!drag(160,{queue:true})&&!drag(490))
})
test('artist first page restores by channel while offline and expires after seven days',()=>{
 const org=load('org.ts'),model=load('musicModel.ts',{'./org':org})
 const open=()=>load('musicData.ts',{'./org':org,'./musicModel':model})
 const channel='UC5CwaMl1eIgY8h02uZw7u8A'
 db.set('dex_public_v3_latest_'+channel,{format:5,at:now-3600000,value:{tracks:[{title:'Song',video:'abcdefghijk',channel,start:1}]}})
 assert.equal(open().cachedLatest(channel).tracks[0].title,'Song')
 assert.equal(open().cachedLatest('other'),undefined)
 now+=7*86400000
 assert.equal(open().cachedLatest(channel),undefined)
})
