const mf = require('mineflayer')
const { once } = require('node:events')
const { setTimeout: sleep } = require('node:timers/promises')
const { port } = require('./environment')
const { item, summary } = require('./window')

module.exports = function createPlayers({ cmd, until }, say) {
    const players = []

    async function join(name) {
        const bot = mf.createBot({
            host: '127.0.0.1',
            port,
            username: name,
            version: '1.21.4',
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

    async function chatOpen(p, command) {
        const n = p.opens.length
        p.chat(command)
        await until(() => p.opens.length > n, 'chat ' + command)
        await sleep(190)
    }

    function disconnect() {
        for (const bot of players) if (!bot.offline) bot.quit('Test complete')
    }

    return { join, close, click, open, chatOpen, disconnect }
}
