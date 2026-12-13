const { reports } = require('./support/environment')
const windowInfo = require('./support/window')
const inventory = require('./support/inventory')
const createFixtures = require('./support/fixtures')
const createChecks = require('./support/checks')
const report = require('./report')

const scenarios = [
    require('./scenarios/api'),
    require('./scenarios/credit-limit'),
    require('./scenarios/main-hand'),
    require('./scenarios/commands'),
    require('./scenarios/online-players'),
    require('./scenarios/shift-click'),
    require('./scenarios/purchase'),
    require('./scenarios/sell'),
    require('./scenarios/material-return'),
    require('./scenarios/crafting'),
    require('./scenarios/enchantments'),
    require('./scenarios/reload'),
    require('./scenarios/delayed-open'),
    require('./scenarios/boundaries'),
    require('./scenarios/anvil'),
]

module.exports = async function runField(context) {
    const fixtures = createFixtures()
    const checks = createChecks(context)
    const shared = { ...context, ...windowInfo, ...fixtures, ...checks }
    const tools = { ...shared, ...inventory(shared) }
    try {
        for (const run of scenarios) await run(tools)
    } finally {
        await fixtures.cleanup()
        if (!report(reports, checks.cases)) process.exitCode = 1
        context.say('CHECKS', checks.cases.filter((c) => c.ok).length, '/', checks.cases.length)
    }
}
