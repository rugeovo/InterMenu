package github.rugeovo.intermenu.api.extension;

import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/** 占位符可在窗口展示前或构建无玩家绑定的物品时执行。 */
public final class PlaceholderRequest {
    private final String arguments;
    private final Player player;
    private final String menuId;
    private final Character icon;
    private final Map<String, Object> variables;

    public PlaceholderRequest(String arguments, Player player, String menuId, Character icon, Map<String, ?> variables) {
        this.arguments = arguments;
        this.player = player;
        this.menuId = menuId;
        this.icon = icon;
        this.variables = Collections.unmodifiableMap(new LinkedHashMap<>(variables));
    }

    public String getArguments() { return arguments; }
    public Optional<Player> getPlayer() { return Optional.ofNullable(player); }
    public Optional<String> getMenuId() { return Optional.ofNullable(menuId); }
    public Optional<Character> getIcon() { return Optional.ofNullable(icon); }
    public Map<String, Object> getVariables() { return variables; }
}
