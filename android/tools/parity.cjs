// Test only. The reference is evaluated from this checkout's actual Scripting
// modules. Synthetic observations never enter app resources, screenshots or APKs.
const fs = require('node:fs')
const path = require('node:path')
const {execFileSync} = require('node:child_process')
const test = require('node:test')
const assert = require('node:assert/strict')
const ts = require('typescript')
const root = path.resolve(__dirname, '../..')
const read = (app, file) => fs.readFileSync(path.join(root, 'scripts/vtuber-' + app, file), 'utf8')
let time = 0
class TestDate extends Date { static now() { return time } }
function reference(app, file, source = read(app, file), modules = {}) {
  const js = ts.transpileModule(source, {fileName: file, compilerOptions: {
    module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2022, jsx: ts.JsxEmit.React,
  }}).outputText
  const exports = {}
  new Function('exports', 'require', 'Date', js)(exports, id => modules[id] ?? {}, TestDate)
  return exports
}
function refs(app) {
  const rank = reference(app, 'ranking.tsx')
  const plot = read(app, 'trend.tsx').match(/const sample=\(s:Series\)=>[^\n]+/)
  assert.ok(plot, 'Review the Scripting chart window before updating the test adapter')
  const trend = reference(app, 'trend.tsx',
    'export function values(s:Series, end:number, month:boolean){\n' + plot[0] + '\n return sample(s)\n}')
  return {...rank, ...trend}
}
const now = refs('now'), music = refs('music')
const entries = Array.from('_-0aABbcdE123456', (id, i) => {
  const points = []
  for (let day = 20000; day <= 20072; ++day) {
    // Ties, missing baselines, a genuinely empty day, sparse endpoints and dips.
    if (day === 20003 || (day === 20072 && i >= 2) || (day === 20070 && i > 5) ||
      (day === 20069 && i > 1) || (day === 20068 && i > 5) || (i > 5 && day % 9 === i % 9)) continue
    const value = i < 5 ? 451 + day % 8 : 1000 + i * 20 - day % 30
    points.push([day, value])
  }
  return {id, points, monthly: []}
})
const cases = []
for (const metric of ['subs', 'views', 'listeners', 'followers', 'originals']) {
  const isNow = ['subs', 'views'].includes(metric)
  for (const all of [false, true]) for (const growth of [false, true]) for (const period of isNow ? [7, 30] : [30]) {
    const fixture = structuredClone(entries)
    // Checked report for a day where a later observation is different.
    if (isNow) fixture[0].monthly.push([20072, [430, -33]], [20002, [451, 0]])
    cases.push({metric, all, growth, period, entries: fixture})
  }
}
for (const metric of ['views', 'originals']) {
  for (const growth of [false, true]) for (const points of [[], [[20072, 0]], [[20001, 500], [20071, 40]]]) {
    cases.push({metric, all: true, growth, period: 30, entries: [{id:'a', points, monthly:[]}]})
  }
}
const at = Date.parse('2025-01-01T00:00:00Z')
const artist = {id:'UC'+'a'.repeat(22), name:'Ａ１', alias:'A1 Ch. / Horizon',
  chart:'a-one', spotify:'a'.repeat(22)}
