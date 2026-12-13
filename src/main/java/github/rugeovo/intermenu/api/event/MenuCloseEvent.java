package github.rugeovo.intermenu.api.event;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** 箱子窗口关闭时触发，变量为关闭脚本执行前的快照。 */
public final class MenuCloseEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final String menuId;
    private final Map<String, Object> variables;
    private final boolean switchingToInput;

    public MenuCloseEvent(Player player, String menuId, Map<String, Object> variables, boolean switchingToInput) {
        this.player = player;
        this.menuId = menuId;
        this.variables = Collections.unmodifiableMap(new LinkedHashMap<>(variables));
        this.switchingToInput = switchingToInput;
    }

    public Player getPlayer() { return player; }
    public String getMenuId() { return menuId; }
    public Map<String, Object> getVariables() { return variables; }
    public boolean isSwitchingToInput() { return switchingToInput; }

    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
