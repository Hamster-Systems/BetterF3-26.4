package me.cominixo.betterf3.ducks;

import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;

/**
 * Collects vanilla text during the debug overlay's extraction pass.
 */
public interface DebugOverlayAccess {

    /**
     * Returns true when BetterF3 replaces the group's vanilla text.
     *
     * @param contents vanilla debug group
     * @param side column side
     * @param width scaled overlay width
     * @return whether to suppress the original group
     */
    boolean betterf3$capture(DebugGroupContents contents, DebugColumn.Side side, int width);
}
