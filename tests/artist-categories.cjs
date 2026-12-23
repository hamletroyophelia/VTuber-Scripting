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
const org={getOrg:()=>"Hololive",orgs:["Hololive"],orgKey:s=>s}
const model=load("musicModel.ts",{"./org":org})
const singer={name:"Hoshimachi Suisei",alias:"星街すいせい",id:"UC5CwaMl1eIgY8h02uZw7u8A"}
const source=(n,original_artist="星街すいせい",is_mv=true)=>({id:String(n),name:"song "+n,original_artist,is_mv,channel_id:singer.id,video_id:"abcdefghijk",start:10*n,end:10*n+9})
test("credits, explicit covers, stream cuts and missing metadata",()=>{
 const rows=model.cuts([source(1),source(2,"Hoshimachi Suisei"),source(3,"Kanaria"),{...source(4),name:"GHOST / 歌ってみた"},source(5,"",false),source(6,""),{...source(7),is_mv:null}])
 assert.deepEqual(rows.map(t=>model.artistKind(t,singer)),["原创曲","原创曲","翻唱","翻唱","歌回",undefined,undefined])
 assert.deepEqual(model.artistKinds,["原创曲","翻唱","歌回","全部"])
})
test("parallel MV categories share one request, karaoke stays separate",async()=>{
 const requests=[]
 const data=load("musicData.ts",{"./org":org,"./musicModel":model,"./dexClient":{dex:async(path,{body})=>{
 const filter=JSON.parse(body.trim().split("\n")[1]).query.bool.filter
 requests.push(filter)
 return {responses:[{hits:{hits:[{_source:source(1)},{_source:{...source(2),channel_id:"other"}}],total:2}}]}
 }}})
 const get=k=>data.artistPage(singer,k,{offset:0})
 const [a,b]=await Promise.all([get("原创曲"),get("翻唱")])
 assert.equal(a,b);assert.equal(a.tracks.length,1)
 await get("歌回");await get("翻唱")
 assert.deepEqual(requests.map(f=>f[0].term.is_mv),[true,false])
 assert.equal(requests[0][1].term.channel_id,singer.id)
})
test("sparse covers, previous/next, exact performance and cancellation",async()=>{
 const src=read("musicUI.tsx"),block=src.slice(src.indexOf("const artistPageSize="),src.indexOf("function ArtistTracks("))
 const js=ts.transpile(block,{target:ts.ScriptTarget.ES2022,jsx:ts.JsxEmit.React})
 let i=0,state=[],effect,requests=[],picked,release
 const React={createElement:(type,props,...children)=>({type,props,children:children.flat()})}
 const api={...model,React,useRef:v=>state[i++]??={current:v},useEffect:f=>effect=f,useState:v=>{
 const n=i++;if(!(n in state))state[n]=v;return [state[n],v=>state[n]=typeof v==="function"?v(state[n]):v]
 },idOf:t=>t.id,warning:String,artistPage:async(s,k,c)=>{
 requests.push(c.offset)
 if(release)await new Promise(r=>release=r)
 return {tracks:model.cuts(c.offset?[2,3,4,5].map(n=>source(n,"Other")):[source(1)]),more:!c.offset,next:{offset:1}}
 }}
 for(const k of "Row VStack HStack Text Button Spacer Image Divider ProgressView Trouble".split(" "))api[k]=k
 const view=Function(...Object.keys(api),js+";return ArtistRows")(...Object.values(api))
 const render=()=>{i=0;return view({singer,kind:"翻唱",a:{pick:t=>picked=t}})}
 const flush=()=>new Promise(r=>setImmediate(r))
 const list=n=>n?.type?[n,...n.children.flatMap(list)]:[]
 const tap=label=>list(render()).find(n=>n.props?.accessibilityLabel===label).props.action()
 const rows=()=>list(render()).filter(n=>n.type==="Row")
 render();effect();await flush()
 assert.deepEqual(requests,[0,1]);assert.equal(rows().length,3)
 tap("下一页");render();effect();await flush()
 assert.equal(rows().length,1);rows()[0].props.tap()
 assert.equal(picked.start,50);assert.equal(picked.end,59)
 tap("上一页");render();effect();await flush()
 assert.equal(rows()[0].props.t.start,20);assert.equal(requests.length,2)
 state=[];release=true;render();const cancel=effect();cancel();release();await flush()
 assert.equal(rows().length,0)
})
