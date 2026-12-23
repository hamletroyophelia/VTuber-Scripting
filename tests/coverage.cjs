const fs=require("node:fs"),assert=require("node:assert/strict"),test=require("node:test"),ts=require("typescript")
const root=fs.existsSync("scripts/VTuber Now")?"scripts/VTuber Now":"scripts/vtuber-now"
const saved=new Map(),Storage={get:k=>saved.get(k),set:(k,v)=>{saved.set(k,JSON.parse(JSON.stringify(v)));return true}}
let html=""
function load(file){
 const js=ts.transpileModule(fs.readFileSync(root+"/"+file,"utf8"),{fileName:file,compilerOptions:{module:ts.ModuleKind.CommonJS,target:ts.ScriptTarget.ES2022,jsx:ts.JsxEmit.React}}).outputText
 const out={}
 new Function("exports","require","Storage",js)(out,()=>({fetch:async()=>({ok:true,text:async()=>html})}),Storage)
 return out
}
const {standings,timeline,racePlan}=load("ranking.tsx")
const id="UC5CwaMl1eIgY8h02uZw7u8A",dates=Array.from({length:30},(_,i)=>"2025/01/"+String(i+1).padStart(2,"0")),day=86400000,end=Date.parse("2025-01-30")/day
function sample(total="129",delta="−1"){
 const rows=[["登録者数","20"],["　30日増減","0"],["本数","400"],["30日増減","12"],["再生数",total],["30日増減",delta]]
 return '<link rel="canonical" href="https://digitalcreators.jp/channel/'+id+'/"><table class="static-data-table">'+rows.map(([a,b])=>'<tr><td>'+a+'</td><td>'+b+'</td></tr>').join("")+'</table>var D='+JSON.stringify(dates)+';var U='+JSON.stringify(dates.map(()=>20))+';var V='+JSON.stringify(dates.map((_,i)=>100+i))
}
test("monthly report survives daily updates and restart, no synthetic dates",async()=>{
 const h=load("channelHistory.ts")
 html=sample()
 assert.equal(await h.backfill(id),true)
 h.record([{id,view_count:135}],end*day)
 h.flushHistory()
 const restored=load("channelHistory.ts")
 assert.equal(restored.monthly(id,1).get(end)[1],0)
 const points=restored.points(id,2)
 assert.equal(points.length,30)
 const data=timeline([{id,points,monthly:restored.monthly(id,2)}])
 assert.equal(standings(data,end,true,30)[0].score,-1)
 assert.equal(standings(data,end,true,7)[0].score,13)
 assert.equal(standings(data,end-1,true,30).length,0)
 assert.equal(standings(data,end-1,false,30).length,1)
 assert.equal(racePlan(data,[end-1,end],true).max,1)
})
test("ignore wrong channel, mismatched totals and missing deltas",()=>{
 const h=load("channelHistory.ts")
 assert.deepEqual(h.parseHistory(sample(),id.replace("5","6")),[])
 for(const page of [sample("130"),sample("129","—"),sample("129","")])assert.equal(h.parseHistory(page,id).at(-1)[3]?.views,undefined)
})
test("autoplay skips sparse dates on both ends, manual navigation keeps them",()=>{
 const data=timeline(Array.from({length:144},(_,i)=>({id:String(i),points:i?[[2,1],[32,6]]:[[1,1],[31,3],[3,1],[33,2]]})))
 assert.deepEqual(racePlan(data,[31,32,33],true),{days:[32],max:5})
 assert.equal(standings(data,31,true).length,1)
})
if(process.env.CHECK_REAL)test("five channel pages",()=>{
 const h=load("channelHistory.ts")
 const expected={UC5C:31962933,UC1D:23956321,UCp6:3815709,UCDq:4710151,UCl_:0}
 const entries=fs.readdirSync(__dirname).filter(f=>f.endsWith(".html")).map(f=>{
 const id=f.split(".")[0],rows=h.parseHistory(fs.readFileSync(__dirname+"/"+f,"utf8"),id),last=rows.at(-1)
 console.log(id,rows.length,last)
 return {id,points:rows.map(r=>[r[0],r[2]]),monthly:new Map([[last[0],last[3]?.views]])}
 })
 const result=standings(timeline(entries),Date.parse("2026-12-23")/day,true)
 assert.equal(result.length,5)
 for(const r of result)assert.equal(r.score,expected[r.e.id.slice(0,4)])
})
