package xiani.XNTileCount;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.ChatColor;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.block.BlockState;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

public final class CommandTC implements CommandExecutor {
    private static final Pattern COUNT_RANGE = Pattern.compile("(-?\\d+)\\s*-\\s*(-?\\d+)");
    private final String prefix = ChatColor.WHITE + "[" + ChatColor.AQUA + "XNTileCount" + ChatColor.WHITE + "] ";
    private final JavaPlugin plugin;
    private final SelectionStore selections;

    public CommandTC(JavaPlugin plugin, SelectionStore selections) {
        this.plugin = plugin;
        this.selections = selections;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("XNTileCount.admin")) {
            sender.sendMessage(prefix + ChatColor.RED + "你没有权限执行此命令！");
            return true;
        }
        if (args.length == 0) {
            if (!(sender instanceof Player)) {
                sendUsage(sender);
                return true;
            }
            Player player = (Player) sender;
            SelectionStore.Selection selection = selections.get(player);
            if (selection == null) {
                sender.sendMessage(prefix + ChatColor.YELLOW + "请先手持 STONE_HOE 左键和右键选择两个点。");
                return true;
            }
            outputSelection(player, selection);
            return true;
        }
        if (args.length > 3) {
            sendUsage(sender);
            return true;
        }

        World world = Bukkit.getWorld(args[0]);
        if (world == null) {
            sender.sendMessage(prefix + ChatColor.RED + "找不到世界：" + args[0]);
            return true;
        }

        List<int[]> tileRanges = null;
        if (args.length >= 2) {
            tileRanges = parseTileRanges(args[1]);
            if (tileRanges.isEmpty()) {
                sender.sendMessage(prefix + ChatColor.RED + "Tile范围格式错误，应为例如：100-500,800-1200");
                return true;
            }
        }

        CoordinateRange coordinateRange = null;
        if (args.length == 3) {
            try {
                coordinateRange = CoordinateRange.parse(args[2]);
            } catch (IllegalArgumentException exception) {
                sender.sendMessage(prefix + ChatColor.RED + exception.getMessage());
                return true;
            }
        }

        Map<Chunk, Integer> matchedChunks = new HashMap<Chunk, Integer>();
        for (Chunk chunk : world.getLoadedChunks()) {
            int matchedTileCount = 0;
            for (BlockState tile : chunk.getTileEntities()) {
                if (coordinateRange == null || coordinateRange.contains(tile.getX(), tile.getY(), tile.getZ())) {
                    matchedTileCount++;
                }
            }
            if (matchedTileCount > 0 && isInTileRange(matchedTileCount, tileRanges)) {
                matchedChunks.put(chunk, matchedTileCount);
            }
        }

        if (matchedChunks.isEmpty()) {
            sender.sendMessage(prefix + ChatColor.RED + "没有符合条件的区块或TileEntity！");
            return true;
        }

        List<Map.Entry<Chunk, Integer>> sorted = new ArrayList<Map.Entry<Chunk, Integer>>(matchedChunks.entrySet());
        sorted.sort((first, second) -> {
            int countCompare = Integer.compare(second.getValue(), first.getValue());
            if (countCompare != 0) {
                return countCompare;
            }
            int xCompare = Integer.compare(first.getKey().getX(), second.getKey().getX());
            return xCompare != 0 ? xCompare : Integer.compare(first.getKey().getZ(), second.getKey().getZ());
        });

