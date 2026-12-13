module.exports = function createChecks({ a, b, close, say, log }) {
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

    const errorsSince = (n) =>
        log
            .slice(n)
            .filter((l) => l.includes('[InterMenu] InterMenu [') || l.includes('ERROR]'))
            .join(' ')

    return { cases, verify, group, errorsSince }
}
