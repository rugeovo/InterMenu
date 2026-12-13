const { spawn } = require('node:child_process')
const { createInterface } = require('node:readline')
const { once } = require('node:events')
const fs = require('node:fs')
const path = require('node:path')
const { setTimeout: sleep } = require('node:timers/promises')
const { project, folder, port } = require('./environment')
const prepare = require('./prepare')

module.exports = function createServer(say) {
    const log = []
    let server, ended

    async function until(f, reason, timeout = 3800) {
        const start = Date.now()
        while (!f()) {
            if (Date.now() - start > timeout || server.exitCode != null) throw Error('Timeout: ' + reason)
            await sleep(50)
        }
    }

    async function start() {
        prepare(say)
        const win = process.platform === 'win32'
        const args = ['--offline', '--no-daemon', '-Pkotlin.compiler.execution.strategy=in-process', '--project-cache-dir', 'build/gradle-cache', '--console=plain', '-PapiTest', 'runServer']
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
    async function stop() {
        if (server && server.exitCode == null) {
            server.stdin.write('stop\n')
            const watchdog = setTimeout(() => server.kill(), 35000)
            await ended
            clearTimeout(watchdog)
            say('Paper exit', server.exitCode)
            if (server.exitCode !== 0) process.exitCode = 1
        }
    }

    return { log, start, cmd, until, stop }
}
