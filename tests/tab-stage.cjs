const fs=require('node:fs'),ts=require('typescript'),test=require('node:test'),assert=require('node:assert/strict')
function folder(kind){
 const local='scripts/VTuber '+kind
 return fs.existsSync(local)?local:local.toLowerCase().replace(' ','-')
}
function compile(source){
 return ts.transpileModule(source,{fileName:'view.tsx',compilerOptions:{target:ts.ScriptTarget.ES2022,jsx:ts.JsxEmit.React,jsxFactory:'element'}}).outputText
}
for(const kind of ['Now','Music']) test(kind+' keeps tab slots stable and commits only the last tap',()=>{
 const src=fs.readFileSync(folder(kind)+'/glassDock.tsx','utf8')
 const body=compile(src.slice(src.indexOf('const timing='),src.indexOf('// Drag the stationary')).replace('export function','function'))
 const refs=[],timers=new Set()
 let i=0,effects=[]
 const mock={
  useRef:value=>refs[i++]??={current:value},useState:value=>{
   const slot=mock.useRef(value)
   return [slot.current,v=>slot.current=v]
  },useEffect:fn=>effects.push(fn),
  setTimeout:fn=>{timers.add(fn);return fn},clearTimeout:fn=>timers.delete(fn),
  Device:{isMac:false},Animation:{easeOut:x=>x},ZStack:'stack',RoundedRectangle:'fill',
  element:(tag,props,...kids)=>({props,kids})
 }
 const {TabStage,useDockSelection}=Function(...Object.keys(mock),body+';return {TabStage,useDockSelection} ')(...Object.values(mock))
 const count=kind==='Now'?3:4,last=count-1,home={}
 function render(tab,page){
  i=0
  effects=[]
  const rows=TabStage({tab,count,width:390,page}).kids[0]
  effects.forEach(fn=>fn())
  return rows
 }
 const before=render(0,home),mounted=render(last,{})
 assert.equal(mounted[last].kids[0].props.offset.x,390)
 assert.equal(mounted[0].props.allowsHitTesting,false)
 for(const fn of timers)fn()
 timers.clear()
 const after=render(last,{})
 assert.deepEqual(before.map(x=>x.props.key),after.map(x=>x.props.key))
 assert.equal(after[0].kids[0].kids[1],home)
 for(const [n,row] of after.entries()){
  assert.equal(row.props.allowsHitTesting,n===last)
  assert.equal(row.props.opacity,n===0||n===last?1:0)
  assert.deepEqual(row.kids[0].props.offset,{x:n===last?0:-390,y:0})
 }
 const calls=[],{choose}=useDockSelection(0,n=>calls.push(n))
 choose(1);choose(0)
 assert.equal(timers.size,0)
 choose(1);choose(last)
 assert.deepEqual(calls,[])
 for(const fn of timers)fn()
 assert.deepEqual(calls,[last])
})
