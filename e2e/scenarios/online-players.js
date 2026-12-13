module.exports = async ({
    group,
    verify,
    a,
    b,
    log,
    errorsSince,
    join,
    open,
    close,
    click,
    item,
    title,
    label,
    summary,
    edit,
    readMenu,
}) => {
    await group('online players', async () => {
        await open(a, 'online_players')
        verify(
            'Heads and unused slots',
            label(a, 10).includes(a.username) &&
                label(a, 11).includes(b.username) &&
                item(a, 12)?.name === 'white_stained_glass_pane',
            summary(a),
        )
        const n = log.length,
            m = b.messages.length,
            sender = a.messages.length
        await click(a, 11, 0, 0, 770)
        verify(
            'TPA to other player',
            !errorsSince(n) && b.messages.slice(m).some((line) => line.includes(a.username)),
            'sender: ' +
                a.messages.slice(sender).join(' ') +
                ' receiver: ' +
                b.messages.slice(m).join(' ') +
                ' ' +
                errorsSince(n),
        )
        await click(a, 11, 1, 0, 620)
        verify(
            'Right-click profile',
            title(a).includes(b.username) && label(a, 15).includes(b.username),
            title(a),
        )
        await close(a)
        const c = await join('IMFieldC')
        const original = readMenu('online_players.yml')
        const compact = original.replace(
            /layout:[\s\S]*?onlinePlayerChar:/,
            'layout:\n  - "#########"\n  - "#@@######"\n  - "#<#####>#"\nonlinePlayerChar:',
        )
        await edit('pages', compact)
        await open(a, 'imfield_pages')
        await open(b, 'imfield_pages')
        const before = summary(b)
        await click(a, 25)
        const first = label(a, 10),
            empty = item(a, 11)?.name
        verify(
            'Independent page 2',
            first.includes(c.username) && empty === 'white_stained_glass_pane' && summary(b) === before,
            'A: ' + summary(a) + ' unused: ' + empty + ' / B: ' + summary(b),
        )
        const opens = a.opens.length,
            chats = a.messages.length,
            k = log.length
        await click(a, 11, 0)
        await click(a, 11, 1)
        verify(
            'Last page empty slot',
            a.opens.length === opens &&
                a.messages.length === chats &&
                !errorsSince(k) &&
                item(a, 11)?.name === 'white_stained_glass_pane',
            summary(a) + ' ' + errorsSince(k),
        )
        if (title(a).includes('在线')) {
            await click(a, 19)
            verify(
                'Previous page',
                label(a, 10).includes(a.username) && label(a, 11).includes(b.username),
                summary(a),
            )
        }
        c.quit('Pages finished')
    })
}
