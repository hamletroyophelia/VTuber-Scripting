const test = require('node:test')
const assert = require('node:assert/strict')
const fs = require('node:fs')
const ts = require('typescript')
for (const kind of ['Now','Music']) {
  const local = 'scripts/VTuber '+kind
  const folder = fs.existsSync(local) ? local : 'scripts/vtuber-'+kind.toLowerCase()
  const api = {}
  const code = ts.transpileModule(fs.readFileSync(folder+'/desktop.tsx','utf8'),{
    fileName:'desktop.tsx',
    compilerOptions:{module:ts.ModuleKind.CommonJS,target:ts.ScriptTarget.ES2022,jsx:ts.JsxEmit.React,jsxFactory:'element'}
  }).outputText
  const element = (name,props,...children)=>({name,props,children})
  const ui = new Proxy({useColorScheme:()=>'light',useState:x=>[x,()=>{}]}, {get:(o,k)=>o[k]||k})
  Function('exports','require','element',code)(api,()=>ui,element)
  test(kind+' sidebar respects platform and reserves detail width',()=>{
    assert.equal(api.sidebarWidth(false,1300),0)
    assert.deepEqual([1060,410,799,800,1060].map(w=>api.sidebarWidth(true,w)),[224,0,0,190,224])
    for(let w=800;w<=1600;w++)assert.ok(w-api.sidebarWidth(true,w)>=610)
  })
  test(kind+' sidebar shortcuts and click targets',()=>{
    const hits=[]
    const items=Array.from({length:kind==='Music'?4:3},(_,i)=>({name:String(i),icon:'house',active:i===0,action:()=>hits.push(i)}))
    const tree=api.DesktopSidebar({width:224,music:kind==='Music',main:items,section:'More',more:[{name:'More',action:()=>hits.push(9)}]})
    const buttons=[]
    function walk(v){
      if(Array.isArray(v))v.forEach(walk)
      else if(v?.name==='Button')buttons.push(v.props)
      else if(v?.children)walk(v.children)
    }
    walk(tree)
    assert.deepEqual(buttons.map(x=>x.keyboardShortcut),[...items.map((_,i)=>({key:String(i+1),modifiers:['command']})),undefined])
    buttons.forEach(b=>b.action())
    assert.deepEqual(hits,[...items.map((_,i)=>i),9])
  })
}
