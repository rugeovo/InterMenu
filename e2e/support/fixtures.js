const fs = require('node:fs')
const path = require('node:path')
const { setTimeout: sleep } = require('node:timers/promises')
const { menus } = require('./environment')

module.exports = function createFixtures() {
    const files = new Set()
    const menuFile = (name) => path.join(menus, 'imfield_' + name + '.yml')
    const readMenu = (...parts) => fs.readFileSync(path.join(menus, ...parts), 'utf8')

    async function edit(name, body) {
        const file = menuFile(name)
        fs.writeFileSync(file, body)
        files.add(file)
        await sleep(900)
    }

    function remove(name) {
        const file = menuFile(name)
        fs.unlinkSync(file)
        files.delete(file)
    }

    function rename(from, to) {
        fs.renameSync(menuFile(from), menuFile(to))
        files.delete(menuFile(from))
        files.add(menuFile(to))
    }

    async function cleanup() {
        for (const file of files) if (fs.existsSync(file)) fs.unlinkSync(file)
        await sleep(700)
    }

    return { readMenu, edit, remove, rename, cleanup }
}
