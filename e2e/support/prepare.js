const fs = require('node:fs')
const path = require('node:path')
const { project, template, folder, reports, plugins, menus, port, base } = require('./environment')

function stage(src, dst) {
    const stat = fs.lstatSync(src)
    if (stat.isDirectory()) {
        fs.mkdirSync(dst, { recursive: true })
        for (const child of fs.readdirSync(src)) stage(path.join(src, child), path.join(dst, child))
    } else if (stat.isFile() && (!fs.existsSync(dst) || fs.statSync(dst).size !== stat.size)) {
        fs.mkdirSync(path.dirname(dst), { recursive: true })
        fs.copyFileSync(src, dst)
    }
}

module.exports = function prepare(say) {
    fs.mkdirSync(plugins, { recursive: true })
    // Never copy another Minecraft version's world, patched server or Mojang jar.
    const localJar = path.join(folder, base)
    if (!fs.existsSync(localJar)) stage(path.join(template, base), localJar)
    const sha = require('node:crypto').createHash('sha256').update(fs.readFileSync(localJar)).digest('hex')
    if (sha !== '5ee4f542f628a14c644410b08c94ea42e772ef4d29fe92973636b6813d4eaffc')
        throw Error('Unexpected Paper 1.21.4 build 232 checksum')
    for (const name of [
        'eula.txt',
        'libraries',
        'cache/taboolib',
        'plugins/PlaceholderAPI-2.12.3.jar',
        'plugins/EssentialsX-2.21.0.jar',
        'plugins/Vault.jar',
        'plugins/CMILib1.6.1.4.jar',
        'plugins/ProtocolLib.jar',
        'plugins/craft-engine-paper-plugin-26.11.jar',
        'plugins/CraftEngine/libs',
        'plugins/PlaceholderAPI/expansions/Expansion-player.jar',
        'plugins/PlaceholderAPI/expansions/Expansion-vault.jar',
        'plugins/PlaceholderAPI/expansions/Expansion-server.jar',
    ]) {
        const cached = path.join(project, 'build', 'field-dependencies', path.basename(name))
        const from = name === 'plugins/EssentialsX-2.21.0.jar' && fs.existsSync(cached) ? cached : path.join(template, name)
        const to = path.join(folder, name)
        if (['libraries', 'cache/taboolib'].includes(name) && !fs.existsSync(from)) continue
        say('Staging', name)
        stage(from, to)
    }
    if (fs.existsSync(path.dirname(menus)))
        fs.renameSync(path.dirname(menus), path.join(reports, 'previous-config'))
    fs.mkdirSync(path.dirname(menus), { recursive: true })
    const settings = fs.readFileSync(path.resolve(__dirname, '../../src/main/resources/config.yml'), 'utf8')
    fs.writeFileSync(path.join(path.dirname(menus), 'config.yml'), settings.replace('install_examples: false', 'install_examples: true'))
    // Allow Essentials overdrafts and TPA, never OP or intermenu.open.
    fs.writeFileSync(
        path.join(folder, 'permissions.yml'),
        'intermenu.field:\n  default: true\n  children:\n    essentials.eco.loan: true\n    essentials.tpa: true\n    essentials.tpaccept: true\n    essentials.tpdeny: true\n',
    )
    fs.writeFileSync(
        path.join(folder, 'server.properties'),
        `server-ip=127.0.0.1
server-port=${port}
online-mode=false
enforce-secure-profile=false
level-name=intermenu_lab
level-type=minecraft:flat
generator-settings={"biome":"minecraft:plains","layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}]}
generate-structures=false
spawn-protection=0
gamemode=survival
difficulty=peaceful
enable-rcon=false
enable-query=false
view-distance=3
simulation-distance=3
max-players=6
pause-when-empty-seconds=-1
motd=InterMenu local field test
`,
    )
    fs.mkdirSync(path.join(plugins, 'bStats'), { recursive: true })
    fs.writeFileSync(path.join(plugins, 'bStats', 'config.yml'), 'enabled: false\n')
}
