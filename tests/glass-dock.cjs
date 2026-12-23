const ts=require("typescript"),fs=require("fs"),assert=require("node:assert/strict"),test=require("node:test")
const local=fs.existsSync("scripts/VTuber Now")
for(const kind of ["Now","Music"])test(kind+" dock gesture",()=>{
 const source=fs.readFileSync((local?"scripts/VTuber "+kind:"scripts/vtuber-"+kind.toLowerCase())+"/glassDock.tsx","utf8")
 const hook=ts.transpile(source.slice(source.indexOf("export function usePillDrag"),source.indexOf("const native")).replace('export function','function'),{target:ts.ScriptTarget.ES2020})
 const count=kind==="Now"?3:4
 for(const width of [296,351,366,480]){
 const cell=(width-8)/count
 const geometry=ts.transpile(source.slice(source.indexOf('const optics='),source.indexOf('export function GlassDock')).replace('export function','function'),{target:ts.ScriptTarget.ES2020})
 const frame=Function(geometry+';return lensFrame')()
 for(const compact of [false,true]){
  for(let i=0;i<count;i++){
   const f=frame(width,count,compact,i,false)
   assert.ok(Math.abs(f.center+width/2-(4+cell*(i+.5)))<1e-6)
   assert.ok(f.w<=cell&&f.h<f.height)
  }
  for(let n=-10;n<=count*25;n++){
   const f=frame(width,count,compact,n/25,true)
   assert.ok(Math.abs(f.center)+f.w/2<=width/2-4+1e-6)
   assert.ok(f.h>0&&f.h<f.height)
  }
 }
 const events=[],positions=[]
 let scene
 const drag=Function("move","select","count","cell","listen",`
 const useRef=current=>({current}),useEffect=f=>f(),useState=()=>[undefined,move],useMemo=f=>f()
 const Animation={spring:v=>v},AppEvents={scenePhase:{addListener:listen}}
 const DragGesture=()=>({onChanged(f){this.move=f;return this},onEnded(f){this.end=f;return this}})
 ${hook}
 return usePillDrag(0,count,cell,select,true).gesture`)(p=>positions.push(p),i=>events.push(i),count,cell,f=>scene=f)
 const pan=(x,y=0)=>({translation:{width:x,height:y}})
 drag.move(pan(1,20));drag.end(pan(1,25));assert.equal(positions.length,0)
 drag.move(pan(width));drag.move(pan(width+20));assert.deepEqual(positions,[cell*(count-1)])
 drag.move(pan(cell));assert.equal(events.length,0);drag.end(pan(cell));assert.deepEqual(events,[1])
 drag.move(pan(width));scene("inactive");drag.end(pan(width));assert.deepEqual(events,[1])
 drag.move(pan(width));drag.end(pan(width,99));assert.deepEqual(events,[1])
 drag.move(pan(width));drag.end(pan(width));assert.deepEqual(events,[1,count-1])
 }
})
