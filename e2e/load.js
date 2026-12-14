// Isolated, loopback-only Paper smoke test. Uses no other Bukkit plugins.
const fs = require('node:fs')
const path = require('node:path')
const { spawn } = require('node:child_process')
const { once } = require('node:events')
const { setTimeout: sleep } = require('node:timers/promises')
const { createInterface } = require('node:readline')
const mc = require('minecraft-protocol')
const { project, folder, base } = require('./support/environment')
const port = 25672
const language = process.env.INTERMENU_LANGUAGE || 'ch'
if (!['ch', 'en'].includes(language)) throw Error('INTERMENU_LANGUAGE must be ch or en')
const noWindows = language === 'en' ? 'Active windows 0' : '活动窗口 0'
const colorLevel = process.env.INTERMENU_COLOR_LEVEL
if (colorLevel && !['indexed16', 'truecolor', 'none'].includes(colorLevel)) throw Error('Invalid INTERMENU_COLOR_LEVEL')
const target = Number(process.env.INTERMENU_LOAD || 10)
if (![10, 50, 100].includes(target)) throw Error('INTERMENU_LOAD must be 10, 50 or 100')
const lab = path.join(project, 'build', 'starter-paper-1.21.4')
const plugins = path.join(lab, 'plugins')
const report = path.join(project, 'build', 'reports', 'smoke-' + Date.now())
const log = [], clients = []
let server, ended
function stage() {
    fs.mkdirSync(report, {recursive:true})
    fs.mkdirSync(plugins, {recursive:true})
    for (const name of [base, 'eula.txt', 'cache', 'libraries', 'versions']) {
        const from = path.join(folder,name)
        const to = path.join(lab,name)
        if (!fs.existsSync(to)) fs.cpSync(from,to,{recursive:true})
    }
    const dir = path.join(plugins,'InterMenu')
    if (fs.existsSync(dir)) fs.renameSync(dir,path.join(report,'previous-config'))
    if (language === 'en') {
        fs.mkdirSync(dir, {recursive:true})
        const config = fs.readFileSync(path.join(project,'src/main/resources/config.yml'),'utf8')
        fs.writeFileSync(path.join(dir,'config.yml'),config.replace('language: "ch"','language: "en"'))
    }
    const jars = fs.readdirSync(path.join(project,'build','libs')).filter(s=>/^InterMenu-.*\.jar$/.test(s))
    if (jars.length !== 1) throw Error('Build one plugin JAR before testing')
    fs.copyFileSync(path.join(project,'build','libs',jars[0]),path.join(plugins,'InterMenu.jar'))
    fs.mkdirSync(path.join(plugins,'bStats'),{recursive:true})
    fs.writeFileSync(path.join(plugins,'bStats','config.yml'),'enabled: false\n')
    fs.writeFileSync(path.join(lab,'server.properties'), [
        'server-ip=127.0.0.1', 'server-port='+port,'online-mode=false','enforce-secure-profile=false',
        'max-players=105','enable-rcon=false','enable-query=false','gamemode=creative','difficulty=peaceful',
        'level-type=minecraft:flat','view-distance=2','simulation-distance=3','spawn-protection=0',
        'level-name=intermenu_smoke','generate-structures=false','pause-when-empty-seconds=-1'
    ].join('\n')+'\n')
}
async function until(test, why, timeout=15000) {
    const limit=Date.now()+timeout
    while (!test()) {
        if (server.exitCode !== null || Date.now()>limit) throw Error(why+' / '+log.slice(-4).join(' '))
        await sleep(30)
    }
}
async function command(cmd, delay=420) {
    const i=log.length
    server.stdin.write(cmd+'\n')
    await sleep(delay)
    return log.slice(i).join('\n')
}
async function connect(index) {
    const c=mc.createClient({host:'127.0.0.1',port,version:'1.21.4',username:'IMLoad'+index,auth:'offline',viewDistance:2})
    clients.push(c)
    c.on('error', e=>console.error('client',index,e.message))
    c.on('end',()=>{c.gone=true})
    c.on('position',packet=>{
        c.write('teleport_confirm',{teleportId:packet.teleportId})
        c.ready=true
    })
    c.opens=0
    c.on('open_window',p=>{c.window=p.windowId;c.opens++})
    c.on('close_window',()=>{c.window=null})
    await until(()=>c.ready,'player '+index,30000)
}
async function test() {
    stage()
    console.log(report)
    const colorArgs = colorLevel ? ['-Dnet.kyori.ansi.colorLevel=' + colorLevel] : []
    server=spawn('java',['-Xms512m','-Xmx3g','-XX:ActiveProcessorCount=4','-Dfile.encoding=UTF-8',...colorArgs,'-jar',base,'--nogui'],
        {cwd:lab,windowsHide:true,stdio:'pipe'})
    ended=once(server,'exit')
    const styledBanner = []
    for(const stream of [server.stdout, server.stderr]) createInterface({input:stream}).on('line',s=>{
        if (s.includes('███')) styledBanner.push(s)
        log.push(s.replace(/\x1b\[[0-9;]*m/g,''))
    })
    await until(()=>log.some(s=>s.includes('Done (')),'server startup',140000)
    const banner = log.filter(line => line.includes('███'))
    const summary = language === 'en' ? 'Available menus 2' : '2 个可用菜单'
    const ready = language === 'en' ? 'Ready' : '启动完成'
    if (banner.length !== 6 || banner.some(line => !/^  [█▀▄ ][█▀▄ ]{12}█    \S/.test(line) || /[{}§]/.test(line)) ||
        !/InterMenu +v\S+/.test(banner[0]) || !/Paper 1\.21\.4 +· +Java \d+/.test(banner[3]) ||
        !banner[4].includes(summary) || !/\d+ ms/.test(banner[4]) || !banner[5].includes(ready))
        throw Error('Unexpected startup banner: ' + banner.join('\n'))
    if (colorLevel === 'indexed16' && (!styledBanner[0].includes('\x1b[96m███        \x1b[97m███') ||
        !styledBanner[2].includes('\x1b[37m'))) throw Error('Lost console color contrast')
    if (colorLevel === 'truecolor' && (!styledBanner[0].includes('\x1b[38;2;54;230;178m███        \x1b[38;2;239;245;244m███') ||
        !styledBanner[2].includes('\x1b[38;2;156;175;170m'))) throw Error('Lost RGB palette')
    if (colorLevel === 'none' && styledBanner.some(line => line.includes('\x1b'))) throw Error('Unexpected ANSI codes')
    const menus=path.join(plugins,'InterMenu','menus')
    if (fs.readdirSync(menus).sort().join(',')!=='example.yml,main.yml') throw Error('Unexpected starter menus')
    const main = fs.readFileSync(path.join(menus,'main.yml'),'utf8')
    if (!main.includes(language === 'en' ? 'Main menu' : '主菜单')) throw Error('Unexpected starter language')
    const result=await command('im validate')
    if (!result.includes('files=2 errors=0')) throw Error('Validation: '+result)
    for (const size of [10,50,100].filter(n=>n<=target)) {
        while (clients.length<size) {
            const baseId=clients.length
            await Promise.all(Array.from({length:Math.min(5,size-baseId)},(_,i)=>connect(baseId+i)))
            await sleep(250)
        }
        await sleep(900)
        const start=Date.now()
        clients.forEach(c=>c.chat('/imenu'))
        await until(()=>clients.every(c=>c.window && !c.gone),'Open '+size)
        const elapsed=Date.now()-start
        const info=await command('im info')
        console.log('OPENED',size,'elapsedMs',elapsed,info)
        clients.forEach(c=>{c.write('close_window',{windowId:c.window});c.window=null})
        await sleep(600)
        const after=await command('im info')
        if(!after.includes(noWindows)) throw Error('Residual sessions: '+after)
        console.log('CLOSED',size,'active=0')
    }
    if (process.env.INTERMENU_GESTURES === '1') {
        await require('./scenarios/gestures')({client:clients[0], menus, command, until})
    }
    if (process.env.INTERMENU_CYCLES === '1') {
        const count=100
        for (const c of clients) c.opens=0
        fs.writeFileSync(path.join(menus,'cycle.yml'), [
            'title: Cycle', 'layout: ["    A    "]', 'bindings: {commands: [imcycle]}',
            'icons:', '  A:', '    display: {material: PAPER, name: "{kether:menu-get step}"}',
            'task:', '  period: 5', '  script: |-', '    menu-js """',
            '      var n = Number(menu.getVar("step") || 1);',
            '      if (n < 100) menu.open("cycle", {step:n+1});',
            '    """'
        ].join('\n')+'\n')
        await sleep(1200)
        const began=Date.now()
        for (const c of clients) c.chat('/imcycle')
        await until(()=>clients.every(c=>c.opens===count && !c.gone),'Repeated window transitions',90000)
        console.log('CYCLES',count*clients.length,'elapsedMs',Date.now()-began,await command('im info'))
        for (const c of clients) c.write('close_window',{windowId:c.window})
        await sleep(1200)
        const after=await command('im info')
        const taskCount=text=>text.match(/TASK +([0-9]+)/)?.[1]
        await sleep(1200)
        if (!after.includes(noWindows) || !taskCount(after) || taskCount(after)!==taskCount(await command('im info')))
            throw Error('Residual task or session: '+after)
        console.log('CYCLES CLOSED active=0, stable task count',taskCount(after))
    }
    if (process.env.INTERMENU_EXAMPLES === '1') {
        const data = path.dirname(menus)
        const config = path.join(data, 'config.yml')
        const setting = fs.readFileSync(config, 'utf8')
        const mainPath = path.join(menus, 'main.yml')
        const edited = main + '\n# local changes\n'
        fs.writeFileSync(mainPath, edited)
        fs.writeFileSync(config, setting.replace(/install_examples:\s*false/, 'install_examples: true'))
        const shop = path.join(menus, 'shop/shop.yml')
        const fn = path.join(data, 'functions/shop/shop.yml')
        await until(() => fs.existsSync(shop) && fs.existsSync(fn), 'Enable example pack on config reload')
        const local = fs.readFileSync(fn, 'utf8') + '\n# local function\n'
        fs.writeFileSync(fn, local)
        fs.unlinkSync(shop)
        await command('im reload', 1000)
        const count = dir => fs.readdirSync(dir, {recursive:true}).filter(f => f.endsWith('.yml')).length
        const expected = process.env.INTERMENU_CYCLES === '1' ? 12 : 11
        if (!fs.existsSync(shop) || count(menus) !== expected || count(path.join(data, 'functions')) !== 7 ||
            fs.readFileSync(mainPath, 'utf8') !== edited || fs.readFileSync(fn, 'utf8') !== local)
            throw Error('Incomplete example pack or overwritten edits')
        const loaded = await command('im list', 600)
        if (!loaded.includes('shop') || !loaded.includes('online_players')) throw Error(loaded)
        console.log('PASS example installation, reload recovery, preserved edits', expected, 'menus, 7 functions')
    }
    console.log('PASS standalone')
}
test().catch(e=>{console.error(e);process.exitCode=1}).finally(async()=>{
    clients.forEach(c=>c.end())
    if (server && server.exitCode===null) {
        server.stdin.write('stop\n')
        const guard=setTimeout(()=>server.kill(),30000)
        await ended
        clearTimeout(guard)
        if(server.exitCode!==0)process.exitCode=1
    }
    if(fs.existsSync(report))fs.writeFileSync(path.join(report,'server.log'),log.join('\n'))
})
