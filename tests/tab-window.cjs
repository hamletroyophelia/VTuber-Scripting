const fs=require('node:fs'),ts=require('typescript'),test=require('node:test'),assert=require('node:assert/strict')
function folder(kind){
 const local='scripts/VTuber '+kind
 return fs.existsSync(local)?local:local.toLowerCase().replace(' ','-')
}
function compile(source){
 return ts.transpileModule(source,{fileName:'view.tsx',compilerOptions:{target:ts.ScriptTarget.ES2022,jsx:ts.JsxEmit.React,jsxFactory:'element'}}).outputText
}
for(const [kind,member,name,batch] of [['Now',false,'FeedGrid',5],['Now',true,'FeedGrid',16],['Music',false,'TrackRows',16]]){
 test(kind+' builds '+batch+' rows at entry and scrolls through the full list',()=>{
  const src=fs.readFileSync(folder(kind)+'/index.tsx','utf8')
  const start=src.indexOf('function '+name+'<')
  assert.ok(start>=0)
  const code=compile(src.slice(start,src.indexOf('\n}',start)+2))
  let limit
  const useState=n=>[limit??=n,fn=>limit=fn(limit)]
  const device={isMac:false}
  const render=Function('Device','useState','LazyVGrid','LazyVStack','element',code+';return '+name)(device,useState,'grid','stack',(t,p,rows)=>rows)
  const items=Array.from({length:337},(_,i)=>i)
  const draw=()=>render({member,items,render:(id,appear)=>({id,appear})})
  let rows=draw()
  assert.equal(rows.length,batch)
  while(rows.length<items.length){
    const remaining=rows.length
    const next=rows.find(r=>r.appear).appear
    next();next()
    rows=draw()
    assert.equal(rows.length,Math.min(remaining+batch,items.length))
  }
  assert.deepEqual(rows.map(r=>r.id),items)
  assert.ok(rows.every(r=>!r.appear))
  limit=undefined
  device.isMac=true
  assert.equal(draw().length,items.length)
 })
}
test('Now matches unique names without conflating duplicate aliases',()=>{
 const src=fs.readFileSync(folder('Now')+'/people.ts','utf8')
 const code=compile(src.slice(src.indexOf('const canon='),src.indexOf('export function preferred')).replace('export function findChannel','function findChannel'))
 const lookup=Function(code+';return findChannel')()
 const a={id:'one',name:'A',english_name:'Same'},b={id:'two',name:'B',english_name:'Same'}
 const list=[a,b]
 assert.equal(lookup('Same',list),undefined)
 assert.equal(lookup('Ｂ',list),b)
 assert.equal(lookup('one',list),a)
 assert.equal(lookup('Same',[b]),b)
})
test('Music prefetch survives tab switches, joins in-flight requests and retries failures',async()=>{
 const src=fs.readFileSync(folder('Music')+'/index.tsx','utf8')
 const code=compile(src.slice(src.indexOf('let rosterRequest:'),src.indexOf('const formatCount=')))
 const saved=[],roster=()=>['A']
 let calls=0
 const get=async()=>{if(++calls===1)throw Error('offline');return 'roster'}
 const load=Function('get','rosterURL','roster','Storage','key',code+';return fetchDirectory')(get,'url',roster,{set:(key,v)=>saved.push(v)},s=>s)
 await assert.rejects(load(),/offline/)
 const a=load(),b=load()
 assert.equal(a,b)
 const result=await a
 assert.equal(calls,2)
 assert.deepEqual(saved,[result])
})
