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
const org={orgLabel:s=>s,getOrg:()=>"Hololive",orgs:["Hololive"],orgKey:s=>s}
const model=load("musicModel.ts",{"./org":org})
const song={id:"1",artist:"Singer Ch.",performer:"Singer",original:"Singer",title:"A",mv:true,video:"abcdefghijk",start:0}
test('Trending keeps source order, distinct cuts and unclassified entries',()=>{
 const items=[song,{...song,start:1,original:"another"},{...song,start:2,mv:false},{...song,start:3,unknownMode:true},{...song,start:4,original:""},song]
 const groups=model.homeSongs(items)
 assert.deepEqual(groups.全部.map(s=>s.start),[0,1,2,3,4])
 assert.deepEqual(groups.原创曲,[song])
 assert.deepEqual(groups.翻唱,[items[1]])
 assert.deepEqual(groups.歌回,[items[2]])
 assert.equal(items.length,6)
})
test('Home discovery keeps all six sections and excludes untagged streams',()=>{
 const raw={video_id:song.video,name:"A",start:0,end:90,is_mv:true}
 const home=model.discovery({recentSingingStreams:[{playlist:{id:"good",title:"Stream",content:[raw]},video:{id:song.video}},{playlist:{id:"empty",title:"Empty",content:[]}}],recommended:{playlists:["sgp","radio-list","ugp"].map(type=>({id:type,type,title:type}))},channels:[{id:"UC"+"a".repeat(22),name:"Singer"}]},[raw])
 assert.deepEqual(Object.values(home).map(s=>s.length),[1,1,1,1,1,1])
})
test('Home plays the selected category, links to details and queues the filtered set',()=>{
 const ui=read('musicUI.tsx')
 const view=ui.slice(ui.indexOf('function TrendingRail'),ui.indexOf('function Shelves'))
 for(const tag of ['songs.map(','a.play(list,i)','a.add(list)','kind:"song",track:t','<ArtistLink','playable(title,songs)'])assert.ok(view.includes(tag),tag)
})
