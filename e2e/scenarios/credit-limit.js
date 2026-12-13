module.exports = async ({
    group,
    verify,
    a,
    cmd,
    chatOpen,
    close,
    click,
    clear,
    count,
    balance,
}) => {
    await group('credit limit', async () => {
        for (const initial of [-50, 0, 99, 100]) {
            await clear()
            await cmd('essentials:eco set IMFieldA ' + Math.max(0, initial), 550)
            if (initial < 0) await cmd('essentials:eco take IMFieldA ' + -initial, 550)
            const before = await balance()
            await chatOpen(a, '/shop')
            await click(a, 10)
            await click(a, 22, 0, 1, 650)
            await close(a)
            const after = await balance()
            const diamonds = await count('diamond')
            const expected = initial === 100 ? 1 : 0
            verify(
                'Shop balance ' + initial,
                before === initial && after === initial - expected * 100 && diamonds === expected,
                `balance ${before} -> ${after}, diamonds ${diamonds}`,
            )
        }
    })
}
