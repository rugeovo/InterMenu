package github.rugeovo.intermenu.api.event;

import github.rugeovo.intermenu.api.MenuSession;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;

/** 去重后、菜单脚本之前触发。取消会阻止原版移动和本次菜单动作。icon 在非图标位置为 null。 */
public final class MenuClickEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final MenuSession session;
    private final int rawSlot;
    private final Character icon;
    private final ClickType click;
    private final InventoryAction action;
    private boolean cancelled;

    public MenuClickEvent(Player player, MenuSession session, int rawSlot, Character icon, ClickType click, InventoryAction action) {
        this.player = player;
        this.session = session;
        this.rawSlot = rawSlot;
        this.icon = icon;
        this.click = click;
        this.action = action;
    }

    public Player getPlayer() { return player; }
    public MenuSession getSession() { return session; }
    public int getRawSlot() { return rawSlot; }
    public Character getIcon() { return icon; }
    public ClickType getClick() { return click; }
    public InventoryAction getAction() { return action; }

    @Override public boolean isCancelled() { return cancelled; }
    @Override public void setCancelled(boolean value) { cancelled = value; }

    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
