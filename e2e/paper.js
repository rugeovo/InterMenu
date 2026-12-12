const { spawn } = require('node:child_process')
const fs = require('node:fs')
const path = require('node:path')
const { createInterface } = require('node:readline')
const { setTimeout: sleep } = require('node:timers/promises')
const { once } = require('node:events')
const mf = require('mineflayer')
const nbt = require('prismarine-nbt')
const project = path.resolve(__dirname, '..')
const template = path.resolve(process.env.INTERMENU_TEMPLATE || path.join(project, '..', '测试服'))
const folder = path.join(project, 'build', 'field-paper')
const reports = path.join(project, 'build', 'reports', 'field-' + Date.now())
fs.mkdirSync(reports, { recursive: true })
console.log(reports)
const plugins = path.join(folder, 'plugins')
const menus = path.join(plugins, 'InterMenu', 'menus')
const port = 25671

const base = 'paper-1.21.11-130.jar'
const log = [],
    players = [],
    output = []
const say = (...args) => {
    const s = args.join(' ')
    console.log(s)
    output.push(s)
}
const run = 'field'
let server, ended

function stage(src, dst) {
    const stat = fs.lstatSync(src)
    if (stat.isDirectory()) {
        fs.mkdirSync(dst, { recursive: true })
        for (const child of fs.readdirSync(src)) stage(path.join(src, child), path.join(dst, child))
    } else if (stat.isFile() && (!fs.existsSync(dst) || fs.statSync(dst).size !== stat.size)) {
        fs.mkdirSync(path.dirname(dst), { recursive: true })
        fs.copyFileSync(src, dst)
    }
}
function prepare() {
    fs.mkdirSync(plugins, { recursive: true })
    for (const name of [
        'eula.txt',
        base,
        'libraries',
        'cache',
        'versions',
        'assets',
        'plugins/PlaceholderAPI-2.12.3.jar',
        'plugins/EssentialsX-2.22.0.jar',
        'plugins/Vault.jar',
        'plugins/CMILib1.6.1.4.jar',
        'plugins/ProtocolLib.jar',
        'plugins/craft-engine-paper-plugin-26.11.jar',
        'plugins/CraftEngine/libs',
        'plugins/PlaceholderAPI/expansions/Expansion-player.jar',
        'plugins/PlaceholderAPI/expansions/Expansion-vault.jar',
        'plugins/PlaceholderAPI/expansions/Expansion-server.jar',
    ]) {
        const from = path.join(template, name),
            to = path.join(folder, name)
        say('Staging', name)
        stage(from, to)
    }
    if (fs.existsSync(path.dirname(menus)))
        fs.renameSync(path.dirname(menus), path.join(reports, 'previous-config'))
    // Allow Essentials overdrafts and TPA, never OP or intermenu.open.
    fs.writeFileSync(
        path.join(folder, 'permissions.yml'),
        'intermenu.field:\n  default: true\n  children:\n    essentials.eco.loan: true\n    essentials.tpa: true\n    essentials.tpaccept: true\n    essentials.tpdeny: true\n',
    )
    fs.writeFileSync(
        path.join(folder, 'server.properties'),
        `server-ip=127.0.0.1
server-port=${port}
online-mode=false
enforce-secure-profile=false
level-name=intermenu_lab
level-type=minecraft:flat
generator-settings={"biome":"minecraft:plains","layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}]}
generate-structures=false
spawn-protection=0
gamemode=survival
difficulty=peaceful
enable-rcon=false
enable-query=false
view-distance=3
simulation-distance=3
max-players=6
pause-when-empty-seconds=-1
motd=InterMenu local field test
`,
    )
    fs.mkdirSync(path.join(plugins, 'bStats'), { recursive: true })
    fs.writeFileSync(path.join(plugins, 'bStats', 'config.yml'), 'enabled: false\n')
}

