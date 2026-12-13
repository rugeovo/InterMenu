// checks.json 决定检查范围和报告顺序，每个名称必须恰好声明和执行一次。
module.exports = function evaluateResults(checks, cases) {
    const expected = new Set(checks.map((check) => check.name))
    if (expected.size === 0 || expected.size !== checks.length) {
        throw Error('检查清单不能为空或包含重复名称')
    }

    const byName = Map.groupBy(cases, (entry) => entry.name)
    const results = checks.map(({ name, label }, index) => {
        const matches = byName.get(name)
        const entry = matches?.length === 1 ? matches[0] : null
        return {
            id: index + 1,
            name,
            label,
            ok: entry?.ok === true,
            detail: entry ? entry.detail : '未执行或重复执行',
        }
    })
    const errors = cases.filter((entry) => !expected.has(entry.name))
    const passed = results.filter((entry) => entry.ok).length
    return { results, errors, passed, ok: passed === checks.length && errors.length === 0 }
}
