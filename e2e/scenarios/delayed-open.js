module.exports = async ({
    group,
    verify,
    a,
    cmd,
    log,
    errorsSince,
    sleep,
    open,
    close,
    title,
    edit,
}) => {
    await group('delayed opening', async () => {
        await edit(
            'slow',
            `title: SlowField
layout: ["S"]
events:
  open: 'wait 1s'
icons:
  S:
    display: {material: APPLE}
`,
        )
        const k = log.length
        await cmd('im open imfield_slow IMFieldA', 210)
        const deferred = !a.currentWindow
        await sleep(1320)
        verify(
            'Delayed open standalone',
            deferred && title(a) === 'SlowField',
            `deferred: ${deferred} final: ${title(a)} ` + errorsSince(k),
        )
        await close(a)
        const n = a.opens.length
        await cmd('im open imfield_slow IMFieldA', 130)
        await open(a, 'shop')
        await sleep(1200)
        verify(
            'No delayed overwrite',
            title(a) === '精品商店' && a.opens.length === n + 1,
            a.opens.slice(n).join(' '),
        )
    })
}
