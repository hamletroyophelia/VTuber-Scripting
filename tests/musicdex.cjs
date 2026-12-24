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
const cut={id:'a',video:'abcdefghijk',title:'Ａ+  song',artist:'Singer',original:'Original',mv:false,art:'wrong',start:42,end:120}
const related=(...rows)=>model.relatedPerformances(cut,rows.map(item=>({...cut,...item})))
test('Song page excludes current and duplicate cuts but keeps a reprise',()=>{
 const hits=related({id:"b"},{start:80,title:"A+ song"},{start:80,id:"other"})
 assert.deepEqual(hits.map(t=>t.start),[80])
 assert.equal(hits[0].art,model.still(cut.video))
})
test('Song suggestions reject loose titles and conflicting credits',()=>{
 assert.deepEqual(related({start:50,title:"A song"},{start:60,original:"different"},{start:70,title:"a+ song II"}),[])
 assert.equal(related({start:80,original:""},{start:90,original:"ORIGINAL"}).length,2)
})
test('Song route uses cut identity, both menus and existing player return path',()=>{
 const ui=read('musicUI.tsx')
 assert.equal(ui.match(/title="歌曲详情".*kind:"song"/g)?.length,2)
 assert.match(ui,/case "song":return "song:"\+idOf\(page.track\)/)
 assert.match(ui,/v.kind==="song"\)\&\&playing/)
 const view=ui.slice(ui.indexOf('function SongPage'),ui.indexOf('function Detail('))
 assert.match(view,/mediaTarget\(t.video,t.start,t.end\)/)
 assert.match(view,/a.push\(sourceSet\(t\)\)/)
 assert.doesNotMatch(view,/a.play\(|a.add\(/)
})
