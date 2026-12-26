const ts=require('typescript'),fs=require('fs'),assert=require('node:assert/strict'),test=require('node:test')
const root=fs.existsSync('scripts/VTuber Now')?'scripts/VTuber Now':'scripts/vtuber-now'
const s=fs.readFileSync(root+'/player.tsx','utf8')
const code=ts.transpile(s.slice(s.indexOf('function Viewer('),s.indexOf('const panelTiming=')),{target:ts.ScriptTarget.ES2020,jsx:ts.JsxEmit.React})
test("Now inline viewport: no unsolicited resize, preserve player and scroll, reopen large",()=>{
 const hooks=[],effects=[],React={createElement:(type,props,...children)=>({type,props,children})}
 let cursor=0
 const setTimeout=()=>assert.fail('unexpected delayed resize')
 const api={React,softType:()=>({}),VideoWindow:"window",Animation:{snappy:o=>o,easeOut:seconds=>seconds},setTimeout,Device:{isMac:false},resumeVideo:v=>v,directVideo:()=>undefined,liveEdge:()=>false,PlaybackContext:{Provider:'provider'},DragGesture:()=>({onEnded:f=>f}),useRef:current=>hooks[cursor++]??={current},useEffect:f=>effects.push(f),useState:init=>{
 const i=cursor++
 if(!(i in hooks))hooks[i]=typeof init==='function'?init():init
 return [hooks[i],v=>hooks[i]=typeof v==='function'?v(hooks[i]):v]
 }}
 for(const key of 'GeometryReader VStack ZStack MediaStage NavigationStack Menu Button Image Text Spacer HStack Links YouTubeIcon'.split(' '))api[key]=key
 const viewer=Function(...Object.keys(api),code+';return Viewer')(...Object.values(api))
 function render(request=1){
 cursor=0
 const layout=viewer({viewport:{width:375,height:780},video:{id:'abcdefghijk',title:'test'},request})
 effects.splice(0).forEach(f=>f())
 assert.equal(layout.type,"window")
 assert.equal(layout.props.height,780)
 assert.equal(layout.props.width,375)
 const {compact,header,resize,body}=layout.props
 assert.equal(header.children[0].type,'MediaStage')
 assert.ok(body)
 return {compact,key:header.children[0].props.key,resize}
 }
 const first=render()
 for(let i=0;i<40;i++)assert.equal(render().compact,false)
 for(let i=0;i<10;i++){
   render().resize(true)
   assert.ok(render().compact);assert.equal(render().key,first.key)
   render().resize(false)
   assert.equal(render().compact,false);assert.equal(render().key,first.key)
 }
 render().resize(true);render(2);assert.equal(render(2).compact,false)
})

test('compact playback shares the navigation host and ignores stale dismissal',()=>{
 const source=fs.readFileSync(root+'/index.tsx','utf8')
 assert.match(source,/player\.overlay\(g\.size\)/)
 assert.match(source,/selectedStream\?playbackRoot\(/)
 assert.doesNotMatch(s,/presentationDetents/)
 const code=ts.transpile(s.slice(s.indexOf('export function useVideoSheet'),s.indexOf('function liveEdge')).replace('export function','function'),{target:ts.ScriptTarget.ES2020,jsx:ts.JsxEmit.React})
 let cursor=0,entry
 const refs=[],React={createElement:(type,props)=>({type,props})}
 const api={React,Viewer:'Viewer',VStack:'VStack',PlaybackContext:{},useContext:()=>null,useState:()=>[entry,v=>entry=v],useRef:current=>refs[cursor++]??={current}}
 const hook=Function(...Object.keys(api),code+';return useVideoSheet')(...Object.values(api))
 function render(){cursor=0;return hook()}
 const size={width:390,height:755}
 assert.equal(render().overlay(size),null)
 render().play({id:'first'})
 const initial=render().overlay(size).props
 assert.deepEqual(initial.viewport,size)
 render().play({id:'second'})
 const next=render().overlay(size).props
 assert.equal(initial.key,next.key)
 assert.notEqual(initial.request,next.request)
 next.close()
 assert.equal(render().overlay(size),null)
 render().play({id:'third'})
 initial.close()
 assert.equal(render().overlay(size).props.video.id,'third')
})
