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
act('guest');assert.equal(tasks.length,5)
act('new')
await submit({title:'<Test>',category:'Work',priority:'low',due:day(),repeat:'weekly',steps:'one\\ntwo',note:'memo'})
assert($('#cards').innerHTML.includes('&#60;Test&#62;'))
act('steps:0')
await document.onchange({target:{dataset:{step:'0:0'},checked:true}})
assert(tasks[0].subtasks[0].done)
act('toggle:0');assert.equal(tasks.length,7);assert.equal(tasks[0].due,day(7));assert(!tasks[0].subtasks[0].done)
act('undo');assert.equal(tasks.length,6)
act('menu:0');act('copy:0');act('delete:0');assert.equal(tasks.length,6)
act('page:focus');act('start');assert(read('guest',{}).timer.end>now());act('start');assert(!timer.end)
act('start');timer.end=now()-100;tick();tick();assert.equal(me.focusMinutes,25)
act('duration:5 min');act('start');timer.end=now()-10;tick();assert.equal(me.focusMinutes,25)
act('page:chart');act('page:user')
let data=JSON.stringify({workIt:2,tasks})
tasks=[];await restore({text:()=>data});await submit({});assert.equal(tasks.length,6)
await restore({text:()=>data});assert.equal(tasks.length,6)
await authenticate('signup',{username:'Test',email:'test@example.invalid',pw:'TestPassword1!'})
assert(users[0].owner);await authenticate('login',{email:'test@example.invalid',current:'TestPassword1!'})
act('page:tasks');act('plan');await $('dialog form').onsubmit({preventDefault(){},target:{category:'Study',date:day(),goal:'Exams'}})
assert.equal(tasks.length,6)
await submit({use0:'on',title0:'A',use1:'on',title1:'B',use2:'on',title2:'C',use3:'on',title3:'D'})
assert.equal(tasks.length,10);act('undo');assert.equal(tasks.length,6)
act('pin:0');assert(tasks[0].pinned);act('tomorrow:0');assert.equal(tasks[0].due,day(1));act('undo')
act('page:chart');act('chart:Categories');assert(view.innerHTML.includes('donut'));act('chart:Heatmap');assert(view.innerHTML.includes('Last 14 days'))
const legacy={app:'Work It',tasks:[{...tasks[0],id:'old',due:'Tomorrow'}]}
await restore({text:()=>JSON.stringify(legacy)});await submit({});assert.equal(tasks.at(-1).due,day(1))
console.log('All tests passed')
})().catch(e=>{console.error(e);process.exitCode=1})`)