        sender.sendMessage(prefix + ChatColor.AQUA + "====== XNTileCount TileEntity统计 ======" + ChatColor.RESET);
        if (coordinateRange != null) {
            sender.sendMessage(prefix + ChatColor.GRAY + "XYZ筛选范围 " + ChatColor.GREEN + coordinateRange);
        }
        for (Map.Entry<Chunk, Integer> entry : sorted) {
            Chunk chunk = entry.getKey();
            sender.sendMessage(prefix + ChatColor.GRAY + "区块 [" + ChatColor.GREEN + chunk.getX() + ChatColor.GRAY + ", "
                    + ChatColor.GREEN + chunk.getZ() + ChatColor.GRAY + "] XZ范围 ["
                    + (chunk.getX() * 16) + ".." + (chunk.getX() * 16 + 15) + ", "
                    + (chunk.getZ() * 16) + ".." + (chunk.getZ() * 16 + 15) + "] TileEntities: "
                    + ChatColor.GOLD + entry.getValue());
        }
        return true;
    }

    private void outputSelection(Player player, SelectionStore.Selection selection) {
        World world = selection.getWorld();
        CoordinateRange range = selection.getRange();
        List<BlockState> tiles = new ArrayList<BlockState>();
        for (Chunk chunk : world.getLoadedChunks()) {
            for (BlockState tile : chunk.getTileEntities()) {
                if (range.contains(tile.getX(), tile.getY(), tile.getZ())) {
                    tiles.add(tile);
                }
            }
        }
        tiles.sort((first, second) -> {
            int xCompare = Integer.compare(first.getX(), second.getX());
            if (xCompare != 0) {
                return xCompare;
            }
            int yCompare = Integer.compare(first.getY(), second.getY());
            if (yCompare != 0) {
                return yCompare;
            }
            int zCompare = Integer.compare(first.getZ(), second.getZ());
            return zCompare != 0 ? zCompare : first.getType().name().compareTo(second.getType().name());
        });

        String header = "玩家 " + player.getName() + " 查询世界 " + world.getName() + " 选区 " + range
                + "，TileEntity数量：" + tiles.size();
        plugin.getLogger().info(header);
        player.sendMessage(prefix + ChatColor.AQUA + "====== 选区 TileEntity ======" + ChatColor.RESET);
        player.sendMessage(prefix + ChatColor.GRAY + "世界：" + world.getName() + " 范围：" + ChatColor.GREEN + range
                + ChatColor.GRAY + " 数量：" + ChatColor.GOLD + tiles.size());
        if (tiles.isEmpty()) {
            plugin.getLogger().info("选区内没有找到 TileEntity。");
            player.sendMessage(prefix + ChatColor.RED + "选区内没有找到 TileEntity。");
            return;
        }
        for (BlockState tile : tiles) {
            String line = tile.getType().name() + " [" + tile.getX() + ", " + tile.getY() + ", " + tile.getZ() + "]";
            plugin.getLogger().info("  - " + line);
            player.sendMessage(prefix + ChatColor.GRAY + "- " + ChatColor.YELLOW + line);
        }
    }

    private void sendUsage(CommandSender sender) {
        sender.sendMessage(prefix + ChatColor.YELLOW + "用法：/xntc <世界名> [Tile范围] [x,y,z范围]");
        sender.sendMessage(prefix + ChatColor.GRAY + "示例：/xntc world 100-500,800-1200 -100,50,-100~200,120,300");
    }

    private List<int[]> parseTileRanges(String input) {
        List<int[]> ranges = new ArrayList<int[]>();
        for (String value : input.split(",")) {
            Matcher matcher = COUNT_RANGE.matcher(value.trim());
            if (!matcher.matches()) {
                continue;
            }
            try {
                int min = Integer.parseInt(matcher.group(1));
                int max = Integer.parseInt(matcher.group(2));
                if (min >= 0 && min <= max) {
                    ranges.add(new int[]{min, max});
                }
            } catch (NumberFormatException ignored) {
                // Ignore malformed range segments and validate the complete input below.
            }
        }
        return ranges;
    }

    private boolean isInTileRange(int tileCount, List<int[]> ranges) {
        if (ranges == null) {
            return true;
        }
        for (int[] range : ranges) {
            if (tileCount >= range[0] && tileCount <= range[1]) {
                return true;
            }
        }
        return false;
    }
}
