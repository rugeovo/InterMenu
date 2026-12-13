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
    transfer,
    balance,
}) => {
    await group('sell from menu', async () => {
        await clear()
        await cmd('essentials:eco set IMFieldA 1000', 630)
        await give('diamond', 2)
        const startMoney = await balance(),
            startCount = await count('diamond')
        await chatOpen(a, '/shop')
        await click(a, 10, 1)
        verify(
            'Right-click opens sell',
            title(a) === '资源回收' && item(a, 4)?.name === 'diamond',
            summary(a),
        )
        await transfer('diamond', 10)
        const k = log.length
        await click(a, 49, 0, 0, 900)
        const left = item(a, 10)?.count || 0
        await close(a)
        const money = await balance(),
            goods = await count('diamond')
        verify(
            'Sell two diamonds',
            startCount === 2 &&
                startMoney === 1000 &&
                goods === 0 &&
                money === 1160 &&
                left === 0 &&
                !errorsSince(k),
            `money ${startMoney} -> ${money}, diamonds ${startCount} -> ${goods}, remaining slot after sell: ${left} ` +
                errorsSince(k),
        )
    })

    await group('sell all', async () => {
        await clear()
        await cmd('essentials:eco set IMFieldA 1000', 620)
        await give('diamond', 3)
        await give('dirt', 5)
        const startMoney = await balance(),
            startCount = await count('diamond')
        await chatOpen(a, '/shop')
        await click(a, 10, 1)
        const k = log.length
        await click(a, 49, 1, 0, 790)
        await close(a)
        const money = await balance(),
            goods = await count('diamond'),
            dirt = await count('dirt')
        verify(
            'Sell from inventory',
            startCount === 3 &&
                startMoney === 1000 &&
                money === startMoney + 240 &&
                goods === 0 &&
                dirt === 5 &&
                !errorsSince(k),
            `money ${startMoney} -> ${money}, diamonds ${startCount} -> ${goods}, dirt 5 -> ${dirt} ` +
                errorsSince(k),
        )
    })
}
