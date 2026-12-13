// Normal survival inventory gestures that Mineflayer does not model, e.g. offhand and drag.
// Run only on the isolated, loopback smoke server. Verify final inventory on the server.
const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const {setTimeout: sleep} = require('node:timers/promises')

module.exports = async function gestures({client, menus, command, until}) {
    const filename = path.join(menus, 'gestures.yml')
    fs.writeFileSync(filename, [
        'title: Gestures', 'layout: ["    X    "]', 'bindings: {commands: [imgestures]}',
        'icons:', '  X:', '    display: {material: STONE}', ''
    ].join('\n'))
    let stateId, slots
    function onItems(p) {
        if (p.windowId === client.window) {
            slots = p.items
            stateId = p.stateId
        }
    }
    function onSlot(p) {
        if (p.windowId === client.window) stateId = p.stateId
    }
    client.on('window_items', onItems)
    client.on('set_slot', onSlot)
    const empty = {itemCount:0}
    const name = client.username
    async function click(slot, mouseButton, mode, cursorItem = empty, changes = []) {
        client.write('window_click', {
            windowId:client.window, stateId, slot, mouseButton, mode, cursorItem,
            changedSlots:changes.map(([location,item])=>({location,item}))
        })
        await sleep(140)
    }
    async function check(label, action) {
        slots = null
        client.chat('/imgestures')
        await until(()=>slots?.[4]?.itemCount===1 && slots?.[36]?.itemCount===4,'Gesture fixture '+label,6000)
        const window = client.window
        const stack = slots[36]
        assert.equal(stack.itemId,slots[4].itemId)
        await action(stack)
        assert.equal(client.window,window,label)
        client.write('close_window',{windowId:window})
        client.window = null
        await sleep(260)
        const lines = await command('minecraft:data get entity '+name+' Inventory')
        const data = lines.split('\n').find(l=>l.includes('entity data')||l.includes('实体数据'))
        assert.ok(data,lines)
        const stacks = data.match(/\{[^{}]*\}/g)||[]
        assert.equal(stacks.length,2,data)
        assert.ok(stacks.some(s=>s.includes('minecraft:stone') && /count: 4\b/.test(s)),data)
        assert.ok(stacks.some(s=>s.includes('minecraft:paper') && /count: 2\b/.test(s) && s.includes('Slot: -106b')),data)
        console.log('PASS gesture',label)
    }
    try {
        await command('minecraft:gamemode survival '+name)
        await command('minecraft:clear '+name)
        await command('minecraft:item replace entity '+name+' hotbar.0 with minecraft:stone 4')
        await command('minecraft:item replace entity '+name+' weapon.offhand with minecraft:paper 2')
        await check('hotbar',stack=>click(4,0,2,empty,[[4,stack],[36,slots[4]]]))
        await check('offhand',()=>click(4,40,2))
        await check('drop',()=>click(4,0,4,empty,[[4,empty]]))
        await check('double collect',async stack=>{
            await click(36,0,0,stack,[[36,empty]])
            await click(36,0,6,{...stack,itemCount:5},[[4,empty]])
        })
        await check('drag',async stack=>{
            await click(36,0,0,stack,[[36,empty]])
            await click(-999,0,5,stack)
            await click(1,1,5,stack)
            await click(2,1,5,stack)
            const half = {...stack,itemCount:2}
            await click(-999,2,5,empty,[[1,half],[2,half]])
        })
    } finally {
        client.off('window_items',onItems)
        client.off('set_slot',onSlot)
        fs.unlinkSync(filename)
        await command('minecraft:clear '+name)
    }
}
