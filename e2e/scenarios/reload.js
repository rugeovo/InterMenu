module.exports = async ({
    group,
    verify,
    a,
    cmd,
    log,
    sleep,
    open,
    chatOpen,
    close,
    click,
    title,
    summary,
    clear,
    edit,
    remove,
    rename,
}) => {
    await group('delete comparison', async () => {
        const doc = (title, alias) =>
            `title: '${title}'\nlayout: ["X"]\nicons:\n  X:\n    display: {material: PAPER}\n` +
            (alias ? `bindings:\n  commands: [${alias}]\n` : '')
        await edit('del', doc('NoCommand'))
        await open(a, 'imfield_del')
        remove('del')
        await sleep(960)
        verify('Delete without binding closes', !a.currentWindow, summary(a))
        await close(a)
        await edit('del', doc('WithCommand', 'fielddrop'))
        await chatOpen(a, '/fielddrop')
        const n = log.length
        remove('del')
        await sleep(1040)
        const didClose = !a.currentWindow
        const msgs = log.slice(n).filter((l) => l.includes('UnsupportedOperationException'))
        const before = a.opens.length
        await close(a)
        a.chat('/fielddrop')
        await sleep(780)
        verify(
            'Delete with binding closes',
            didClose && !msgs.length && a.opens.length === before,
            `closed=${didClose}, new windows=${a.opens.length - before}, errors: ${msgs[0]}`,
        )
        await edit('rebind', doc('NextCommand', 'fieldnext'))
        const reload = await cmd('im reload', 850)
        a.chat('/fieldnext')
        await sleep(950)
        verify(
            'New route after deletion',
            title(a) === 'NextCommand' &&
                !reload.some((line) => /UnsupportedOperationException|重载发现/.test(line)),
            summary(a) + ' ' + reload.join(' '),
        )
    })

    await group('rename and reload', async () => {
        await clear()
        const hot = (t) => `title: '${t}'
on-reload: reopen
layout: ["AA"]
bindings:
  commands: [fieldmenu]
  require-tag: true
  items:
    - display: {material: BOOK, name: FieldBook}
icons:
  A:
    cooldown: 1.2
    display: {material: PAPER, name: Field}
    actions:
      left: 'tell "field-hit"'
`
        await edit('hot', hot('FieldOne'))
        await chatOpen(a, '/fieldmenu')
        verify('Live addition', title(a) === 'FieldOne', title(a))
        const m = a.messages.length
        await click(a, 0, 0, 0, 170)
        await click(a, 1, 0, 0, 160)
        await sleep(1200)
        await click(a, 1)
        verify(
            'Shared cooldown',
            a.messages.slice(m).filter((s) => s.includes('field-hit')).length === 2,
            a.messages.slice(m).join(', '),
        )
        await edit('hot', hot('FieldTwo'))
        verify('Live change', title(a) === 'FieldTwo', title(a))
        const k = log.length
        await edit('hot', 'title: [\nlayout: ["bad"\n')
        const invalid = log.slice(k).find((l) => l.includes('imfield_hot.yml'))
        await close(a)
        await chatOpen(a, '/fieldmenu')
        verify(
            'Invalid YAML retains version',
            !!invalid && title(a) === 'FieldTwo',
            title(a) + ' / ' + invalid,
        )
        await edit('hot', hot('FieldThree'))
        verify('Recovery', title(a) === 'FieldThree', title(a))
        await close(a)
        await cmd('im item imfield_hot 0 IMFieldA', 520)
        const book = a.inventory.items().find((i) => i.name === 'book')
        if (book) {
            await a.equip(book, 'hand')
            await sleep(250)
            a.activateItem()
            await sleep(700)
        }
        verify('Item binding', !!book && title(a) === 'FieldThree', 'book ' + !!book + ' / ' + title(a))
        await close(a)
        rename('hot', 'new')
        await sleep(950)
        await chatOpen(a, '/fieldmenu')
        verify('Rename keeps route', title(a) === 'FieldThree', title(a))
        remove('new')
        await sleep(850)
    })
}