const secondId = 'UC'+'b'.repeat(22)
const stream = (id, start, duration, channel=artist.id) => ({
  id:id.padEnd(11, '0'), channel:{id:channel}, status:'past', type:'stream', start_actual:start, duration
})
const streams = [
  stream('a','2024-12-02T09:00:00+09:00',3600), // exact 30-day boundary
  stream('b','2024-12-02T08:59:59+09:00',5),
  stream('c','2024-12-25T00:00:00Z',120),
  stream('c','2024-12-25T00:00:00Z',120), // duplicate page
  stream('d','2024-12-24T23:59:59Z',90),
  stream('e','2025-01-01T00:00:00Z',null),
  stream('f','2025-01-01T00:00:01Z',600),
  {...stream('g',null,0,secondId),live_info:{start_actual:'2024-12-28T00:00:00Z'}},
  {...stream('h','2024-12-28T00:00:00Z',450),status:'live'},
]
const audience = JSON.stringify([{name:artist.name,id:artist.spotify,stats:{
  '2025-01-03':{monthlyListeners:100,followers:3}, // future
  '2024-12-30':{monthlyListeners:0,followers:11},
  '2024-12-31':{followers:12},
  '2024-12-26':{monthlyListeners:250,followers:13},
  '2024-12-27':{monthlyListeners:-1,followers:10},
  '2025-01-01':{monthlyListeners:126,followers:25},
}}])
function catalogPage(num, entries) {
  const path = '/v/a-one/songs/' + (num === 1 ? '' : num + '/')
  return '<link rel="canonical" href="https://vtuber.lunaety.com'+path+'">' +
    entries.map(([kind,id,initial]) => '<div data-kind="'+kind+'"><a href="/mv/'+id+'/">Track</a></div>' +
      '<script type="application/json">'+JSON.stringify({id,initial})+'</script>').join('')
}
const pages = [
  catalogPage(1,[['original','abcdefghijk',110],['cover','abcdef01234',999],['original','abcdefgh123',300]]),
  catalogPage(2,[['original','abcdefgh123',305],['original','abcdefgh919',0]]),
]
const credits = [
  [false,'A','Ａ１'],[true,'A','A1'],[true,'B','Horizon'],[true,'B (cover)','A1'],
  [true,'C','Another'],[null,'D','A1'],[true,'E','Unknown'],[true,'E','A1 × Another'],
  [true,'F',''],[true,'G 歌ってみた','A1'],[true,'H','Defeat.'],[true,'I','feat. B'],
]
// An optional second pass checks the exact observations used for emulator
// captures. Only read the public series for known channel IDs, never user data.
if (process.env.VTUBER_PUBLIC_CACHE) {
  const org = path.join(process.env.VTUBER_PUBLIC_CACHE, 'v1', 'org-0')
  const ids = fs.readFileSync(path.join(root,'android/core/data/hololive.tsv'), 'utf8').trim()
    .split(/\r?\n/).slice(1).map(line => line.split('\t')[0])
  const series = JSON.parse(fs.readFileSync(path.join(org,'audience.json'),'utf8')).items
  const metrics = ['subs','views','listeners','followers','originals']
  const byMetric = Object.fromEntries(metrics.map(m => [m,[]]))
  for (const id of ids) {
    assert.match(id, /^UC[a-zA-Z0-9_-]{22}$/)
    const file = path.join(org,'channels',id+'.json')
    const local = fs.existsSync(file) ? JSON.parse(fs.readFileSync(file,'utf8')).series : {}
    for (const key of metrics) {
      const values = series[id]?.[key] ?? local[key] ?? {}
      const points = [], monthly = []
      for (const date of Object.keys(values).sort().slice(-62)) {
        const day = Date.parse(date + 'T00:00:00Z')/86400000
        assert.ok(Number.isSafeInteger(day))
        const [value,report] = values[date]
        points.push([day,value])
        if (report != null) monthly.push([day,report])
      }
      byMetric[key].push({id,points,monthly})
    }
  }
  for (const metric of metrics) {
    const entries = byMetric[metric]
    const plot_end = Math.max(...entries.flatMap(e => e.points.map(([d]) => d)))
    // The basic cache example skips originals unless --include-originals is passed.
    if (metric === 'originals' && !Number.isFinite(plot_end)) continue
    assert.ok(Number.isFinite(plot_end), 'Missing public observations for ' + metric)
    const periods = ['subs','views'].includes(metric) ? [7,30] : [30]
    for (const period of periods) for (const growth of [false,true]) {
      cases.push({metric,all:false,growth,period,entries,plot_end})
    }
  }
}
const fixtures = {cases,clock:at/1000,artist,streams,audience,pages,credits}
const result = JSON.parse(execFileSync('cargo', ['run', '--quiet', '--locked', '--example', 'parity'], {
  input: JSON.stringify(fixtures), cwd: path.join(root, 'android/core'), maxBuffer: 16 * 1024 * 1024,
}))
function compare(fixture) {
  const {metric, all, growth, period, entries} = fixture
  const ref = ['subs', 'views'].includes(metric) ? now : music
  const data = ref.timeline(entries.map(e => ({...e, monthly:new Map(e.monthly)})))
  const board = d => ref.standings(data, d, growth, ref === now ? period : metric === 'originals')
  const dates = data.dates.filter(d => (all || d > data.dates.at(-1) - 30) && board(d).length)
  const plan = ref.racePlan(data, dates, growth, period)
  const render = (date, index, list) => {
    const rows = board(date)
    const moves = ref.movements(rows, index > 0 ? board(list[index - 1]) : [])
    const max = Math.max(plan.max, ...rows.map(r => Math.abs(r.score)))
    return [date, rows.map((r, i) => [
      r.e.id, i+1, r.value, r.delta ?? null, r.score, moves[i], !!r.pending,
      Math.round(Math.fround(Math.fround(Math.abs(r.score)/max) * 10000))
    ])]
  }
  return {
    manual: dates.map(render),
    automatic: plan.days.length > 1 ? plan.days.map(render) : [],
    plan: plan.days,
    plots: entries.map(e => {
      const rows = ref.values(e, fixture.plot_end ?? 20071, !all)
      return rows.map(([d, n]) => [d, n, n - rows[0][1]])
    }),
  }
}
cases.forEach((fixture, i) => {
  const {metric, all, growth, period} = fixture
  const label = fixture.plot_end == null ? 'fixture' : 'public'
  test([label, i, metric, all ? 'all' : 'month', growth ? 'growth' : 'total', period].join(' '), () => {
    assert.deepEqual(result.ranks[i], compare(fixture))
  })
})
for (const [i, ttl] of [1800, 300, 600].entries()) {
  const source = i === 2 ? ['music', 'musicData.ts'] : ['now', 'activity.ts']
  const {fresh} = reference(...source, read(...source) + '\nexport {fresh}\n')
  test('cache expiry ' + source.join('/') + ' ' + ttl + 's', () => {
    assert.deepEqual(result.cache[i], [-1, 0, 1].map(delta => {
      time = (10000 + ttl + delta) * 1000
      return !!fresh({at: 10000 * 1000, complete: i === 0})
    }))
  })
}

