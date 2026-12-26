const fs=require('node:fs'),test=require('node:test'),assert=require('node:assert/strict'),ts=require('typescript')
function read(kind,file){
 const dir=fs.existsSync('scripts/VTuber '+kind)?'scripts/VTuber '+kind:'scripts/vtuber-'+kind.toLowerCase()
 return fs.readFileSync(dir+'/'+file+'.tsx','utf8')
}
for(const kind of ['Now','Music'])test(kind+' displays a preview before HD, reuses HD and skips abandoned upgrades',async()=>{
 const api={},disk=new Map(),requests=[],clock=[]
 const storage={keys:()=>[],getData:k=>disk.get(k),setData:(k,v)=>disk.set(k,v),remove:k=>disk.delete(k)}
 const fetch=async url=>{
  requests.push(url)
  return {ok:true,headers:{get:k=>k==='content-type'?'image/jpeg':'500'},data:async()=>({length:500,url})}
 }
 const js=ts.transpileModule(read(kind,'picture'),{fileName:'picture.tsx',compilerOptions:{target:ts.ScriptTarget.ES2020,module:ts.ModuleKind.CommonJS,jsx:ts.JsxEmit.React}}).outputText
 Function('exports','require','Storage','UIImage','setTimeout',js)(api,()=>({fetch}),storage,{fromData:d=>({width:300,height:180,url:d.url})},fn=>clock.push(fn))
 const small='https://i.ytimg.com/vi/abcdefghijk/mqdefault.jpg',hd=small.replace('mq','maxres')
 let active=true
 const get=(url,upgrade)=>api.picture(url,()=>{},()=>active,!upgrade,upgrade)
 const warm=api.warmWidget([small],()=>false)
 const full=get(hd,true)
 const skipped=get(hd+'?v=2',true)
 const preview=await get(small,false)
 assert.equal(preview.url,small)
 assert.deepEqual(requests,[small])
 clock[0]();clock[1]()
 assert.equal(await warm,false)
 assert.equal((await full).url,hd)
 assert.equal((await get(hd,true)).url,hd)
 active=false
 clock[2]()
 assert.equal(await skipped,null)
 assert.deepEqual(requests,[small,hd])
})
