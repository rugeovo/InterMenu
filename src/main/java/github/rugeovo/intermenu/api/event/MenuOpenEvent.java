package github.rugeovo.intermenu.api.event;

import github.rugeovo.intermenu.api.MenuSession;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** 窗口已展示，当前会话可用。 */
public final class MenuOpenEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final MenuSession session;

    public MenuOpenEvent(Player player, MenuSession session) {
        this.player = player;
        this.session = session;
    }

    public Player getPlayer() { return player; }
    public MenuSession getSession() { return session; }

    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