const activity = reference('now','activity.ts',undefined,{'./videoModel':reference('now','videoModel.ts')})
const chart = reference('music','charts.ts')
const musicTrend = reference('music','musicTrend.tsx',undefined,{
  './charts':chart,'./trend':{day:86400000,today:()=>at/86400000},
})
const model = reference('music','musicModel.ts')
for (const [i,days] of [7,30].entries()) {
  test('Now stream count and seconds over '+days+' days', () => {
    const history = activity.sessions(streams, at-30*86400000, at)
    const expected = activity.aggregate(history,days,at).map(row => [
      row.last.channel, [row.count, row.missing===row.count ? null : row.seconds, row.missing]
    ])
    assert.deepEqual(result.streams[i], Object.fromEntries(expected))
  })
}
test('Music UTC monthly listener dates, gaps and zero values', () => {
  assert.deepEqual(result.listeners, musicTrend.parseAudience(audience).series[artist.spotify])
})
test('Music original MV totals across overlapping catalogue pages', () => {
  const counts = new Map()
  for (const page of pages) musicTrend.collect(page,false,counts)
  assert.deepEqual(result.originals,[counts.size,[...counts.values()].reduce((a,b)=>a+b,0)])
})
test('Musicdex classification preserves unidentified works for All', () => {
  const map={'原创曲':'original','翻唱':'cover','歌回':'karaoke'}
  const expected = credits.map(([mv,title,original]) =>
    map[model.artistKind({title,mv,original,unknownMode:mv==null}, artist)] ?? 'unknown')
  assert.deepEqual(result.categories,expected)
})
