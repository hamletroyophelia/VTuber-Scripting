const fs=require('node:fs'),test=require('node:test'),assert=require('node:assert/strict'),ts=require('typescript')
function read(kind,file){
 const dir=fs.existsSync('scripts/VTuber '+kind)?'scripts/VTuber '+kind:'scripts/vtuber-'+kind.toLowerCase()
 return fs.readFileSync(dir+'/'+file+'.tsx','utf8')
}
function build(src,api,storage={},image={}){
 const exp={}
 const js=ts.transpileModule(src,{fileName:'test.tsx',compilerOptions:{target:ts.ScriptTarget.ES2020,module:ts.ModuleKind.CommonJS,jsx:ts.JsxEmit.React}}).outputText
 Function('exports','require','Storage','UIImage',js)(exp,()=>api,storage,image)
 return exp
}
for(const kind of ['Music','Now'])test(kind+' prioritizes active artwork, reuses decoded images and evicts by pixel cost',async()=>{
 let decodes=0
 const disk=new Map(),order=[]
 const storage={keys:()=>[],getData:k=>disk.get(k),setData:(k,v)=>disk.set(k,v),remove:k=>disk.delete(k)}
 const {picture}=build(read(kind,'picture'),{fetch:async url=>{
  order.push(url.at(-1))
  return {ok:true,headers:{get:k=>k==='content-type'?'image/jpeg':'500'},data:async()=>({length:500})}
 }},storage,{fromData:()=>({width:1024,height:1024,scale:1,n:++decodes})})
 const get=(n,priority=false)=>picture('https://i.ytimg.com/vi/abcdefghijk/mqdefault.jpg?v='+n,()=>{},()=>true,priority)
 await Promise.all([get(0),get(1),get(2),get(3),get(4),get(4,true)])
 assert.equal(order.join(''),'01243')
 const a=await get(3)
 assert.equal(await get(3),a)
 assert.equal(decodes,5)
 await get(0)
 assert.equal(decodes,6)
 assert.equal(order.length,5)
})
test('Music cover raises queue, header returns, list and MV gestures stay local',()=>{
 const s=read('Music','playerMotion')
 const {PlayerMotion}=build('const setTimeout=f=>f();'+s.slice(0,s.indexOf('  const t=phase'))+'return gesture}',{
 useState:()=>[undefined,()=>{}],useRef:current=>({current}),useEffect:()=>{},useMemo:f=>f(),
 DragGesture:()=>({onChanged(f){this.change=f;return this},onEnded(f){this.end=f;return this}})})
 const events=[]
 function pan(y,height,queue=false,video=false,width=0){
  const g=PlayerMotion({trigger:{},mini:false,width:375,height:780,bottom:55,side:340,gap:8,queue,video,
   showQueue:v=>events.push(v),collapse:()=>events.push('collapse')})
  const event={startLocation:{x:120,y},translation:{height,width}}
  g.change(event);g.end(event)
 }
 pan(170,-95);pan(170,150,true);pan(30,98,true);pan(170,-95,false,true)
 pan(160,-38);pan(180,-100,false,false,130);pan(450,-100);pan(170,350)
 assert.deepEqual(events,[true,false,'collapse'])
})
