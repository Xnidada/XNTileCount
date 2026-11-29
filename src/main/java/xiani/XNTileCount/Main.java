package xiani.XNTileCount;

import java.util.logging.Logger;
import org.bukkit.ChatColor;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {
    private final String prefix = ChatColor.WHITE + "[" + ChatColor.AQUA + "XNTileCount" + ChatColor.WHITE + "] ";
    private Metrics metrics;

    @Override
    public void onEnable() {
        PluginCommand command = getCommand("xntc");
        if (command == null) {
            getLogger().severe("命令 xntc 未在 plugin.yml 中注册，插件无法正常工作。");
            return;
        }
        SelectionStore selections = new SelectionStore();
        command.setExecutor(new CommandTC(this, selections));
        getServer().getPluginManager().registerEvents(new SelectionListener(selections), this);
        metrics = new Metrics(this, 35740);
        getLogger().info(prefix + ChatColor.GREEN + "插件已加载。");
    }

    @Override
    public void onDisable() {
        if (metrics != null) {
            metrics.shutdown();
        }
        Logger logger = getLogger();
        logger.info(prefix + ChatColor.RED + "插件已卸载。");
    }
}
