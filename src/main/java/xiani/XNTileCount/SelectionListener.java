package xiani.XNTileCount;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDamageEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

final class SelectionListener implements Listener {
    private final SelectionStore selections;
    private final String prefix = ChatColor.WHITE + "[" + ChatColor.AQUA + "XNTileCount" + ChatColor.WHITE + "] ";

    SelectionListener(SelectionStore selections) {
        this.selections = selections;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onPlayerInteract(PlayerInteractEvent event) {
        Action action = event.getAction();
        if (action != Action.LEFT_CLICK_BLOCK && action != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (event.getHand() != null && event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Player player = event.getPlayer();
        if (!isSelector(player)) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }
        event.setCancelled(true);
        event.setUseInteractedBlock(Event.Result.DENY);
        event.setUseItemInHand(Event.Result.DENY);

        if (action == Action.LEFT_CLICK_BLOCK) {
            selections.setFirst(player, block);
            player.sendMessage(prefix + ChatColor.GREEN + "已选择第一个点 " + format(block));
            return;
        }

        SelectionStore.Selection selection = selections.setSecond(player, block);
        if (selection == null) {
            player.sendMessage(prefix + ChatColor.RED + "请先在同一世界左键选择第一个点。");
            return;
        }
        player.sendMessage(prefix + ChatColor.GREEN + "已选择第二个点 " + format(block));
        player.sendMessage(prefix + ChatColor.YELLOW + "选区已完成，输入 /xntc 查询 TileEntity。");
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        selections.clear(event.getPlayer());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBlockDamage(BlockDamageEvent event) {
        if (isSelector(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = false)
    public void onBlockBreak(BlockBreakEvent event) {
        if (isSelector(event.getPlayer())) {
            event.setCancelled(true);
        }
    }

    private boolean isSelector(Player player) {
        ItemStack item = player.getInventory().getItemInMainHand();
        return player.hasPermission("XNTileCount.admin")
                && item != null && item.getType() == Material.STONE_HOE;
    }

    private String format(Block block) {
        return "[" + block.getX() + ", " + block.getY() + ", " + block.getZ() + "]";
    }
}
