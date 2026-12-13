package example.intermenu;

import github.rugeovo.intermenu.api.InterMenuAPI;
import github.rugeovo.intermenu.api.extension.Registration;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Objects;
import java.util.stream.Collectors;

public final class InterMenuExample extends JavaPlugin {
    @Override
    public void onEnable() {
        InterMenuAPI api = InterMenuAPI.get().orElseThrow(() -> new IllegalStateException("InterMenu unavailable"));
        if (api.getApiVersion() != 1) throw new IllegalStateException("Unsupported InterMenu API");

        api.registerItemProvider(this, "imdemo", (id, player) ->
            "counter:star".equals(id) ? new ItemStack(Material.NETHER_STAR) : null);
        api.registerPlaceholder(this, "imdemo", request ->
            String.valueOf(request.getVariables().getOrDefault(request.getArguments(), 0)));
        Registration menu = api.registerMenu(this, "counter", readMenu());
        getServer().getPluginManager().registerEvents(new CounterListener(menu.getKey()), this);

        Objects.requireNonNull(getCommand("imdemo")).setExecutor((sender, command, label, args) -> {
            if (!(sender instanceof Player)) return false;
            Player player = (Player) sender;
            api.openMenu(player, menu.getKey(), Collections.singletonMap("count", 0)).thenAccept(result -> {
                if (!result.isOpened()) player.sendMessage("InterMenu " + result.getStatus());
            });
            return true;
        });
    }

    private String readMenu() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                Objects.requireNonNull(getResource("counter.yml")), StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (java.io.IOException error) {
            throw new IllegalStateException("Cannot read counter.yml", error);
        }
    }
}
