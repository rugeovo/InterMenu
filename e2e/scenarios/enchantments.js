module.exports = async ({
    group,
    verify,
    a,
    cmd,
    log,
    say,
    errorsSince,
    open,
    close,
    click,
    item,
    summary,
    clear,
    give,
    count,
    transfer,
}) => {
    await group('consume enchanted book', async () => {
        await clear()
        await cmd('minecraft:give IMFieldA minecraft:enchanted_book[minecraft:stored_enchantments={levels:{"minecraft:unbreaking":2,"minecraft:mending":1}}] 1')
        await open(a, 'Exorcism')
        await transfer('enchanted_book', 13)
        await click(a, 16)
        const consumed = !item(a, 13) && [37, 38].every(i => item(a, i)?.name === 'enchanted_book')
        await click(a, 16)
        const unchanged = !item(a, 13) && !item(a, 39)
        await close(a)
        const info = (await cmd('minecraft:data get entity IMFieldA Inventory')).find(l => l.includes('entity data')) || ''
        verify('Consume source book', consumed && unchanged &&
            (info.match(/id: "minecraft:enchanted_book"/g) || []).length === 2 &&
            /unbreaking.?:\s*2/.test(info) && /mending.?:\s*1/.test(info), info.slice(0, 420))
    })

    await group('no output space', async () => {
        await clear()
        await give('dirt', 7)
        await cmd('minecraft:give IMFieldA minecraft:leather_boots[minecraft:enchantments={"minecraft:unbreaking":2}] 1')
        await open(a, 'Exorcism')
        await transfer('dirt', 37, 38, 39, 40, 41, 42, 43)
        await transfer('leather_boots', 13)
        await click(a, 16)
        await close(a)
        const info = (await cmd('minecraft:data get entity IMFieldA Inventory')).join(' ')
        verify(
            'Full output',
            info.includes('unbreaking') && !info.includes('enchanted_book') && (await count('dirt')) === 7,
            info,
        )
    })

    await group('occupied output', async () => {
        await clear()
        await give('dirt', 5)
        await cmd('minecraft:give IMFieldA minecraft:leather_boots[minecraft:enchantments={"minecraft:unbreaking":2}] 1')
        await open(a, 'Exorcism')
        await transfer('dirt', 37)
        await transfer('leather_boots', 13)
        await click(a, 16)
        await click(a, 16)
        const state = summary(a)
        const kept = item(a, 37)?.name === 'dirt' && item(a, 38)?.name === 'enchanted_book' && !item(a, 39)
        await close(a)
        verify('Occupied output', kept && (await count('dirt')) === 5, state)
    })

    await group('remove enchant', async () => {
        await clear()
        await cmd(
            'minecraft:give IMFieldA minecraft:leather_boots[minecraft:enchantments={"minecraft:unbreaking":2}] 1',
            510,
        )
        await open(a, 'Exorcism')
        await transfer('leather_boots', 13)
        const n = log.length
        await click(a, 16, 0, 0, 750)
        say('AFTER ENCHANT', summary(a))
        const book = item(a, 37)?.name
        await close(a)
        const lines = await cmd('minecraft:data get entity IMFieldA Inventory')
        const info = lines.find((l) => l.includes('entity data')) || ''
        verify(
            'Exorcism book and boots',
            book === 'enchanted_book' &&
                info.includes('minecraft:leather_boots') &&
                info.includes('minecraft:enchanted_book') &&
                info.includes('stored_enchantments') &&
                /unbreaking.?:\s*2/.test(info) &&
                !info.includes('"minecraft:enchantments"'),
            info.slice(0, 620) + ' ' + errorsSince(n),
        )
    })
}
