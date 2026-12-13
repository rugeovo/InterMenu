module.exports = async ({
    group,
    verify,
    a,
    b,
    log,
    say,
    errorsSince,
    sleep,
    join,
    open,
    close,
    click,
    item,
    title,
    label,
    summary,
    edit,
}) => {
    await group('anvil', async () => {
        await edit(
            'input',
            `title: "Input-{kether:menu-get fieldValue}"
layout: ["I"]
icons:
  I:
    display: {material: NAME_TAG}
    actions:
      left: |-
        menu-input fieldValue default "Seed"
        menu reopen
`,
        )
        await open(a, 'imfield_input', 'with fieldValue Original')
        const k = log.length
        await click(a, 0, 0, 0, 700)
        verify(
            'Anvil opens',
            a.currentWindow?.type === 'minecraft:anvil' &&
                item(a, 0)?.name === 'paper' &&
                label(a, 0) === 'Seed',
            summary(a) + ' ' + errorsSince(k),
        )
        if (a.currentWindow?.type !== 'minecraft:anvil') return
        a._client.write('name_item', { name: 'Field42' })
        await sleep(570)
        say('ANVIL RESULT', summary(a))
        await click(a, 2, 0, 0, 1000)
        verify('Anvil confirm', title(a) === 'Input-Field42', summary(a) + ' ' + errorsSince(k))
        await close(a)
        await open(a, 'imfield_input', 'with fieldValue Previous')
        await click(a, 0, 0, 0, 680)
        if (a.currentWindow?.type !== 'minecraft:anvil') throw Error('No anvil to cancel')
        a._client.write('name_item', { name: 'DiscardMe' })
        await sleep(420)
        await close(a)
        await sleep(720)
        verify('Anvil cancel', title(a) === 'Input-Previous', summary(a) + ' ' + errorsSince(k))
        await open(b, 'imfield_input', 'with fieldValue Quit')
        await click(b, 0, 0, 0, 680)
        const ok = b.currentWindow?.type === 'minecraft:anvil'
        const n = log.length
        b.quit('Anvil disconnect')
        await sleep(1850)
        const again = await join(b.username)
        await sleep(880)
        verify(
            'Anvil disconnect and rejoin',
            ok && !again.currentWindow && !errorsSince(n),
            'rejoin: ' + summary(again) + ' ' + errorsSince(n),
        )
    })
}
