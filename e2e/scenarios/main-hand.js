module.exports = async ({
    group,
    verify,
    a,
    cmd,
    say,
    sleep,
    open,
    close,
    click,
    item,
    clear,
    give,
    count,
}) => {
    await group('main hand', async () => {
        await clear()
        await give('stone', 4)
        a.setQuickBarSlot(0)
        await sleep(350)
        say((await cmd('minecraft:data get entity IMFieldA SelectedItemSlot')).join(' '))
        await open(a, 'CraftingMenu')
        await click(a, 72)
        await click(a, 10)
        const hand1 = item(a, 10)?.count || 0,
            own1 = await count('stone')
        await close(a)
        a.setQuickBarSlot(8)
        await sleep(350)
        say((await cmd('minecraft:data get entity IMFieldA SelectedItemSlot')).join(' '))
        await open(a, 'CraftingMenu')
        await click(a, 72)
        await click(a, 10)
        const hand2 = item(a, 10)?.count || 0,
            own2 = await count('stone')
        verify(
            'Selected-slot control',
            hand1 === 4 && own1 === 0 && hand2 === 4 && own2 === 0,
            `same slot 0: selected=0 inventory/menu ${own1}/${hand1}, selected=8 inventory/menu ${own2}/${hand2}`,
        )
    })
}
