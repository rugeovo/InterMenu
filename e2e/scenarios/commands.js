module.exports = async ({
    group,
    verify,
    a,
    b,
    cmd,
    log,
    errorsSince,
    sleep,
    open,
    close,
    title,
    label,
    edit,
}) => {
    await group('load', async () => {
        const lines = await cmd('im reload')
        verify(
            'Default menus',
            lines.some((l) => l.includes('9 个菜单')),
            lines.join(' '),
        )
        let n = b.messages.length
        b.chat('/im open Profile IMFieldA with name IMFieldB')
        await sleep(850)
        verify(
            'Ordinary player cannot open for another',
            !a.currentWindow && !b.currentWindow && b.messages.length > n,
            b.messages.slice(n).join(' '),
        )
        await open(a, 'Profile', 'with name IMFieldB')
        verify(
            'Console with name',
            title(a).includes('IMFieldB') && label(a, 15).includes('IMFieldB'),
            title(a) + ' / ' + label(a, 15),
        )
        await close(a)
        const lines2 = await cmd('papi parse IMFieldA %player_name%')
        verify(
            'PAPI plugin command',
            lines2.some((s) => s.endsWith('IMFieldA')),
            lines2.join(' '),
        )
        await edit(
            'plain',
            `title: "plain-%player_name%"
layout: ["P"]
icons:
  P:
    display:
      material: PAPER
      name: "direct-%player_name%"
`,
        )
        await open(a, 'imfield_plain')
        verify(
            'Plain title and name placeholders',
            title(a) === 'plain-IMFieldA' && label(a, 0) === 'direct-IMFieldA',
            title(a) + ' / ' + label(a, 0),
        )
        await close(a)
        n = log.length
        await open(a, 'Profile')
        verify(
            'Kether papi in Profile',
            label(a, 15).includes(a.username) && title(a).includes(a.username) && !errorsSince(n),
            title(a) + ' ' + errorsSince(n),
        )
    })
}
