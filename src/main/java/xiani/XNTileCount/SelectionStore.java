package xiani.XNTileCount;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;

final class SelectionStore {
    private final Map<UUID, SelectionState> selections = new HashMap<UUID, SelectionState>();

    void setFirst(Player player, Block block) {
        SelectionState state = new SelectionState(block.getWorld(), block.getX(), block.getY(), block.getZ());
        selections.put(player.getUniqueId(), state);
    }

    Selection setSecond(Player player, Block block) {
        SelectionState state = selections.get(player.getUniqueId());
        if (state == null) {
            return null;
        }
        if (!state.world.equals(block.getWorld())) {
            return null;
        }
        state.secondX = block.getX();
        state.secondY = block.getY();
        state.secondZ = block.getZ();
        state.hasSecond = true;
        return state.toSelection();
    }

    Selection get(Player player) {
        SelectionState state = selections.get(player.getUniqueId());
        return state == null ? null : state.toSelection();
    }

    void clear(Player player) {
        selections.remove(player.getUniqueId());
    }

    static final class Selection {
        private final World world;
        private final CoordinateRange range;

        private Selection(World world, CoordinateRange range) {
            this.world = world;
            this.range = range;
        }

        World getWorld() {
            return world;
        }

        CoordinateRange getRange() {
            return range;
        }
    }

    private static final class SelectionState {
        private final World world;
        private final int firstX;
        private final int firstY;
        private final int firstZ;
        private int secondX;
        private int secondY;
        private int secondZ;
        private boolean hasSecond;

        private SelectionState(World world, int firstX, int firstY, int firstZ) {
            this.world = world;
            this.firstX = firstX;
            this.firstY = firstY;
            this.firstZ = firstZ;
        }

        private Selection toSelection() {
            if (!hasSecond) {
                return null;
            }
            return new Selection(world, CoordinateRange.fromPoints(
                    new int[]{firstX, firstY, firstZ},
                    new int[]{secondX, secondY, secondZ}));
        }
    }
}
