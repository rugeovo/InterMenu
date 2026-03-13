package github.rugeovo.intermenu.menu

import taboolib.module.ui.MenuHolder
import taboolib.module.ui.type.Chest

class CustomMenuHolder(
    menu: Chest,              // 传递给父类的 Chest 菜单
    val chestMenu: ChestMenu  // 额外存储我们的 ChestMenu 实例
) : MenuHolder(menu)