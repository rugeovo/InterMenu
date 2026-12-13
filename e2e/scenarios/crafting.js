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
    title,
    summary,
    clear,
    give,
    count,
    transfer,
    edit,
    readMenu,
}) => {
    await group('catalog safeguards', async () => {
        await clear()
        await give('stone', 4)
        await open(a, 'CraftingCatalog')
        await click(a, 54)
        await click(a, 11)
        const protectedSlot = !item(a, 11)
        await close(a)
        const kept = await count('stone')
        verify('Read-only catalog', protectedSlot && kept === 4, 'stone returned: ' + kept)

        const catalog = readMenu('craftingRecipe', 'CraftingCatalog.yml')
        await edit('brokenrecipe', catalog.replace('minecraft:diamond', 'minecraft:missing_ingredient'))
        await open(a, 'imfield_brokenrecipe')
        const previous = a.currentWindow.id
        const start = a.messages.length
        await click(a, 10, 1)
        const feedback = a.messages.slice(start).join(' ')
        verify('Invalid ingredient', a.currentWindow?.id === previous && feedback.includes('配方'), feedback)
    })

    await group('craft from catalog', async () => {
        await clear()
        await give('diamond', 2)
        await give('stone', 2)
        await open(a, 'CraftingCatalog')
        const base = item(a, 10)?.name
        const k = log.length
        await click(a, 10, 0, 0, 590)
        const recipe = [10, 11, 19, 30].map((i) => item(a, i)?.name).join(','),
            product = item(a, 24)?.name
        verify(
            'CraftingCatalog display',
            recipe === 'diamond,stone,stone,diamond' && !!product && base !== 'stone',
            `recipe ${recipe} product ${product} base ${base} ` + errorsSince(k),
        )
        if (!item(a, 40)) throw Error('Return missing')
        await click(a, 40)
        await click(a, 10, 1)
        if (title(a) !== '合成菜单') throw Error('Crafting window missing')
        const chat = a.messages.length
        await click(a, 22)
        verify(
            'Empty craft rejected',
            !item(a, 24) && a.messages.slice(chat).some((s) => s.includes('请放置')),
            a.messages.slice(chat).join(' '),
        )
        await transfer('diamond', 10, 30)
        await transfer('stone', 11, 19)
        await click(a, 22, 0, 0, 720)
        const result = item(a, 24)?.name,
            consumed = ![10, 11, 19, 30].some((i) => item(a, i))
        say('CRAFT RESULT', summary(a))
        await close(a)
        const returned = a.inventory.items().map((i) => i.name + '*' + i.count)
        const inventory = (await cmd('minecraft:data get entity IMFieldA Inventory')).join(' ')
        verify(
            'Crafting result',
            inventory.includes('default:topaz') &&
                !!product &&
                result === product &&
                consumed &&
                returned.includes(product + '*1') &&
                returned.length === 1,
            `default:topaz=${inventory.includes('default:topaz')}, result: ${result}, consumed: ${consumed}, inventory: ${returned} ` +
                errorsSince(k),
        )
    })
}
