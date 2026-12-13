module.exports = async ({
    group,
    verify,
    a,
    cmd,
    sleep,
    open,
    chatOpen,
    close,
    click,
    clear,
    give,
    count,
    transfer,
}) => {
    for (const action of ['close', 'switch', 'reload'])
        await group('material ' + action, async () => {
            await clear()
            await give('stone', 4)
            const start = await count('stone')
            await open(a, 'CraftingMenu')
            await transfer('stone', 10)
            const during = await count('stone'),
                old = a.currentWindow.id
            if (action === 'switch') await open(a, 'online_players')
            if (action === 'reload') await cmd('im reload', 900)
            const changed = action === 'close' || (a.currentWindow && a.currentWindow.id !== old)
            await close(a)
            await sleep(360)
            const end = await count('stone')
            verify(
                'Material return ' + action,
                changed && start === 4 && during === 0 && end === 4,
                `${start} -> ${during} -> ${end} / window transition: ${changed}`,
            )
        })

    await group('sell unintended material', async () => {
        await clear()
        await give('dirt', 7)
        await chatOpen(a, '/shop')
        await click(a, 10, 1)
        await transfer('dirt', 10)
        const during = await count('dirt')
        await close(a)
        const after = await count('dirt')
        verify('Sell return on cancel', during === 0 && after === 7, `dirt 7 -> ${during} -> ${after}`)
    })
}