async function until(f, reason, timeout = 3800) {
    const start = Date.now()
    while (!f()) {
        if (Date.now() - start > timeout || server.exitCode != null) throw Error('Timeout: ' + reason)
        await sleep(50)
    }
}
async function start() {
    prepare()
    const win = process.platform === 'win32'
    const args = ['--offline', '--console=plain', 'runServer']
    server = spawn(win ? 'cmd.exe' : './gradlew', win ? ['/d', '/c', 'gradlew.bat', ...args] : args, {
        cwd: project,
        windowsHide: true,
        stdio: 'pipe',
    })
    ended = once(server, 'exit')
    say('Paper staging:', folder, 'pid', server.pid)
    for (const stream of [server.stdout, server.stderr])
        createInterface({ input: stream }).on('line', (line) => {
            const s = line.replace(/\x1b\[[0-9;]*m/g, '')
            log.push(s)
            if (
                /\[InterMenu\]|\bERROR\b|Starting Minecraft server on|Server version|Done \(|joined the game|left the game|external expansion|\bIMField\w+ has|\bIMField\w+ (?:issued|lost)|\bIMField\w+.*(?:余额|\$)|\[Vault\].*hooked|Stopping server|Error:|Exception:|\[.*\/WARN\]: .*IMField/.test(
                    s,
                )
            )
                say('SERVER', s)
        })
    await until(() => log.some((l) => l.includes('Done (')), 'Paper startup', 155000)
    await sleep(1900)
    if (
        !fs.readFileSync(path.join(folder, 'logs', 'latest.log'), 'utf8').includes('InterMenu 启动完成') ||
        !log.some((l) => l.includes('127.0.0.1:' + port))
    )
        throw Error('plugin or instance missing')
}
async function cmd(s, delay = 350) {
    say('CONSOLE', s)
    const file = path.join(folder, 'logs', 'latest.log')
    const index = fs.statSync(file).size
    server.stdin.write(s + '\n')
    await sleep(delay)
    return fs.readFileSync(file).subarray(index).toString().split(/\r?\n/)
}
const txt = (node) => {
    if (node == null) return ''
    if (typeof node === 'string') return node.replace(/§./g, '')
    if (Array.isArray(node)) return node.map(txt).join('')
    if (node.type && node.value != null) return txt(nbt.simplify(node))
    return txt(node.text) + txt(node.extra)
}
function title(b) {
    return txt(b.currentWindow?.title)
}
function item(b, i) {
    return b.currentWindow?.slots[i]
}
function label(b, i) {
    return txt(item(b, i)?.components?.find((c) => c.type === 'custom_name')?.data)
}
function summary(b) {
    const w = b.currentWindow
    return w
        ? `${w.id} ${w.type} [${title(b)}] ` +
              w.slots
                  .slice(0, w.inventoryStart)
                  .map((it, i) =>
                      it && !it.name.endsWith('_stained_glass_pane')
                          ? `${i}:${it.name}*${it.count}(${label(b, i)})`
                          : '',
                  )
                  .filter(Boolean)
                  .join(' ')
        : '(closed)'
}
async function join(name) {
    const bot = mf.createBot({
        host: '127.0.0.1',
        port,
        username: name,
        version: '1.21.11',
        auth: 'offline',
        viewDistance: 'tiny',
        hideErrors: true,
    })
    players.push(bot)
    bot.messages = []
    bot.opens = []
    bot.on('messagestr', (m) => {
        bot.messages.push(m)
        say(name, 'CHAT', m)
    })
    bot.on('error', (e) => say(name, 'ERROR', e.stack))
    bot.on('kicked', (m) => say(name, 'KICK', JSON.stringify(m)))
    bot.on('end', () => {
        bot.offline = true
        say(name, 'END')
    })
    bot.on('windowOpen', () => {
        const s = summary(bot)
        bot.opens.push(s)
        say(name, 'WINDOW', s)
    })
    await once(bot, 'spawn', { signal: AbortSignal.timeout(25000) })
    await sleep(600)
    return bot
}
async function close(b) {
    if (b.currentWindow) {
        b.closeWindow(b.currentWindow)
        await sleep(380)
    }
}
async function click(b, i, button = 0, mode = 0, delay = 380) {
    if (!b.currentWindow) throw Error('No window for ' + b.username + ' slot ' + i)
    say(b.username, 'CLICK', i, button ? 'right' : mode ? 'shift-left' : 'left', item(b, i)?.name)
    await b.clickWindow(i, button, mode)
    await sleep(delay)
}
async function open(b, id, extras = '') {
    const n = b.opens.length
    await cmd(`im open ${id} ${b.username}${extras ? ' ' + extras : ''}`)
    await until(() => b.opens.length > n, `open ${id} for ${b.username}`, 6000)
    await sleep(220)
}

async function main() {
    try {
        await start()
        const a = await join('IMFieldA'),
            b = await join('IMFieldB')
        await require('./field.js')({
            a,
            b,
            cmd,
            log,
            join,
            click,
            close,
            open,
            txt,
            title,
            item,
            label,
            summary,
            say,
            until,
            sleep,
            menus,
            reports,
        })
    } catch (e) {
        say('SUITE EXCEPTION', e.stack)
        say('Context', log.slice(-18).join('\n'))
        process.exitCode = 1
    } finally {
        for (const bot of players) if (!bot.offline) bot.quit('Test complete')
        await sleep(500)
        if (server && server.exitCode == null) {
            server.stdin.write('stop\n')
            const watchdog = setTimeout(() => server.kill(), 35000)
            await ended
            clearTimeout(watchdog)
            say('Paper exit', server.exitCode)
            if (server.exitCode !== 0) process.exitCode = 1
        }
        fs.writeFileSync(path.join(reports, run + '-results.log'), output.join('\n') + '\n')
        fs.writeFileSync(path.join(reports, run + '-gradle.log'), log.join('\n') + '\n')
        const latest = path.join(folder, 'logs', 'latest.log')
        if (server && fs.existsSync(latest)) fs.copyFileSync(latest, path.join(reports, run + '-paper.log'))
    }
}
main().then(() => process.exit(process.exitCode || 0))
