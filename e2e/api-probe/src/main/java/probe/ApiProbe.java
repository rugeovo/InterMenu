package probe;

import github.rugeovo.intermenu.api.InterMenuAPI;
import github.rugeovo.intermenu.api.MenuSession;
import github.rugeovo.intermenu.api.OpenResult;
import github.rugeovo.intermenu.api.event.MenuCloseEvent;
import github.rugeovo.intermenu.api.event.MenuOpenEvent;
import github.rugeovo.intermenu.api.event.MenuPreOpenEvent;
import github.rugeovo.intermenu.api.event.MenusReloadedEvent;
import github.rugeovo.intermenu.api.extension.Registration;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Collections;
import java.util.concurrent.CompletableFuture;

/** 仅供隔离服运行，通过公开 API 检查示例插件的跨类加载器行为。 */
public final class ApiProbe extends JavaPlugin implements Listener {
    private static final String DEMO = "intermenuexample:counter";
    private InterMenuAPI api;
    private MenuSession first;
    private int opened;
    private int closed;
    private int reloads;
    private boolean block;

    @Override
    public void onEnable() {
        api = InterMenuAPI.get().orElseThrow(IllegalStateException::new);
        getServer().getPluginManager().registerEvents(this, this);
    }

    @EventHandler
    public void before(MenuPreOpenEvent event) {
        if (block && DEMO.equals(event.getMenuId())) event.setCancelled(true);
    }

    @EventHandler
    public void opened(MenuOpenEvent event) {
        if (DEMO.equals(event.getSession().getMenuId())) opened++;
    }

    @EventHandler
    public void closed(MenuCloseEvent event) {
        if (DEMO.equals(event.getMenuId()) && Integer.valueOf(1).equals(event.getVariables().get("count"))) closed++;
    }

    @EventHandler
    public void reloaded(MenusReloadedEvent event) {
        if (event.getUpdated().contains("shop") && !event.getRemoved().contains(DEMO)) reloads++;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof ConsoleCommandSender) || args.length != 2) return false;
        Player player = getServer().getPlayerExact(args[1]);
        if (player == null) return false;
        boolean passed;
        switch (args[0]) {
            case "lookup": passed = lookup(player); break;
            case "session": passed = session(player); break;
            case "replace": passed = replace(player); break;
            case "cleanup": passed = cleanup(player); break;
            default: return false;
        }
        sender.sendMessage("API-PROBE " + args[0] + " " + passed);
        return true;
    }

    private boolean lookup(Player player) {
        if (api.getApiVersion() != 1 || !api.getMenuIds().contains(DEMO) ||
            !api.getMenu(DEMO).get().getTitle().equals("InterMenu Demo") ||
            api.getItem("IMDEMO:counter:star", null).get().getType() != Material.NETHER_STAR) return false;
        try {
            api.registerItemProvider(this, "IMDEMO", (id, p) -> null);
            return false;
        } catch (IllegalArgumentException expected) {
            // 旧注册保持有效。
        }
        Registration old = api.registerPlaceholder(this, "probe_key", request -> "one");
        old.close();
        Registration replacement = api.registerPlaceholder(this, "probe_key", request -> "two");
        old.close();
        replacement.close();
        block = true;
        try {
            return api.openMenu(player, "missing_api_menu").getNow(null).getStatus() == OpenResult.Status.MENU_NOT_FOUND
                && api.openMenu(player, DEMO).getNow(null).getStatus() == OpenResult.Status.CANCELLED
                && !api.getSession(player).isPresent() && opened == 0;
        } finally {
            block = false;
        }
    }

    private boolean session(Player player) {
        first = api.getSession(player).get();
        return opened == 1 && reloads > 0 && first.isActive() && first.getPlayerId().equals(player.getUniqueId())
            && first.getVariables().get("count").equals(1) && !first.update(-1) && first.refresh('S');
    }

    private boolean replace(Player player) {
        Registration slow = api.registerMenu(this, "delay", "title: Wait\nlayout: [X]\nevents:\n  open: 'wait 1s'");
        try {
            CompletableFuture<OpenResult> waiting = api.openMenu(player, slow.getKey());
            if (waiting.isDone()) return false;
            OpenResult result = api.openMenu(player, DEMO, Collections.singletonMap("count", 7)).getNow(null);
            return result.isOpened() && waiting.getNow(null).getStatus() == OpenResult.Status.SUPERSEDED
                && opened == 2 && closed == 1 && !first.isActive() && !first.close()
                && !first.setVariable("count", 99) && !first.refresh()
                && result.getSession().get() == api.getSession(player).get();
        } finally {
            slow.close();
        }
    }

    private boolean cleanup(Player player) {
        Plugin example = getServer().getPluginManager().getPlugin("InterMenuExample");
        if (example == null || !example.getClass().getName().equals("example.intermenu.InterMenuExample")) return false;
        if (!api.getSession(player).get().close()) return false;
        getServer().getPluginManager().disablePlugin(example);
        if (api.getMenu(DEMO).isPresent() || api.getItem("imdemo:counter:star", player).isPresent()) return false;
        try (Registration ignored = api.registerPlaceholder(this, "imdemo", request -> "released")) {
            return !api.getSession(player).isPresent();
        }
    }
}
