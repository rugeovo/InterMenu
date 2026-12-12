const path = require('node:path')
const fs = require('node:fs')
module.exports = async ({
    a,
    b,
    cmd,
    log,
    join,
    click,
    close,
    open,
    txt,
    title,
    item,
    label,
    summary,
    say,
    until,
    sleep,
    menus,
    reports,
}) => {
    const cases = []
    const verify = (name, ok, detail = '') => {
        cases.push({ name, ok: !!ok, detail: String(detail) })
        say(ok ? 'PASS' : 'FAIL', name, '|', detail)
    }
    const group = async (name, f) => {
        say('-----', name)
        try {
            await f()
        } catch (e) {
            verify(name, false, e.message)
            say(e.stack)
        }
        for (const p of [a, b]) if (!p.offline) await close(p)
        if (a.offline) throw Error('client A disconnected')
    }
    async function chatOpen(p, command) {
        const n = p.opens.length
        p.chat(command)
        await until(() => p.opens.length > n, 'chat ' + command)
        await sleep(190)
    }
    const menuFile = (name) => path.join(menus, 'imfield_' + name + '.yml')
    const files = ['hot', 'new', 'slow', 'pages', 'input', 'plain', 'del', 'rebind', 'brokenrecipe', 'clickprobe'].map(menuFile)
    async function edit(name, body) {
        fs.writeFileSync(menuFile(name), body)
        await sleep(900)
    }
    async function clear() {
        await close(a)
        await cmd(`minecraft:clear ${a.username}`)
        a.setQuickBarSlot(8)
        await sleep(275)
    }
    async function give(name, count) {
        await cmd(`minecraft:give ${a.username} minecraft:${name} ${count}`, 440)
    }
    async function count(name) {
        const lines = await cmd(`minecraft:data get entity ${a.username} Inventory`, 360)
        const data = lines.find((l) => l.includes('entity data') || l.includes('实体数据'))
        if (!data) throw Error('Inventory unavailable: ' + lines.join(' / '))
        say('AUTHORITATIVE', data.slice(0, 560))
        const stacks = data.match(/\{[^{}]*\}/g) || []
        return stacks
            .filter((m) => m.includes(`"minecraft:${name}"`))
            .reduce((n, m) => n + Number(m.match(/count:\s*(\d+)/)?.[1] || 1), 0)
    }
    async function balance() {
        const lines = await cmd('papi parse ' + a.username + ' FIELD:%vault_eco_balance%')
        const data = lines.find((l) => l.includes('FIELD:'))
        say('BALANCE', data)
        const amount = Number(data?.split('FIELD:')[1]?.replaceAll(',', ''))
        if (!Number.isFinite(amount)) throw Error('Economy unavailable')
        return amount
    }
    async function transfer(name, ...slots) {
        const w = a.currentWindow
        const from = w.slots.findIndex((it, i) => i >= w.inventoryStart && it?.name === name)
        if (from === -1)
            throw Error(
                `No ${name} in inventory ` +
                    w.slots
                        .slice(w.inventoryStart)
                        .map((i) => i?.name)
                        .join('/'),
            )
        say('Selected hotbar index', a.quickBarSlot, 'source index', from - w.inventoryStart - 27)
        await click(a, from, 0, 0, 235)
        for (let i = 0; i < slots.length; i++) await click(a, slots[i], i + 1 < slots.length ? 1 : 0, 0, 230)
        say('PLACEMENT', summary(a))
        if (slots.some((i) => item(a, i)?.name !== name)) throw Error('Test fixture placement failed')
    }
    const errorsSince = (n) =>
        log
            .slice(n)
            .filter((l) => l.includes('[InterMenu] InterMenu [') || l.includes('ERROR]'))
            .join(' ')
    try {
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
        await group('main hand', async () => {
            await clear()
            await give('stone', 4)
            a.setQuickBarSlot(0)
            await sleep(350)
            say((await cmd('minecraft:data get entity IMFieldA SelectedItemSlot')).join(' '))
            await open(a, 'CraftingMenu')
            await click(a, 72)
            await click(a, 10)
            const hand1 = item(a, 10)?.count || 0,
                own1 = await count('stone')
            await close(a)
            a.setQuickBarSlot(8)
            await sleep(350)
            say((await cmd('minecraft:data get entity IMFieldA SelectedItemSlot')).join(' '))
            await open(a, 'CraftingMenu')
            await click(a, 72)
            await click(a, 10)
            const hand2 = item(a, 10)?.count || 0,
                own2 = await count('stone')
            verify(
                'Selected-slot control',
                hand1 === 0 && own1 === 4 && hand2 === 4 && own2 === 0,
                `same slot 0: selected=0 inventory/menu ${own1}/${hand1}, selected=8 inventory/menu ${own2}/${hand2}`,
            )
        })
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
            const original = fs.readFileSync(path.join(menus, 'online_players.yml'), 'utf8')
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
        await group('uncapped shift dispatch', async () => {
            const buy = fs.readFileSync(path.join(menus, 'shop', 'buy.yml'), 'utf8')
            const probe = buy
                .replace(/^    cooldown: .*$/gm, '')
                .replace('clickEvent.setCancelled(true)', 'clickEvent.setCancelled(true)\n      player.sendMessage("dispatch-" + Java.type("java.lang.System").identityHashCode(clickEvent))')
                .replace('shift_left: |-', 'shift_left: |-\n        tell "shift-action"')
            await edit('clickprobe', probe)
            await clear()
            await cmd('essentials:eco set IMFieldA 1000', 550)
            await open(a, 'imfield_clickprobe', 'with material minecraft:diamond with buy 100')
            const start = a.messages.length
            const client = a._client
            const write = client.write
            let packets = 0
            client.write = function (name, data) {
                if (name === 'window_click') {
                    packets++
                    say('OUTGOING', name, data.windowId, data.stateId, data.slot, data.mode)
                }
                return write.apply(this, arguments)
            }
            try {
                await click(a, 22, 0, 1, 700)
            } finally {
                client.write = write
            }
            const messages = a.messages.slice(start)
            const events = messages.filter(m => m.includes('dispatch-'))
            const actions = messages.filter(m => m.includes('shift-action'))
            const money = await balance()
            const goods = await count('diamond')
            verify(
                'Uncapped shift dispatch',
                packets === 1 && events.length === 1 && actions.length === 1 && money === 900 && goods === 1,
                'packets=' + packets + ', events=' + events + ', actions=' + actions.length + ', balance=' + money + ', diamonds=' + goods,
            )
        })
        await group('shift purchase replay', async () => {
            // Replay the 17 ms / 46 ms intervals captured from the Fabric client.
            // Count menu callbacks independently from actions, without an icon cooldown.
            const buy = fs.readFileSync(path.join(menus, 'shop', 'buy.yml'), 'utf8')
            const probe = buy
                .replace('clickEvent.setCancelled(true)', 'clickEvent.setCancelled(true)\n      player.sendMessage("probe-event-" + clickEvent.getClick().name())')
                .replace('shift_left: |-', 'shift_left: |-\n        tell "probe-action"')
            await edit('clickprobe', probe)
            await clear()
            await cmd('essentials:eco set IMFieldA 1000', 550)
            await open(a, 'imfield_clickprobe', 'with material minecraft:diamond with buy 100')
            const start = a.messages.length
            await click(a, 22, 0, 1, 17)
            await click(a, 22, 0, 1, 46)
            await click(a, 22, 0, 1, 600)
            const messages = a.messages.slice(start)
            const events = messages.filter(m => m.includes('probe-event-SHIFT_LEFT')).length
            const actions = messages.filter(m => m.includes('probe-action')).length
            const money = await balance()
            const goods = await count('diamond')
            verify(
                'Shift purchase replay',
                events === 1 && actions === 1 && money === 900 && goods === 1,
                `sent=3, menu callbacks=${events}, actions=${actions}, balance=${money}, diamonds=${goods}`,
            )
            await click(a, 22, 0, 1, 600)
            await close(a)
            const end = await balance()
            const total = await count('diamond')
            verify('Shift purchase later', end === 800 && total === 2, `balance=${end}, diamonds=${total}`)
        })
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
        await group('catalog safeguards', async () => {
            await clear()
            await give('stone', 4)
            await open(a, 'CraftingCatalog')
            await click(a, 54)
            await click(a, 11)
            const protectedSlot = !item(a, 11)
            await close(a)
            const kept = await count('stone')
            verify('Read-only catalog', protectedSlot && kept === 4, 'stone returned: ' + kept)

            const catalog = fs.readFileSync(path.join(menus, 'craftingRecipe', 'CraftingCatalog.yml'), 'utf8')
            await edit('brokenrecipe', catalog.replace('minecraft:diamond', 'minecraft:missing_ingredient'))
            await open(a, 'imfield_brokenrecipe')
            const previous = a.currentWindow.id
            const start = a.messages.length
            await click(a, 10, 1)
            const feedback = a.messages.slice(start).join(' ')
            verify('Invalid ingredient', a.currentWindow?.id === previous && feedback.includes('配方'), feedback)
        })
        await group('craft from catalog', async () => {
            await clear()
            await give('diamond', 2)
            await give('stone', 2)
            await open(a, 'CraftingCatalog')
            const base = item(a, 10)?.name
            const k = log.length
            await click(a, 10, 0, 0, 590)
            const recipe = [10, 11, 19, 30].map((i) => item(a, i)?.name).join(','),
                product = item(a, 24)?.name
            verify(
                'CraftingCatalog display',
                recipe === 'diamond,stone,stone,diamond' && !!product && base !== 'stone',
                `recipe ${recipe} product ${product} base ${base} ` + errorsSince(k),
            )
            if (!item(a, 40)) throw Error('Return missing')
            await click(a, 40)
            await click(a, 10, 1)
            if (title(a) !== '合成菜单') throw Error('Crafting window missing')
            const chat = a.messages.length
            await click(a, 22)
            verify(
                'Empty craft rejected',
                !item(a, 24) && a.messages.slice(chat).some((s) => s.includes('请放置')),
                a.messages.slice(chat).join(' '),
            )
            await transfer('diamond', 10, 30)
            await transfer('stone', 11, 19)
            await click(a, 22, 0, 0, 720)
            const result = item(a, 24)?.name,
                consumed = ![10, 11, 19, 30].some((i) => item(a, i))
            say('CRAFT RESULT', summary(a))
            await close(a)
            const returned = a.inventory.items().map((i) => i.name + '*' + i.count)
            const inventory = (await cmd('minecraft:data get entity IMFieldA Inventory')).join(' ')
            verify(
                'Crafting result',
                inventory.includes('default:topaz') &&
                    !!product &&
                    result === product &&
                    consumed &&
                    returned.includes(product + '*1') &&
                    returned.length === 1,
                `default:topaz=${inventory.includes('default:topaz')}, result: ${result}, consumed: ${consumed}, inventory: ${returned} ` +
                    errorsSince(k),
            )
        })
        await group('no output space', async () => {
            await clear()
            await give('dirt', 7)
            await cmd('minecraft:give IMFieldA minecraft:leather_boots[minecraft:enchantments={"minecraft:unbreaking":2}] 1')
            await open(a, 'Exorcism')
            await transfer('dirt', 37, 38, 39, 40, 41, 42, 43)
            await transfer('leather_boots', 13)
            await click(a, 16)
            await close(a)
            const info = (await cmd('minecraft:data get entity IMFieldA Inventory')).join(' ')
            verify(
                'Full output',
                info.includes('unbreaking') && !info.includes('enchanted_book') && (await count('dirt')) === 7,
                info,
            )
        })
        await group('occupied output', async () => {
            await clear()
            await give('dirt', 5)
            await cmd('minecraft:give IMFieldA minecraft:leather_boots[minecraft:enchantments={"minecraft:unbreaking":2}] 1')
            await open(a, 'Exorcism')
            await transfer('dirt', 37)
            await transfer('leather_boots', 13)
            await click(a, 16)
            await click(a, 16)
            const state = summary(a)
            const kept = item(a, 37)?.name === 'dirt' && item(a, 38)?.name === 'enchanted_book' && !item(a, 39)
            await close(a)
            verify('Occupied output', kept && (await count('dirt')) === 5, state)
        })
        await group('remove enchant', async () => {
            await clear()
            await cmd(
                'minecraft:give IMFieldA minecraft:leather_boots[minecraft:enchantments={"minecraft:unbreaking":2}] 1',
                510,
            )
            await open(a, 'Exorcism')
            await transfer('leather_boots', 13)
            const n = log.length
            await click(a, 16, 0, 0, 750)
            say('AFTER ENCHANT', summary(a))
            const book = item(a, 37)?.name
            await close(a)
            const lines = await cmd('minecraft:data get entity IMFieldA Inventory')
            const info = lines.find((l) => l.includes('entity data')) || ''
            verify(
                'Exorcism book and boots',
                book === 'enchanted_book' &&
                    info.includes('minecraft:leather_boots') &&
                    info.includes('minecraft:enchanted_book') &&
                    info.includes('stored_enchantments') &&
                    /unbreaking.?:\s*2/.test(info) &&
                    !info.includes('"minecraft:enchantments"'),
                info.slice(0, 620) + ' ' + errorsSince(n),
            )
        })
        await group('delete comparison', async () => {
            const doc = (title, alias) =>
                `title: '${title}'\nlayout: ["X"]\nicons:\n  X:\n    display: {material: PAPER}\n` +
                (alias ? `bindings:\n  commands: [${alias}]\n` : '')
            await edit('del', doc('NoCommand'))
            await open(a, 'imfield_del')
            fs.unlinkSync(menuFile('del'))
            await sleep(960)
            verify('Delete without binding closes', !a.currentWindow, summary(a))
            await close(a)
            await edit('del', doc('WithCommand', 'fielddrop'))
            await chatOpen(a, '/fielddrop')
            const n = log.length
            fs.unlinkSync(menuFile('del'))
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
layout: ["AA"]
bindings:
  commands: [fieldmenu]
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
            fs.renameSync(menuFile('hot'), menuFile('new'))
            await sleep(950)
            await chatOpen(a, '/fieldmenu')
            verify('Rename keeps route', title(a) === 'FieldThree', title(a))
            fs.unlinkSync(menuFile('new'))
            await sleep(850)
        })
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
    } finally {
        for (const file of files) if (fs.existsSync(file)) fs.unlinkSync(file)
        await sleep(700)
        if (!require('./report')(reports, cases)) process.exitCode = 1
        say('CHECKS', cases.filter((c) => c.ok).length, '/', cases.length)
    }
}
