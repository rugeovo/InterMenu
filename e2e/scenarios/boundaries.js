module.exports = async ({group, verify, a, cmd, open, close, clear, give, count, transfer, click, title, edit, sleep, balance, log}) => {
    await group('diagnostics', async () => {
        await open(a, 'online_players')
        const id = a.currentWindow.id
        const result = await cmd('im validate', 850)
        const info = await cmd('im info', 500)
        const list = await cmd('im list', 400)
        verify('Admin diagnostics', result.some(s => s.includes('errors=0')) && info.some(s => s.includes('RENDER')) &&
            list.some(s => s.includes('online_players')) && a.currentWindow?.id === id,
            result.concat(info,list).join(' / '))
        await close(a)
        const body = 'title: Verified\nlayout: ["A"]\nicons:\n  A:\n    display: {material: PAPER}\n'
        await edit('validation', body)
        await edit('validation', body.replace('PAPER','MISSING_MATERIAL'))
        const lines = await cmd('im validate imfield_validation', 600)
        await open(a, 'imfield_validation')
        verify('Reject material', title(a) === 'Verified' && lines.some(s => s.includes('icons.A.display.material')), lines.join(' / '))
        await edit('validation', body)
    })
    await group('recurring cancellation', async () => {
        await edit('recurring', `title: Recurring
layout: [" "]
task:
  period: 5
  script: |-
    tell "guard-tick"
    wait 2s
    tell "guard-stale"
`)
        const n = a.messages.length
        await open(a, 'imfield_recurring')
        await sleep(360)
        await close(a)
        const before = a.messages.slice(n).filter(m => m.includes('guard-tick')).length
        await sleep(2250)
        const messages = a.messages.slice(n)
        verify('Cancel recurring action', before === 1 && messages.filter(m => m.includes('guard-tick')).length === 1 &&
            !messages.some(m => m.includes('guard-stale')), messages.join(' / '))
    })
    await group('slot boundaries', async () => {
        await edit('guard', `title: Guard
layout: ["X        "]
events:
  click: 'tell "guard-click"'
icons:
  X:
    display: {material: PAPER}
    click-condition: 'check 1 == 2'
    actions:
      left: 'tell "guard-denied"'
`)
        await clear()
        await give('stone', 4)
        await open(a, 'imfield_guard')
        const n = a.messages.length
        let from = a.currentWindow.slots.findIndex((i, j) => j >= 9 && i?.name === 'stone')
        await click(a, from, 0, 1)
        verify('Bottom isolation', await count('stone') === 4 && !a.messages.slice(n).some(m => m.includes('guard-click')))
        await click(a, 0)
        verify('Click guard', !a.messages.slice(n).some(m => m.includes('guard-denied')))
        await click(a, from)
        await click(a, 4)
        await close(a)
        verify('Locked blanks', (await count('stone')) === 4 && a.messages.slice(n).some(m => m.includes('guard-click')))
        await edit('inputfallback', 'title: Input\nlayout: ["@"]\ninteraction: {input-slots: ["@"]}\n')
        await open(a, 'imfield_inputfallback')
        await transfer('stone', 0)
        const before = await count('stone')
        await close(a)
        verify('Input fallback', before === 0 && await count('stone') === 4)
        await edit('brokenclose', `title: Cleanup
layout: ["@"]
interaction: {input-slots: ["@"]}
events:
  close: |-
    menu-js "throw new Error('expected-close-fixture')"
`)
        await open(a, 'imfield_brokenclose')
        await transfer('stone', 0)
        await close(a)
        verify('Close cleanup', await count('stone') === 4)
    })
    await group('deny entry', async () => {
        await edit('private', 'title: Private\npermission: intermenu.probe\nlayout: ["X"]\nbindings: {commands: [fieldprivate]}\n')
        const opens = a.opens.length
        a.chat('/fieldprivate')
        await sleep(400)
        await cmd('im open imfield_private IMFieldA', 550)
        verify('Menu permission', opens === a.opens.length)
    })
    await group('close and reload', async () => {
        const body = `title: Before
layout: ["X"]
icons:
  X:
    display: {material: CLOCK}
    actions:
      left: |-
        tell "guard-start"
        wait 1s
        tell "guard-end"
        menu close
`
        await edit('delayed', body)
        await open(a, 'imfield_delayed')
        const id = a.currentWindow.id
        await edit('delayed', body.replace('Before','After'))
        verify('Reload keep', title(a) === 'Before' && a.currentWindow.id === id)
        const n = a.messages.length
        await click(a, 0, 0, 0, 120)
        await click(a, 0, 0, 0, 120)
        verify('No reentry', a.messages.slice(n).filter(m => m.includes('guard-start')).length === 1)
        await close(a)
        await open(a, 'imfield_delayed')
        await sleep(1000)
        verify('Cancel delayed action', title(a) === 'After' && !a.messages.slice(n).some(m => m.includes('guard-end')))
    })
    await group('catalog trust', async () => {
        await clear()
        await cmd('essentials:eco set IMFieldA 1000', 500)
        const start = log.length
        await open(a, 'buy', 'with material minecraft:diamond with buy 1')
        await click(a, 22, 0, 1)
        await close(a)
        verify('Tampered offer', await count('diamond') === 0 && await balance() === 1000 &&
            !log.slice(start).some(line => line.includes('NullPointerException')))
    })
}
