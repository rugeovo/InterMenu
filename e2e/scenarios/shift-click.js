module.exports = async ({
    group,
    verify,
    a,
    cmd,
    say,
    open,
    close,
    click,
    clear,
    count,
    balance,
    edit,
    readMenu,
}) => {
    await group('uncapped shift dispatch', async () => {
        const buy = readMenu('shop', 'buy.yml')
        const probe = buy
            .replace(/^    cooldown: .*$/gm, '')
            .replace('clickEvent.setCancelled(true)', 'clickEvent.setCancelled(true)\n      player.sendMessage("dispatch-" + Java.type("java.lang.System").identityHashCode(clickEvent))')
            .replace('shift_left: |-', 'shift_left: |-\n        tell "shift-action"')
        await edit('clickprobe', probe)
        await clear()
        await cmd('essentials:eco set IMFieldA 1000', 550)
        await open(a, 'imfield_clickprobe', 'with product A')
        const start = a.messages.length
        const client = a._client
        const write = client.write
        let packets = 0
        client.write = function (name, data) {
            if (name === 'window_click') {
                packets++
                say('OUTGOING', name, data.windowId, data.stateId, data.slot, data.mode)
            }
            return write.apply(this, arguments)
        }
        try {
            await click(a, 22, 0, 1, 700)
        } finally {
            client.write = write
        }
        const messages = a.messages.slice(start)
        const events = messages.filter(m => m.includes('dispatch-'))
        const actions = messages.filter(m => m.includes('shift-action'))
        const money = await balance()
        const goods = await count('diamond')
        verify(
            'Uncapped shift dispatch',
            packets === 1 && events.length === 1 && actions.length === 1 && money === 900 && goods === 1,
            'packets=' + packets + ', events=' + events + ', actions=' + actions.length + ', balance=' + money + ', diamonds=' + goods,
        )
    })

    await group('shift purchase replay', async () => {
        // Replay the 17 ms / 46 ms intervals captured from the Fabric client.
        // Count menu callbacks independently from actions, without an icon cooldown.
        const buy = readMenu('shop', 'buy.yml')
        const probe = buy
            .replace('clickEvent.setCancelled(true)', 'clickEvent.setCancelled(true)\n      player.sendMessage("probe-event-" + clickEvent.getClick().name())')
            .replace('shift_left: |-', 'shift_left: |-\n        tell "probe-action"')
        await edit('clickprobe', probe)
        await clear()
        await cmd('essentials:eco set IMFieldA 1000', 550)
        await open(a, 'imfield_clickprobe', 'with product A')
        const start = a.messages.length
        await click(a, 22, 0, 1, 17)
        await click(a, 22, 0, 1, 46)
        await click(a, 22, 0, 1, 600)
        const messages = a.messages.slice(start)
        const events = messages.filter(m => m.includes('probe-event-SHIFT_LEFT')).length
        const actions = messages.filter(m => m.includes('probe-action')).length
        const money = await balance()
        const goods = await count('diamond')
        verify(
            'Shift purchase replay',
            events === 1 && actions === 1 && money === 900 && goods === 1,
            `sent=3, menu callbacks=${events}, actions=${actions}, balance=${money}, diamonds=${goods}`,
        )
        await click(a, 22, 0, 1, 600)
        await close(a)
        const end = await balance()
        const total = await count('diamond')
        verify('Shift purchase later', end === 800 && total === 2, `balance=${end}, diamonds=${total}`)
    })
}
