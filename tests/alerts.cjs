const test=require("node:test"),assert=require("node:assert/strict"),fs=require("node:fs"),ts=require("typescript")
const root=fs.existsSync("scripts/VTuber Now")?"scripts/VTuber Now":"scripts/vtuber-now"
const stream={id:"ABCDEFGHIJK",talent:"A",title:"concert",url:"https://www.youtube.com/watch?v=ABCDEFGHIJK",isLive:false,start:Date.now()+3600000}
function setup(picture=async()=>null){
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
    const modules={'./picture':{picture},scripting:{Notification},'./people':{directory:()=>[]},'./data':{loadFollowed:()=>['A'],matchFollowed:v=>v},
      './dexClient':{dexKey:()=>true,livePath:()=>'',dex:async()=>{calls++;return typeof items==="function"?items(calls):items}},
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
  return {Notification,alerts,sync:alerts.syncFollowNotifications,pending,sent,store,async widget(rows,source){
    items=rows
    return await processModules()('./feed').updateWidgetFeed(source)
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
test('cached widget pass repairs a missed system schedule without fetching',async()=>{
  const {widget,store,calls,pending,alerts}=setup()
  store.set('shared:latest_streams',[stream])
  store.set('shared:holo_updated',Date.now()-500)
  await widget(null)
  assert.equal(calls(),0)
  assert.equal(pending.size,1)
  assert.equal(await alerts.pendingReminderCount(),1)
  assert.equal(store.get('shared:alert_check').cached,true)
})
test('Run Script bypasses widget cooldown and shares deduplication',async()=>{
  const {widget,sync,store,calls,sent}=setup()
  await sync([],true)
  store.set('shared:latest_streams',[stream])
  store.set('shared:holo_updated',Date.now()-500)
  const data=[{id:stream.id,status:'live',title:'new',channel:{name:'A'}}]
  await widget(data,'intent')
  await widget(data)
  assert.equal(calls(),1)
  assert.equal(sent.length,1)
  assert.equal(store.get('shared:alert_check').source,'widget')
})
test('partial widget result reports new live without removing later reminders or replacing full cache',async()=>{
  const {widget,sync,store,sent,pending}=setup()
  await sync([stream],true)
  store.set('shared:latest_streams',[stream])
  const rows=Array.from({length:50},(_,i)=>({id:String(i).padStart(11,'0'),status:'live',title:'new',channel:{name:i?'B':'A'}}))
  assert.equal(await widget(n=>{if(n>1)throw Error('timeout');return rows}),false)
  assert.equal(sent.length,1)
  assert.equal(pending.size,1)
  assert.equal(store.get('shared:alert_check').partial,true)
  assert.deepEqual(store.get('shared:latest_streams'),[stream])
  assert.equal(store.has('shared:holo_updated'),false)
})
test('disabled alerts cancel outstanding reminders during widget refresh',async()=>{
  const {widget,sync,pending,alerts,store}=setup()
  await sync([stream],true)
  store.set('shared:latest_streams',[stream])
  store.set('shared:holo_updated',Date.now()-100)
  alerts.setAlerts(false)
  await widget(null)
  assert.equal(pending.size,0)
})
test('headless shortcut exits only after checking and never opens navigation',async()=>{
  const code=ts.transpileModule(fs.readFileSync(root+'/intent.tsx','utf8'),{fileName:'intent.tsx',compilerOptions:{module:ts.ModuleKind.CommonJS,target:ts.ScriptTarget.ES2022}}).outputText
  const events=[]
  for(const on of [true,false]){
    await new Promise((done,reject)=>{
      const deps={scripting:{Script:{exit:s=>{events.push(s);done()}},Intent:{text:s=>s}},'./feed':{updateWidgetFeed:async s=>{await Promise.resolve();events.push(s);return true}},'./data':{loadFollowed:()=>['A']},'./notifications':{alertsEnabled:()=>on}}
      Function('exports','require','Storage',code)({},k=>deps[k],{get:()=>false})
    })
  }
  assert.deepEqual(events,['intent','已检查预告与开播提醒','预告与开播提醒已关闭'])
})
test('first follow edit establishes a baseline before the app can suspend',async()=>{
  const {sync,widget,sent}=setup()
  await sync([stream])
  await widget([{id:"NEWVIDEO123",status:"live",title:"unannounced",channel:{name:"A"}}])
  assert.equal(sent.length,1)
  assert.equal(sent[0].userInfo.videoID,"NEWVIDEO123")
})
test('unscheduled announcement, confirmation and moves including a move back notify once each',async()=>{
  const {sync,widget,sent,pending}=setup()
  const v={id:stream.id,status:'upcoming',title:'announcement',channel:{name:'A'},available_at:new Date(Date.now()-300000).toISOString()}
  await sync([],true)
  await widget([v],'intent')
  await widget([v],'intent')
  assert.equal(sent.length,1)
  assert.match(sent[0].subtitle,/待定/)
  assert.equal(pending.size,0)
  for(const delta of [0,3600000,0]){
    const start=stream.start+delta
    const update={...v,start_scheduled:new Date(start).toISOString()}
    await widget([update],'intent')
    await widget([{...update,title:"title edit"}],'intent')
    assert.equal(pending.size,1)
    assert.equal([...pending.values()][0].content.userInfo.start,start)
  }
  assert.deepEqual(sent.map(s=>s.title),["A 发布了直播预告","A 确定了开播时间","A 更改了开播时间","A 更改了开播时间"])
})
test('legacy preview history migrates silently and tracks later changes',async()=>{
  const {sync,store,sent}=setup()
  store.set('shared:follow_events_v2',['preview:'+stream.id])
  await sync([stream],true)
  assert.equal(sent.length,0)
  await sync([{...stream,start:stream.start+600000}],true)
  assert.equal(sent.length,1)
  assert.match(sent[0].title,/更改/)
})
test('stale previews cannot announce again after live',async()=>{
  const {sync,sent,pending}=setup()
  await sync([],true)
  await sync([{...stream,isLive:true}],true)
  await sync([stream],true)
  assert.equal(sent.length,1)
  assert.equal(pending.size,0)
})
test('local rich payloads distinguish announcement, time change, due reminder and actual live',async()=>{
 const {sync,sent,pending}=setup()
 await sync([],true)
 await sync([stream],true)
 const moved={...stream,start:stream.start+7200000}
 await sync([moved],true)
 const due=[...pending.values()][0].content
 await sync([{...moved,isLive:true}],true)
 const rows=[...sent,due]
 assert.deepEqual(rows.map(r=>r.userInfo.status),['直播预告','直播改期','直播中','预定开播'])
 assert.ok(rows.every(r=>r.customUI===true&&r.tapAction.url===stream.url&&r.userInfo.org==='Hololive'))
 assert.equal(Math.floor(sent[1].userInfo.before/60000),Math.floor(stream.start/60000))
 assert.equal(sent[1].userInfo.start,moved.start)
})
test('legacy pending reminder survives rejected replacement and migrates once',async()=>{
 const {sync,Notification,pending}=setup()
 await sync([stream],true)
 delete pending.get('1').content.userInfo.rich
 const schedule=Notification.schedule
 Notification.schedule=async()=>false
 await sync([stream],true)
 assert.ok(pending.has('1'))
 Notification.schedule=schedule
 await sync([stream],true)
 await sync([stream],true)
 assert.deepEqual([...pending.keys()],['2'])
 assert.equal(pending.get('2').content.customUI,true)
})
test('notification extension renders offline text and optional art without loading the app',async()=>{
 const code=ts.transpileModule(fs.readFileSync(root+'/notification.tsx','utf8'),{fileName:'notification.tsx',compilerOptions:{module:ts.ModuleKind.CommonJS,target:ts.ScriptTarget.ES2022,jsx:ts.JsxEmit.React}}).outputText
 const {sync,sent}=setup()
 await sync([],true)
 await sync([stream],true)
 await sync([{...stream,start:stream.start+600000}],true)
 for(const content of [sent[1],{title:'Now',body:'offline',userInfo:{videoID:'bad'}}]){
   const out=[]
   const env={scripting:{Notification:{current:{request:{content}},present:v=>out.push(JSON.stringify(v))},useColorScheme:()=>false},'./oshi':{memberColor:()=>"#345678",readable:c=>c}}
   const react={createElement:(t,p,...children)=>typeof t==='function'?t(p):[p,children]}
   Function('exports','require','React',code)({},k=>env[k],react)
   assert.equal(out.length,1)
   assert.ok(out[0].includes(content.body))
   assert.equal(out[0].includes('mqdefault.jpg'),content===sent[1])
   assert.equal(out[0].includes('→'),content===sent[1])
 }
})
const portrait="https://yt3.ggpht.com/test-avatar"
const png={length:240}
const face={renderedInCircle:(r,fit)=>r===48&&!fit?{toPNGData:()=>png}:null}
test('collapsed preview, scheduled start and actual live get PNG bytes, not just an expanded URL',async()=>{
 let calls=0
 const {sync,sent,pending}=setup(async url=>{calls++;return url===portrait?face:null})
 await sync([],true)
 await sync([{...stream,avatar:portrait}],true)
 assert.equal(calls,1)
 const due=[...pending.values()][0].content
 await sync([{...stream,avatar:portrait,isLive:true}],true)
 assert.equal(sent.length,2)
 for(const n of [...sent,due]){
   assert.equal(n.iconImageData,png)
   assert.equal(n.userInfo.avatar,portrait)
   assert.equal(n.customUI,true)
   assert.equal(n.tapAction.url,stream.url)
 }
})
test('upgrade prior rich text reminder only after a portrait is available',async()=>{
 let ready=false
 const {sync,pending}=setup(async url=>ready&&url===portrait?face:null)
 const v={...stream,avatar:portrait}
 await sync([v],true)
 const old=pending.get('1')
 delete old.content.userInfo.portrait
 await sync([v],true)
 assert.equal(pending.get('1'),old)
 ready=true
 await sync([v],true)
 await sync([v],true)
 assert.deepEqual([...pending.keys()],['2'])
 assert.equal(pending.get('2').content.iconImageData,png)
})
test('channel fallback recovers missing photo and failures keep text',async()=>{
 const channel="UC"+"z".repeat(22)
 const {sync,sent}=setup(async url=>{if(url===portrait)throw Error('offline');return url==='https://holodex.net/statics/channelImg/'+channel+'/200.png'?face:null})
 await sync([],true)
 await sync([{...stream,channel,avatar:portrait},{...stream,id:'OTHERID1234',avatar:portrait}],true)
 assert.equal(sent[0].iconImageData,png)
 assert.equal(sent[1].iconImageData,undefined)
 assert.equal(sent[1].body,stream.title)
})
test('OS rejecting an icon retries once with plain text and keeps the link',async()=>{
 const {Notification,sync,sent}=setup(async()=>face)
 const schedule=Notification.schedule
 Notification.schedule=async r=>r.iconImageData?false:schedule(r)
 await sync([],true)
 await sync([{...stream,avatar:portrait,isLive:true}],true)
 assert.equal(sent.length,1)
 assert.equal(sent[0].tapAction.url,stream.url)
 assert.equal(sent[0].userInfo.portrait,false)
})
