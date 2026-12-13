const path = require('node:path')

const project = path.resolve(__dirname, '..', '..')
const template = path.resolve(process.env.INTERMENU_TEMPLATE || path.join(project, '..', '测试服'))
const folder = path.join(project, 'build', 'field-paper-1.21.4')
const reports = path.join(project, 'build', 'reports', 'field-' + Date.now())
const plugins = path.join(folder, 'plugins')
const menus = path.join(plugins, 'InterMenu', 'menus')
const port = 25671

const base = 'paper-1.21.4-232.jar'
module.exports = { project, template, folder, reports, plugins, menus, port, base }
