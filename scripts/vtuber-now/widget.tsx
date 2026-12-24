import {HStack,Image,Link,Script,Spacer,Text,VStack,Widget,ZStack,useColorScheme} from "scripting"
import {getOrg,orgKey,orgLabel} from "./org"
import {matchFollowed,loadFollowed} from "./data"
import {updateWidgetFeed} from "./feed"
import type {Stream} from "./types"

const accent="#0071AF", tint="#DDF3FF", symbol="play.tv.fill"
const shared={shared:true}
async function refreshTimeline(){
  let timer:ReturnType<typeof setTimeout>|undefined
  try{
    await Promise.race([updateWidgetFeed(),new Promise<void>(done=>{timer=setTimeout(done,10000)})])
  }catch{/* Keep the last successful snapshot on a failed refresh. */}
  finally{if(timer!==undefined)clearTimeout(timer)}
}
function presentTimeline(){
const stamp=Storage.get<number>(orgKey("holo_updated"),shared)||0
const time=Date.now()
const fresh=stamp>0 && stamp<=time && time-stamp<30*60000
const names=loadFollowed()
const saved=Storage.get<Stream[]>(orgKey("latest_streams"),shared)||[]
const lineup=matchFollowed(Array.isArray(saved)?saved.filter(s=>s&&typeof s.talent==="string"&&/^[\w-]{11}$/.test(s.id)):[],names)
  .filter(s=>s.id && (s.isLive?fresh:!s.start||s.start>time))
  .sort((a,b)=>Number(b.isLive)-Number(a.isLive)||Number(names.includes(b.talent))-Number(names.includes(a.talent))||
    (a.isLive?(b.viewers||0)-(a.viewers||0):(a.start||0)-(b.start||0)))
const liveCount=lineup.filter(s=>s.isLive).length
const rows=lineup.slice(0,5).map(s=>({
    title:s.talent,subtitle:s.title||s.day||orgLabel(getOrg()),live:s.isLive,cover:s.thumbnail,art:s.avatar||s.thumbnail,
    badge:s.isLive?"直播中":s.start&&new Date(s.start).toDateString()!==new Date(time).toDateString()?
      (new Date(s.start).getMonth()+1)+"/"+new Date(s.start).getDate()+" "+s.time:s.time||"预告",
    url:Script.createRunURLScheme(Script.name,{widgetStream:s.id,org:getOrg()})
  }))
const label=orgLabel(getOrg())
const hint=stamp?"打开更新日程":"打开查看直播"
const brand="VTuber Now"
const family=Widget.family
const small=family==="systemSmall",medium=family==="systemMedium"
const count=small?1:medium?2:5
const visible=rows.slice(0,count)
const top=visible[0]
const url=top?.url||Script.createRunURLScheme(Script.name)
function Content(){
  const dark=useColorScheme?.()==="dark"
  const ink=dark?"#79D5FF":accent
  const compact=(Widget.displaySize?.height||160)<155
  const clear=Widget.isTransparentMode||Widget.isBlurMode||Widget.isTransparentBackground
  const liveInk=dark?"#FF909D":"#C51D39"
  const primary=clear?"label":dark?"#F7F9FF":"#182035"
  const secondary=clear?"secondaryLabel":dark?"#C5CDDC":"#526077"
  const fallback=<Image systemName={symbol} widgetAccentable foregroundStyle={ink} font={20}/>
  type Row=typeof rows[number]
  function art(row:Row,size:number,wide=false){
    const src=wide?row.cover:row.art
    const frame={width:wide?Math.round(size*16/9):size,height:size}
    return <ZStack frame={frame} background="secondarySystemFill" clipShape={{type:"rect",cornerRadius:wide?10:size/2,style:"continuous"}} clipped>
      {src?<Image imageUrl={src} widgetAccentedRenderingMode="fullColor" placeholder={fallback} resizable
        aspectRatio={{value:null,contentMode:"fill"}} scaleEffect={!wide&&src.endsWith("/hqdefault.jpg")?1.34:1} frame={frame} clipped/>:fallback}
    </ZStack>
  }
  function detail(row:Row,lines=1){
    return <VStack alignment="leading" spacing={2} frame={{maxWidth:"infinity",alignment:"leading"}}>
      <Text font={lines>1?16:14} fontWeight="bold" lineLimit={1} minScaleFactor={.86} foregroundStyle={primary}>{row.title}</Text>
      {!!row.subtitle&&<Text font={12} lineLimit={lines} foregroundStyle={secondary} multilineTextAlignment="leading">{row.subtitle}</Text>}
    </VStack>
  }
  function accessory(){
    if(family==="accessoryInline")return <Text foregroundStyle={primary} widgetURL={url} lineLimit={1}>{top?top.badge+" · "+top.title:hint}</Text>
    if(family==="accessoryCircular")return <VStack foregroundStyle={primary} widgetURL={url} spacing={2}>
      <Image systemName={symbol} font={16} widgetAccentable/>
      <Text font={11} fontWeight="bold" lineLimit={1} minScaleFactor={.7}>{top?top.badge.split(" ").pop()||"预告":"打开"}</Text>
    </VStack>
    return <VStack foregroundStyle={primary} widgetURL={url} alignment="leading" spacing={2}>
      <HStack spacing={4} widgetAccentable><Image systemName={symbol} font={11}/><Text font={12} fontWeight="semibold" lineLimit={1}>{top?top.badge+" · "+label:brand}</Text></HStack>
      <Text font={14} fontWeight="bold" lineLimit={2}>{top?.title||hint}</Text>
    </VStack>
  }
  function status(row:Row){
    return <HStack spacing={4} layoutPriority={1}>
      {row.live&&<Image systemName="dot.radiowaves.left.and.right" font={11}/>}
      <Text font={12} fontWeight="semibold" lineLimit={1} minScaleFactor={.8}>{row.badge}</Text>
    </HStack>
  }
  function smallPanel(row:Row){
    return <VStack alignment="leading" spacing={6}>
      <HStack spacing={4}>{art(row,compact?39:48)}<Spacer minLength={0}/>
        <VStack spacing={3} alignment="trailing">
          <Image systemName={row.live?"dot.radiowaves.left.and.right":"clock"} foregroundStyle={row.live?liveInk:ink} font={15} widgetAccentable/>
          <Text font={12} fontWeight="bold" foregroundStyle={row.live?liveInk:ink} lineLimit={2} minScaleFactor={.8}>{row.badge}</Text>
        </VStack>
      </HStack>
      {detail(row,2)}
    </VStack>
  }
  function entry(row:Row,i:number){
    const lead=(!medium&&i===0)||visible.length===1
    const wide=lead&&!!row.cover
    const size=lead?(medium?52:visible.length<4?74:52):medium?compact?35:40:42
    return <HStack spacing={10} frame={{maxWidth:"infinity",maxHeight:"infinity",alignment:"leading"}} contentShape="rect">
      {art(row,size,wide)}
      <VStack alignment="leading" spacing={3} frame={{maxWidth:"infinity",alignment:"leading"}}>
        <HStack spacing={6}>
          <Text font={lead?16:14} fontWeight="bold" lineLimit={1} minScaleFactor={.82} foregroundStyle={primary}>{row.title}</Text>
          <Spacer minLength={0}/>
          <VStack foregroundStyle={row.live?liveInk:ink} widgetAccentable>{status(row)}</VStack>
        </HStack>
        {!!row.subtitle&&<Text font={12} lineLimit={lead?2:1} foregroundStyle={secondary} multilineTextAlignment="leading">{row.subtitle}</Text>}
      </VStack>
    </HStack>
  }
  if(family.startsWith("accessory"))return accessory()
  return <VStack spacing={compact?4:6} alignment="leading" frame={{maxWidth:"infinity",maxHeight:"infinity",alignment:"leading"}}
    widgetBackground={clear?undefined:{colors:dark?["#122C42","#191A20"]:[tint,"#FFFFFF"],startPoint:"topLeading",endPoint:"bottomTrailing"}}
    widgetURL={url}>
    {!top?<VStack spacing={7} frame={{maxWidth:"infinity",maxHeight:"infinity"}}>
      {fallback}<Text font={15} fontWeight="bold">{brand}</Text>
      <Text font={12} foregroundStyle={secondary}>{hint}</Text>
    </VStack>:small?smallPanel(top):<VStack spacing={compact?3:5} alignment="leading" frame={{maxWidth:"infinity",maxHeight:"infinity"}}>
      <HStack spacing={5} foregroundStyle={ink} widgetAccentable>
        <Image systemName={symbol} font={13}/>
        <Text font={13} fontWeight="bold" lineLimit={1}>{label}</Text>
        <Spacer minLength={4}/>
        <Text font={12} fontWeight="medium" lineLimit={1} minScaleFactor={.8}>{liveCount?liveCount+" 场直播中":"直播预告"}</Text>
      </HStack>
      {visible.map((row,i)=><Link key={row.url} url={row.url}>{entry(row,i)}</Link>)}
    </VStack>}
  </VStack>
}
const next=Array.isArray(saved)?saved.reduce((due,s)=>s&&!s.isLive&&s.start&&s.start>time?Math.min(due,s.start):due,Infinity):Infinity
const delay=names.length&&Storage.get("holo_alerts",shared)!==false?
  Math.max(5*60000,Math.min(fresh?15*60000:5*60000,next-time)):15*60000
Widget.present(<Content/>,{policy:"after",date:new Date(time+delay)})
}
void refreshTimeline().then(presentTimeline)
