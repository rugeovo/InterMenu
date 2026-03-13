package github.rugeovo.intermenu.menu.data

/**
 * 执行的动作 Kether 语句类型
 *
 * 使用 Map 存储不同点击类型对应的 Kether 脚本
 *
 * 支持的 key:
 * - "all": 无论什么动作都会执行的 Kether 脚本
 * - "left": 左键点击执行的 Kether 脚本
 * - "right": 右键点击执行的 Kether 脚本
 * - "shift_left": Shift+左键点击执行的 Kether 脚本
 * - "shift_right": Shift+右键点击执行的 Kether 脚本
 * - "middle": 中键点击执行的 Kether 脚本
 */
typealias Actions = Map<String, String>
