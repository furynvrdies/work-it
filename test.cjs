const assert=require('node:assert/strict')
const map=new Map(),handlers={},elements={}
const localStorage={getItem:k=>map.get(k)??null,setItem:(k,v)=>map.set(k,v),removeItem:k=>map.delete(k)}
const el=s=>elements[s]??={style:{setProperty(){}},classList:{add(){},remove(){},toggle(){}},getBoundingClientRect(){},showModal(){this.open=true},close(){this.open=false},focus(){}}
const document={createElement:()=>({getContext:()=>new Proxy({},{get:()=>()=>{}}),toDataURL:()=>""}),querySelector:el,querySelectorAll:()=>[],documentElement:el('html'),body:el('body'),fonts:{ready:Promise.resolve()},addEventListener:(k,f)=>handlers[k]=f}
const window={addEventListener(){},scrollTo(){}},location={reload(){}},setInterval=()=>{},setTimeout=()=>{}
const FormData=class {constructor(o){return Object.entries(o)}}
const code=require('fs').readFileSync(require('node:path').join(__dirname,'index.html'),'utf8').split('<script>')[1].split('</script>')[0]
eval(code+`
;(async()=>{
const act=a=>handlers.click({target:{closest:()=>({dataset:{act:a}})}})
const submit=async data=>{await $('dialog form').onsubmit({preventDefault(){},target:data});if(modal.open)throw Error($('#error').textContent)}
$('#answer').value=challengeAnswer;act('guest');assert.equal(tasks.length,0)
act('new')
await submit({title:'<Test>',category:'Work',priority:'low',due:day(),repeat:'weekly',steps:'one\\ntwo',note:'memo'})
assert($('#cards').innerHTML.includes('&#60;Test&#62;'))
act('steps:0')
await document.onchange({target:{dataset:{step:'0:0'},checked:true}})
assert(tasks[0].subtasks[0].done)
act('toggle:0');assert.equal(tasks.length,2);assert.equal(tasks[0].due,day(7));assert(!tasks[0].subtasks[0].done)
act('undo');assert.equal(tasks.length,1)
act('menu:0');act('copy:0');act('delete:0');assert.equal(tasks.length,1)
act('page:focus');act('start');assert(read('guest',{}).timer.end>now());act('start');assert(!timer.end)
act('start');timer.end=now()-100;tick();tick();assert.equal(me.focusMinutes,25)
act('duration:5 min');act('start');timer.end=now()-10;tick();assert.equal(me.focusMinutes,25)
act('page:chart');act('page:user')
let data=JSON.stringify({workIt:2,tasks})
tasks=[];await restore({text:()=>data});await submit({});assert.equal(tasks.length,1)
await restore({text:()=>data});assert.equal(tasks.length,1)
await authenticate('signup',{username:'Test',email:'test@example.invalid',pw:'TestPassword1!'})
assert(users[0].owner);await authenticate('login',{email:'test@example.invalid',current:'TestPassword1!'})
act('page:tasks');act('goalPlan');await $('dialog form').onsubmit({preventDefault(){},target:{category:'Study',date:day(),goal:'Exams'}})
assert.equal(tasks.length,1)
await submit({use0:'on',title0:'A',use1:'on',title1:'B',use2:'on',title2:'C',use3:'on',title3:'D'})
assert.equal(tasks.length,5);act('undo');assert.equal(tasks.length,1)
act('pin:0');assert(tasks[0].pinned);act('tomorrow:0');assert.equal(tasks[0].due,day(1));act('undo')
act('page:chart');act('chart:30 days');assert(view.innerHTML.includes('donut'));assert(view.innerHTML.includes('Last 30 days'));assert(view.innerHTML.includes('Last 28 days'))
const legacy={app:'Work It',tasks:[{...tasks[0],id:'old',due:'Tomorrow'}]}
await restore({text:()=>JSON.stringify(legacy)});await submit({});assert.equal(tasks.at(-1).due,day(1))
const hi=routine('कल सुबह साढ़े छह बजे योग 30 मिनट फिर नौ बजे फिजिक्स पढ़ना है और शाम पाँच बजे जिम जाना है','2026-12-31')
assert.deepEqual(hi.map(r=>r.time),['06:30','09:00','17:00'])
assert(hi.every(r=>r.due==='2027-01-01'));assert.equal(hi[0].estimate,30)
assert.deepEqual(routine('सुबह ७ बजे योग ८ बजे पढ़ाई १० बजे ऑफिस').map(r=>r.time),['07:00','08:00','10:00'])
const mix=routine('kal subah 7 baje padhai 1 ghanta phir shaam 6 baje gym 45 minutes')
assert.deepEqual(mix.map(r=>[r.time,r.title,r.estimate]),[['07:00','padhai',60],['18:00','gym',45]])
const en=routine('Every day from 9 to 11 am edit videos then check emails for 30 minutes')
assert.deepEqual(en.map(r=>[r.time,r.estimate,r.repeat]),[['09:00',120,'daily'],['11:00',30,'daily']])
assert.equal(routine('Study chapter 2 at 7 pm')[0].time,'19:00')
assert.equal(routine('At seven thirty am walk')[0].time,'07:30')
assert.equal(routine('आठ बजे योग')[0].flags[0],'Check AM/PM')
assert.equal(safeSegments('at 9 call Raj','at 10 | call Raj'),'at 9 call Raj')
assert.equal(safeSegments('at 9 call Raj','at 9 | call Raj'),'at 9 | call Raj')
assert(!conflict(en[0],en[1]));assert(conflict(en[0],{...en[1],time:'10:59'}))
assert.equal(freeSlot({due:en[0].due},en,540,30).time,'11:30')
console.log('All tests passed')
})().catch(e=>{console.error(e);process.exitCode=1})`)
