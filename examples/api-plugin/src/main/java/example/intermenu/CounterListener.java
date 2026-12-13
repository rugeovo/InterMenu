package example.intermenu;

import github.rugeovo.intermenu.api.MenuSession;
import github.rugeovo.intermenu.api.event.MenuClickEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

final class CounterListener implements Listener {
    private final String menuId;

    CounterListener(String menuId) {
        this.menuId = menuId;
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(MenuClickEvent event) {
        MenuSession session = event.getSession();
        if (!menuId.equals(session.getMenuId()) || !Character.valueOf('S').equals(event.getIcon())) return;
        event.setCancelled(true);
        int count = ((Number) session.getVariable("count").orElse(0)).intValue();
        session.setVariable("count", count + 1);
        session.update(event.getRawSlot());
    }
}
