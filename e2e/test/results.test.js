const assert = require('node:assert/strict')
const test = require('node:test')
const evaluateResults = require('../support/results')

const checks = [{ name: 'open' }, { name: 'close' }]
const open = { name: 'open', ok: true, detail: 'shown' }
const close = { name: 'close', ok: true, detail: 'closed' }

test('the checklist defines the count and order', () => {
    const report = evaluateResults(checks, [close, open])
    assert.equal(report.ok, true)
    assert.equal(report.passed, 2)
    assert.deepEqual(report.results.map((entry) => entry.detail), ['shown', 'closed'])
})

test('missing, duplicate, failed and unexpected cases fail the run', () => {
    assert.equal(evaluateResults(checks, [open]).ok, false)
    assert.equal(evaluateResults(checks, [open, close, open]).ok, false)
    assert.equal(evaluateResults(checks, [open, { ...close, ok: false }]).ok, false)
    assert.equal(evaluateResults(checks, [open, close, { name: 'unknown' }]).ok, false)
})

test('an empty or duplicated checklist is invalid', () => {
    assert.throws(() => evaluateResults([], []))
    assert.throws(() => evaluateResults([checks[0], checks[0]], [open]))
})
