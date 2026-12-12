const fs = require('node:fs')
const path = require('node:path')
const checks = require('./checks.json')

function escapeHtml(value) {
    return String(value).replaceAll('&', '&amp;').replaceAll('<', '&lt;').replaceAll('>', '&gt;')
}

module.exports = function report(folder, cases) {
    const results = checks.map(({ name, label }, index) => {
        const matches = cases.filter((entry) => entry.name === name)
        const detail = matches.length === 1 ? matches[0].detail : '未执行或重复执行'
        return { id: index + 1, name, label, ok: matches.length === 1 && matches[0].ok, detail }
    })
    const errors = cases.filter((entry) => !checks.some((check) => check.name === entry.name))
    const passed = results.filter((entry) => entry.ok).length
    const rows = results
        .map(
            (entry) => `
    <tr><td>${entry.id}</td><td>${escapeHtml(entry.label)}</td>
    <td class="${entry.ok ? 'pass' : 'fail'}">${entry.ok ? '通过' : '失败'}</td>
    <td>${escapeHtml(entry.detail)}</td></tr>`,
        )
        .join('')
    fs.writeFileSync(path.join(folder, 'field-cases.json'), JSON.stringify(results, null, 2))
    fs.writeFileSync(
        path.join(folder, 'index.html'),
        `<!doctype html>
    <html lang="zh-CN"><meta charset="utf-8"><title>InterMenu 回归结果</title>
    <style>body{font:16px/1.55 system-ui;margin:3vw;color:#233247}table{border-collapse:collapse;width:100%;table-layout:fixed}
    td,th{padding:10px;text-align:left;border-bottom:1px solid #ddd;overflow-wrap:anywhere}
    .pass{color:#067548}.fail{color:#be2334}tr:nth-child(even){background:#f6f8fc}</style>
    <h1>InterMenu · ${passed} / ${checks.length} 通过</h1>
    <p>Paper 1.21.11 · Mineflayer · ${new Date().toLocaleString('zh-CN')}</p>
    ${errors.map((e) => '<p class="fail">' + escapeHtml(e.name + ' ' + e.detail) + '</p>').join('')}
    <table><tr><th width="5%">序号</th><th width="30%">检查点</th><th width="8%">结果</th><th>实测记录</th></tr>${rows}</table></html>`,
    )
    return checks.length === 56 && passed === 56 && errors.length === 0
}
