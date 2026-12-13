package github.rugeovo.intermenu.api.event;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

/** 文件菜单发布完成后的差异。保留上一版本的错误文件不计为更新。 */
public final class MenusReloadedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final Set<String> added;
    private final Set<String> updated;
    private final Set<String> removed;

    public MenusReloadedEvent(Set<String> added, Set<String> updated, Set<String> removed) {
        this.added = Collections.unmodifiableSet(new LinkedHashSet<>(added));
        this.updated = Collections.unmodifiableSet(new LinkedHashSet<>(updated));
        this.removed = Collections.unmodifiableSet(new LinkedHashSet<>(removed));
    }

    public Set<String> getAdded() { return added; }
    public Set<String> getUpdated() { return updated; }
    public Set<String> getRemoved() { return removed; }

    @Override public HandlerList getHandlers() { return HANDLERS; }
    public static HandlerList getHandlerList() { return HANDLERS; }
}
