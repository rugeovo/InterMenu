const nbt = require('prismarine-nbt')

const txt = (node) => {
    if (node == null) return ''
    if (typeof node === 'string') return node.replace(/§./g, '')
    if (Array.isArray(node)) return node.map(txt).join('')
    if (node.type && node.value != null) return txt(nbt.simplify(node))
    return txt(node.text) + txt(node.extra)
}

function title(b) {
    return txt(b.currentWindow?.title)
}

function item(b, i) {
    return b.currentWindow?.slots[i]
}

function label(b, i) {
    return txt(item(b, i)?.components?.find((c) => c.type === 'custom_name')?.data)
}

function summary(b) {
    const w = b.currentWindow
    return w
        ? `${w.id} ${w.type} [${title(b)}] ` +
              w.slots
                  .slice(0, w.inventoryStart)
                  .map((it, i) =>
                      it && !it.name.endsWith('_stained_glass_pane')
                          ? `${i}:${it.name}*${it.count}(${label(b, i)})`
                          : '',
                  )
                  .filter(Boolean)
                  .join(' ')
        : '(closed)'
}

module.exports = { title, item, label, summary }
