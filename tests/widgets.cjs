const fs=require('fs'),ts=require('typescript'),test=require('node:test'),assert=require('node:assert/strict')
const now=Date.now()
const streams=Array.from('ABCDEFG', (talent,i)=>({talent,avatar:'https://yt3.ggpht.com/'+talent,id:talent.repeat(11),isLive:i<2,start:now+(i+1)*60000,time:'21:30',title:'Latest '+talent}))
const songs=streams.map((s,i)=>({video:'one_video01',start:i*12,title:'Track '+i,artist:s.talent,mv:false,unknownMode:i===0}))
const types=['systemSmall','systemMedium','systemLarge','accessoryRectangular','accessoryCircular','accessoryInline']
for(const k of ['Now','Music']){
 const prefix='scripts/VTuber '+k
 const path=fs.existsSync(prefix)?prefix:prefix.toLowerCase().replace(' ','-')
 const compile=file=>ts.transpileModule(fs.readFileSync(path+'/'+file,'utf8'),{fileName:file,compilerOptions:{module:ts.ModuleKind.CommonJS,target:ts.ScriptTarget.ES2022,jsx:ts.JsxEmit.React}}).outputText
 const code=compile('widget.tsx'),model={}
 if(k==='Music')Function('exports','require',compile('musicModel.ts'))(model,()=>({}))
 async function run(family,store,clear=false,dark=false,picture=async()=>null,widgetReader){
   const nodes=[],output=[]
   const react={createElement:(tag,props,...kids)=>{
    if(typeof tag==='function')return tag(props)
    const node={tag,props:props||{},kids};nodes.push(node);return node
   }}
   const Widget={family,displaySize:{height:150},isBlurMode:clear,present:(v,o)=>output.push([v,o])}
   const bindings={'./picture':{picture,widgetReader},scripting:{Widget,Link:'Link',Script:{createRunURLScheme:(name,q)=>q||'app'},useColorScheme:()=>dark?'dark':'light'},
    './org':{orgKey:v=>v,getOrg:()=> 'Hololive',orgLabel:o=>o},'./data':{loadFollowed:()=>['B'],matchFollowed:v=>v},
    './feed':{updateWidgetFeed:async()=>{}},'./musicModel':model}
   Function('exports','require','React','Storage',code)({},k=>bindings[k],react,{get:k=>store[k]})
   await new Promise(done=>setImmediate(done))
   assert.equal(output.length,1)
   return {nodes,root:output[0][0],links:nodes.filter(x=>x.tag==='Link').map(x=>x.props.url),mode:output[0][1].policy}
 }
 const data={latest_streams:streams,holo_updated:now,dex_history_v1:songs}
 for(const family of types)test(k+' '+family+' links and empty state',async()=>{
   const {root,links,mode}=await run(family,data)
   assert.equal(mode,k==='Now'?'after':'atEnd')
   assert.equal(links.length,family==='systemMedium'?(k==='Now'?2:5):family==='systemLarge'?5:0)
   const first=root.props.widgetURL
   if(k==='Now')assert.equal(first.widgetStream,streams[1].id)
   else assert.equal(first.widgetSong,songs[0].video+'@0')
   links.forEach((v,i)=>assert.equal(k==='Now'?v.widgetStream:v.widgetSong,k==='Now'?streams[[1,0,2,3,4][i]].id:'one_video01@'+i*12))
   const empty=await run(family,{})
   assert.equal(empty.root.props.widgetURL,'app')
   assert.equal(empty.links.length,0)
 })
 test(k+' desktop insets and resolved pictures',async()=>{
   const hit={width:80,height:80}
   const r=await run('systemMedium',data,false,false,async()=>hit)
   assert.ok(r.root.props.padding>=12)
   assert.equal(r.nodes.filter(n=>n.props.image===hit).length,k==="Now"?2:5)
   assert.ok(!r.nodes.some(n=>n.props.imageUrl))
   const offline=await run('systemSmall',data,false,false,async()=>{throw Error('offline')})
   assert.ok(offline.nodes.some(n=>n.props.systemName))
   let count=0
   await run('accessoryCircular',data,false,false,async()=>{count++;return hit})
   assert.equal(count,0)
 })
 test(k+' image handoff from app to offline extension',async()=>{
   const shared=new Map()
   const image={width:120,height:120,preparingThumbnail(){return this},toJPEGData:()=>({length:6,toBase64String:()=> 'sample'})}
   function processView(){
     const lib={},local=new Map()
     const storage={keys:()=>[],get:(id,opts)=>(opts?.shared?shared:local).get(id),set:(id,v,opts)=>(opts?.shared?shared:local).set(id,v),setData:()=>{}}
     const fetch=async()=>({ok:true,headers:{get:key=>key==='content-type'?'image/jpeg':'6'},data:async()=>({length:6})})
     Function('exports','require','Storage','UIImage',compile('picture.tsx'))(lib,()=>({fetch}),storage,{fromData:()=>image,fromBase64String:b=>b==='sample'?image:null})
     return lib
   }
   const app=processView(),urls=k==='Now'?streams.map(v=>v.avatar):['https://i.ytimg.com/vi/one_video01/mqdefault.jpg']
   assert.equal(await app.warmWidget(urls,()=>true),true)
   const ext=processView()
   assert.equal(ext.widgetReader()('https://yt3.ggpht.com/unknown'),null)
   let downloads=0
   const out=await run('systemLarge',data,false,false,async()=>{downloads++;return null},ext.widgetReader)
   assert.equal(downloads,0)
   assert.equal(out.nodes.filter(n=>n.props.image===image).length,5)
 })
 test(k+' transparent background and dark palette',async()=>{
   assert.equal((await run('systemMedium',data,true)).root.props.widgetBackground,undefined)
   assert.notDeepEqual((await run('systemSmall',data,false,true)).root.props.widgetBackground,(await run('systemSmall',data)).root.props.widgetBackground)
 })
 test(k+' stale live or history fallback',async()=>{
   const r=await run('systemSmall',{...data,holo_updated:now-31*60000,dex_history_v1:[],dex_stars_v1:songs})
   if(k==='Now')assert.equal(r.root.props.widgetURL.widgetStream,streams[2].id)
   else {assert.equal(r.root.props.widgetURL.source,'stars');assert.ok(JSON.stringify(r.root).includes('歌曲'))}
 })
}
