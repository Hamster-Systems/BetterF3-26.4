package me.cominixo.betterf3.mixin;

import me.cominixo.betterf3.ducks.DebugOverlayAccess;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.client.renderer.Rect2i;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Replaces text groups while retaining vanilla column bookkeeping and custom renderers.
 */
@Mixin(DebugGroupContents.class)
public abstract class DebugGroupContentsMixin {

    @Inject(method = "extract", at = @At("HEAD"), cancellable = true)
    private void betterf3$extract(
            final GuiGraphicsExtractor graphics,
            final int top,
            final Font font,
            final DebugColumn.Side side,
            final int scaledScreenWidth,
            final CallbackInfoReturnable<Rect2i> cir) {
        final DebugOverlayAccess overlay = (DebugOverlayAccess) Minecraft.getInstance().getDebugOverlay();
        if (overlay.betterf3$capture((DebugGroupContents) (Object) this, side, scaledScreenWidth)) {
            cir.setReturnValue(new Rect2i(0, top, 0, 0));
        }
    }
}
