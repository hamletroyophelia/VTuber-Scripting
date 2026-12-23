const test=require("node:test"),assert=require("node:assert/strict"),fs=require("node:fs"),ts=require("typescript")
const root=fs.existsSync("scripts/VTuber Now")?"scripts/VTuber Now":"scripts/vtuber-now"
const stream={id:"ABCDEFGHIJK",talent:"A",title:"concert",url:"https://www.youtube.com/watch?v=ABCDEFGHIJK",isLive:false,start:Date.now()+3600000}
function setup(){
  const store=new Map(),pending=new Map(),sent=[]
  let serial=0,items=[],calls=0
  const Storage={get:(k,o)=>store.get((o?.shared?"shared:":"")+k),set:(k,v,o)=>store.set((o?.shared?"shared:":"")+k,v)}
  const Notification={
    getAllPendingsOfCurrentScript:async()=>[...pending.values()],
    removePendings:async ids=>ids.forEach(id=>pending.delete(id)),
    schedule:async content=>{
      if(content.trigger){
        const identifier=String(++serial)
        pending.set(identifier,{identifier,content,trigger:content.trigger})
      }else sent.push(content)
      return true
    }
  }
  class Interval{constructor(o){Object.assign(this,o)}}
  function processModules(){
    const modules={scripting:{Notification},'./people':{directory:()=>[]},'./data':{loadFollowed:()=>['A'],matchFollowed:v=>v},
      './dexClient':{dexKey:()=>true,livePath:()=>'',dex:async()=>{calls++;return items}},
      './schedule':{clock:()=>'',day:()=>''}}
    function load(name){
      if(modules[name])return modules[name]
      const exp=modules[name]={}
      const src=fs.readFileSync(root+'/'+name+'.ts','utf8')
      const code=ts.transpile(src,{module:ts.ModuleKind.CommonJS,target:ts.ScriptTarget.ES2022})
      Function('exports','require','Storage','Device','TimeIntervalNotificationTrigger',code)(exp,load,Storage,{isMac:false},Interval)
      return exp
    }
    return load
  }
  const alerts=processModules()('./notifications')
  return {alerts,sync:alerts.syncFollowNotifications,pending,sent,store,async widget(rows){
    items=rows
    await processModules()('./feed').updateWidgetFeed()
  },calls:()=>calls}
}
test('notification missing from iOS is repaired despite unchanged signature',async()=>{
  const {sync,pending,sent}=setup()
  await sync([stream],true)
  assert.equal(sent.length,0)
  const first=pending.get('1')
  assert.ok(first.trigger.timeInterval>3500&&first.trigger.timeInterval<=3600)
  assert.equal(first.trigger.repeats,false)
  await sync([stream],true)
  assert.equal(pending.get('1'),first)
  pending.clear()
  await sync([stream],true)
  assert.ok(pending.has('2'))
})
test('reschedule and mute leave other notifications intact',async()=>{
  const {sync,pending,alerts}=setup()
  pending.set('other',{identifier:'other',trigger:{},content:{}})
  await sync([stream])
  await sync([{...stream,start:stream.start+60000}])
  assert.deepEqual([...pending.keys()],['other','2'])
  alerts.setAlerts(false)
  await sync([stream])
  assert.deepEqual([...pending.keys()],['other'])
})
test('widget without a mounted app finds new live once, shares event history',async()=>{
  const {sync,widget,sent,calls,store}=setup()
  await sync([],true)
  const live={id:stream.id,status:'live',title:'broadcast',channel:{name:'A'}}
  await widget([live])
  assert.equal(sent.length,1)
  assert.equal(sent[0].tapAction.url,stream.url)
  await widget([live])
  assert.equal(calls(),1)
  await sync(store.get('shared:latest_streams'),true)
  assert.equal(sent.length,1)
})
test('widget discovers and schedules a new preview, suppresses duplicate live banner',async()=>{
  const {sync,widget,sent,pending,store}=setup()
  await sync([],true)
  await widget([{id:stream.id,status:'upcoming',title:'concert',channel:{name:'A'},start_scheduled:new Date(stream.start).toISOString()}])
  assert.equal(pending.size,1)
  assert.equal(sent.length,1)
  store.set('shared:follow_notification_signature',stream.id+'|'+(Date.now()-3600000))
  await sync([{...stream,isLive:true}],true)
  assert.equal(sent.length,1)
})
test('old mute preference migrates and widget stays silent',async()=>{
  const {sync,widget,sent,pending,store}=setup()
  store.set('holo_alerts',false)
  await sync([stream],true)
  await widget([{id:stream.id,status:'live',title:'concert',channel:{name:'A'}}])
  assert.equal(store.get('shared:holo_alerts'),false)
  assert.equal(sent.length+pending.size,0)
})
test('widget network failure preserves pending alerts and last successful data',async()=>{
  const {sync,widget,pending,store}=setup()
  await sync([stream],true)
  store.set('shared:latest_streams',[stream])
  store.set('shared:vt_now_org_v1','Nijisanji')
  store.set('shared:Nijisanji::latest_streams',[stream])
  await assert.rejects(widget(null))
  assert.equal(pending.size,1)
  assert.deepEqual(store.get('shared:Nijisanji::latest_streams'),[stream])
  assert.equal(store.has('shared:Nijisanji::holo_updated'),false)
})
