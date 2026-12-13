const fs = require('node:fs')
const path = require('node:path')
const { folder, reports } = require('./environment')

module.exports = function createLogs() {
    fs.mkdirSync(reports, { recursive: true })
    console.log(reports)
    const output = []
    const say = (...args) => {
        const s = args.join(' ')
        console.log(s)
        output.push(s)
    }

    function save(log) {
        fs.writeFileSync(path.join(reports, 'field-results.log'), output.join('\n') + '\n')
        fs.writeFileSync(path.join(reports, 'field-gradle.log'), log.join('\n') + '\n')
        const latest = path.join(folder, 'logs', 'latest.log')
        if (log.length && fs.existsSync(latest)) fs.copyFileSync(latest, path.join(reports, 'field-paper.log'))
    }

    return { say, save }
}
