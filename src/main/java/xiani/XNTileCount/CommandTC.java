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

public final class CommandTC implements CommandExecutor {
    private static final Pattern COUNT_RANGE = Pattern.compile("(-?\\d+)\\s*-\\s*(-?\\d+)");
    private final String prefix = ChatColor.WHITE + "[" + ChatColor.AQUA + "XNTileCount" + ChatColor.WHITE + "] ";

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("XNTileCount.admin")) {
            sender.sendMessage(prefix + ChatColor.RED + "你没有权限执行此命令！");
            return true;
        }
        if (args.length < 1 || args.length > 3) {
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

        Map<Chunk, List<BlockState>> matchedChunks = new HashMap<Chunk, List<BlockState>>();
        for (Chunk chunk : world.getLoadedChunks()) {
            List<BlockState> matchedTiles = new ArrayList<BlockState>();
            for (BlockState tile : chunk.getTileEntities()) {
                if (coordinateRange == null || coordinateRange.contains(tile.getX(), tile.getY(), tile.getZ())) {
                    matchedTiles.add(tile);
                }
            }
            if (!matchedTiles.isEmpty() && isInTileRange(matchedTiles.size(), tileRanges)) {
                matchedChunks.put(chunk, matchedTiles);
            }
        }

        if (matchedChunks.isEmpty()) {
            sender.sendMessage(prefix + ChatColor.RED + "没有符合条件的区块或TileEntity！");
            return true;
        }

        List<Map.Entry<Chunk, List<BlockState>>> sorted = new ArrayList<Map.Entry<Chunk, List<BlockState>>>(matchedChunks.entrySet());
        sorted.sort((first, second) -> {
            int countCompare = Integer.compare(second.getValue().size(), first.getValue().size());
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
        for (Map.Entry<Chunk, List<BlockState>> entry : sorted) {
            Chunk chunk = entry.getKey();
            List<BlockState> tiles = entry.getValue();
            sender.sendMessage(prefix + ChatColor.GRAY + "区块 [" + ChatColor.GREEN + chunk.getX() + ChatColor.GRAY + ", "
                    + ChatColor.GREEN + chunk.getZ() + ChatColor.GRAY + "] XZ范围 ["
                    + (chunk.getX() * 16) + ".." + (chunk.getX() * 16 + 15) + ", "
                    + (chunk.getZ() * 16) + ".." + (chunk.getZ() * 16 + 15) + "] TileEntities: "
                    + ChatColor.GOLD + tiles.size());
            for (BlockState tile : tiles) {
                sender.sendMessage(prefix + ChatColor.DARK_GRAY + "  - " + ChatColor.YELLOW + tile.getType().name()
                        + ChatColor.GRAY + " [" + ChatColor.GREEN + tile.getX() + ChatColor.GRAY + ", "
                        + ChatColor.GREEN + tile.getY() + ChatColor.GRAY + ", " + ChatColor.GREEN + tile.getZ()
                        + ChatColor.GRAY + "]");
            }
        }
        return true;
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

    private static final class CoordinateRange {
        private final int minX;
        private final int minY;
        private final int minZ;
        private final int maxX;
        private final int maxY;
        private final int maxZ;

        private CoordinateRange(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
            this.minX = minX;
            this.minY = minY;
            this.minZ = minZ;
            this.maxX = maxX;
            this.maxY = maxY;
            this.maxZ = maxZ;
        }

        private static CoordinateRange parse(String input) {
            String[] points = input.trim().split("~", -1);
            if (points.length != 2) {
                throw new IllegalArgumentException("XYZ范围格式错误，应为：x1,y1,z1~x2,y2,z2");
            }
            int[] first = parsePoint(points[0]);
            int[] second = parsePoint(points[1]);
            if (first[0] > second[0] || first[1] > second[1] || first[2] > second[2]) {
                throw new IllegalArgumentException("XYZ范围的起点必须小于或等于终点");
            }
            return new CoordinateRange(first[0], first[1], first[2], second[0], second[1], second[2]);
        }

        private static int[] parsePoint(String input) {
            String[] values = input.trim().split(",", -1);
            if (values.length != 3) {
                throw new IllegalArgumentException("XYZ范围格式错误，应为：x1,y1,z1~x2,y2,z2");
            }
            try {
                return new int[]{Integer.parseInt(values[0].trim()), Integer.parseInt(values[1].trim()), Integer.parseInt(values[2].trim())};
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("XYZ范围必须全部使用整数坐标");
            }
        }

        private boolean contains(int x, int y, int z) {
            return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
        }

        @Override
        public String toString() {
            return "[" + minX + "," + minY + "," + minZ + "]~[" + maxX + "," + maxY + "," + maxZ + "]";
        }
    }
}
