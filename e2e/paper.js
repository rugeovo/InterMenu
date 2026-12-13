const { setTimeout: sleep } = require('node:timers/promises')
const createLogs = require('./support/logs')
const createServer = require('./support/server')
const createPlayers = require('./support/players')
const runField = require('./field')

async function main() {
    const { say, save } = createLogs()
    const server = createServer(say)
    const players = createPlayers(server, say)
    try {
        await server.start()
        const a = await players.join('IMFieldA')
        const b = await players.join('IMFieldB')
        await runField({ a, b, ...players, cmd: server.cmd, log: server.log, say, sleep })
    } catch (e) {
        say('SUITE EXCEPTION', e.stack)
        say('Context', server.log.slice(-18).join('\n'))
        process.exitCode = 1
    } finally {
        players.disconnect()
        await sleep(500)
        await server.stop()
        save(server.log)
    }
}

main().then(() => process.exit(process.exitCode || 0))
