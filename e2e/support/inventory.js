const { setTimeout: sleep } = require('node:timers/promises')

module.exports = function inventory({ a, close, cmd, click, say, summary, item }) {
    async function clear() {
        await close(a)
        await cmd(`minecraft:clear ${a.username}`)
        a.setQuickBarSlot(8)
        await sleep(275)
    }

    async function give(name, count) {
        await cmd(`minecraft:give ${a.username} minecraft:${name} ${count}`, 440)
    }

    async function count(name) {
        const lines = await cmd(`minecraft:data get entity ${a.username} Inventory`, 360)
        const data = lines.find((l) => l.includes('entity data') || l.includes('实体数据'))
        if (!data) throw Error('Inventory unavailable: ' + lines.join(' / '))
        say('AUTHORITATIVE', data.slice(0, 560))
        const stacks = data.match(/\{[^{}]*\}/g) || []
        return stacks
            .filter((m) => m.includes(`"minecraft:${name}"`))
            .reduce((n, m) => n + Number(m.match(/count:\s*(\d+)/)?.[1] || 1), 0)
    }

    async function balance() {
        const lines = await cmd('papi parse ' + a.username + ' FIELD:%vault_eco_balance%')
        const data = lines.find((l) => l.includes('FIELD:'))
        say('BALANCE', data)
        const amount = Number(data?.split('FIELD:')[1]?.replaceAll(',', ''))
        if (!Number.isFinite(amount)) throw Error('Economy unavailable')
        return amount
    }

    async function transfer(name, ...slots) {
        const w = a.currentWindow
        const from = w.slots.findIndex((it, i) => i >= w.inventoryStart && it?.name === name)
        if (from === -1)
            throw Error(
                `No ${name} in inventory ` +
                    w.slots
                        .slice(w.inventoryStart)
                        .map((i) => i?.name)
                        .join('/'),
            )
        say('Selected hotbar index', a.quickBarSlot, 'source index', from - w.inventoryStart - 27)
        await click(a, from, 0, 0, 235)
        for (let i = 0; i < slots.length; i++) await click(a, slots[i], i + 1 < slots.length ? 1 : 0, 0, 230)
        say('PLACEMENT', summary(a))
        if (slots.some((i) => item(a, i)?.name !== name)) throw Error('Test fixture placement failed')
    }

    return { clear, give, count, balance, transfer }
}
