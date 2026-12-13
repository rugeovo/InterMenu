module.exports = async ({
    group,
    verify,
    a,
    cmd,
    log,
    errorsSince,
    chatOpen,
    close,
    click,
    item,
    title,
    summary,
    clear,
    give,
    count,
    balance,
}) => {
    await group('shop quantity and payment', async () => {
        await clear()
        await cmd('essentials:eco set IMFieldA 1000', 620)
        const startMoney = await balance()
        await chatOpen(a, '/shop')
        verify('Shop binding', title(a) === '精品商店' && item(a, 10)?.name === 'diamond', summary(a))
        verify(
            'Custom topaz example',
            item(a, 11) && item(a, 11).name === 'nether_brick',
            'craftengine:default:topaz -> ' + item(a, 11)?.name,
        )
        await click(a, 10)
        const values = [item(a, 22)?.count]
        for (const i of [21, 23, 24, 19, 21, 20]) {
            await click(a, i, 0, 0, 275)
            values.push(item(a, 22)?.count)
        }
        for (let j = 0; j < 7; j++) await click(a, 23, 0, 0, 240)
        const capped = item(a, 22)
        const lore = JSON.stringify(capped?.components)
        // 6400 exceeds the starting balance. A refused withdrawal must not deliver anything.
        await click(a, 22, 0, 1, 700)
        await close(a)
        const rejected = (await balance()) === 1000 && (await count('diamond')) === 0
        await chatOpen(a, '/shop')
        await click(a, 10)
        verify(
            'Quantity and minimum',
            capped?.count === 64 && lore.includes('6400') && values.join(',') === '1,1,11,16,15,5,1',
            values.join(',') + ' cap=' + capped?.count + ' price=' + lore.includes('6400'),
        )
        const k = log.length
        await click(a, 22, 0, 1, 850)
        await close(a)
        const money = await balance(),
            goods = await count('diamond')
        verify(
            'Buy one diamond',
            rejected && startMoney === 1000 && money === 900 && goods === 1 && !errorsSince(k),
            `over-budget rejected=${rejected}, money ${startMoney} -> ${money}, diamonds 0 -> ${goods} ` +
                errorsSince(k),
        )
    })

    await group('full backpack', async () => {
        await clear()
        await give('dirt', 2304)
        const before = await balance()
        await chatOpen(a, '/shop')
        await click(a, 10)
        await click(a, 22, 0, 1, 650)
        await close(a)
        const after = await balance()
        verify(
            'Full backpack',
            before >= 100 && before === after && (await count('dirt')) === 2304 && (await count('diamond')) === 0,
            `balance ${before} -> ${after}`,
        )
    })
}
