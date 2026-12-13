module.exports = async ({ group, verify, a, cmd, chatOpen, click, title, item, label, sleep }) => {
    await group('InterMenu public API', async () => {
        const probe = async (step) => {
            const lines = await cmd(`improbe ${step} ${a.username}`, 500)
            return lines.some((line) => line.includes(`API-PROBE ${step} true`))
        }
        verify('API service', await probe('lookup'), 'menu, item, duplicate registration, missing and cancelled open')
        await cmd('im reload', 850)
        await chatOpen(a, '/imdemo')
        verify('API menu', title(a) === 'InterMenu Demo' && item(a, 4)?.name === 'nether_star' &&
            label(a, 4) === 'Count 0', title(a) + ' ' + label(a, 4))
        const start = a.messages.length
        await click(a, 4)
        const session = await probe('session')
        verify('API click', session && label(a, 4) === 'Count 1' &&
            !a.messages.slice(start).some((line) => line.includes('Fallback action')), label(a, 4))
        const replaced = await probe('replace')
        await sleep(1200)
        verify('API isolation', replaced && label(a, 4) === 'Count 7', label(a, 4))
        const cleanup = await probe('cleanup')
        verify('API cleanup', cleanup && !a.currentWindow, 'owner disable and re-registration')
    })
}
