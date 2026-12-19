package me.cominixo.betterf3.mixin;

import static me.cominixo.betterf3.utils.Utils.START_X_POS;
import static me.cominixo.betterf3.utils.Utils.closingAnimation;
import static me.cominixo.betterf3.utils.Utils.lastAnimationUpdate;
import static me.cominixo.betterf3.utils.Utils.xPos;

import java.util.ArrayList;
import java.util.List;
import me.cominixo.betterf3.config.GeneralOptions;
import me.cominixo.betterf3.ducks.DebugOverlayAccess;
import me.cominixo.betterf3.utils.DebugRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.debug.DebugColumn;
import net.minecraft.client.gui.components.debug.DebugGroupContents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Renders BetterF3 around the 26.4 grouped debug overlay extraction.
 */
@Mixin(DebugScreenOverlay.class)
@SuppressWarnings("NullAway.Init")
public abstract class DebugMixin implements DebugOverlayAccess {

    @Shadow
    @Final
    private Minecraft minecraft;
    @Shadow
    @Final
    private Font font;
    @Shadow
    @Final
    private DebugColumn leftColumn;
    @Shadow
    @Final
    private DebugColumn rightColumn;

    @Unique
    private final List<String> betterf3$left = new ArrayList<>();
    @Unique
    private final List<String> betterf3$right = new ArrayList<>();
    @Unique
    private boolean betterf3$active;
    @Unique
    private boolean betterf3$leftCustom;
    @Unique
    private boolean betterf3$rightCustom;
    @Unique
    private int betterf3$width;

    @Inject(method = "extractRenderState", at = @At("HEAD"))
    private void betterf3$begin(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        betterf3$left.clear();
        betterf3$right.clear();
        betterf3$leftCustom = false;
        betterf3$rightCustom = false;
        betterf3$width = graphics.guiWidth();
        betterf3$active = !GeneralOptions.disableMod && minecraft.debugEntries.isOverlayVisible();
        if (!betterf3$active) {
            return;
        }
        betterf3$animate();
        betterf3$active = minecraft.debugEntries.isOverlayVisible();
    }

    @Override
    public boolean betterf3$capture(
            final DebugGroupContents contents, final DebugColumn.Side side, final int width) {
        if (!betterf3$active) {
            return false;
        }
        betterf3$width = width;
        final boolean left = side == DebugColumn.Side.LEFT;
        // Groups with non-text renderers must keep their original visual layout.
        if (!contents.customRenderers().isEmpty()) {
            if (left) {
                betterf3$leftCustom = true;
            } else {
                betterf3$rightCustom = true;
            }
            return false;
        }
        final List<String> lines = left ? betterf3$left : betterf3$right;
        lines.addAll(contents.lines());
        contents.facts().forEach(fact -> lines.add(fact.getFirst() + ": " + fact.getSecond().getString()));
        return true;
    }

    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void betterf3$finish(final GuiGraphicsExtractor graphics, final CallbackInfo ci) {
        if (!betterf3$active) {
            return;
        }
        betterf3$active = false;
        final int width = Math.max(1, betterf3$width);
        final float guiScale = (float) graphics.guiWidth() / width;
        final List<Component> left = DebugRenderer.newText(minecraft, true, betterf3$left, betterf3$right);
        final List<Component> right = DebugRenderer.newText(minecraft, false, betterf3$left, betterf3$right);

        graphics.pose().pushMatrix();
        try {
            graphics.pose().scale(guiScale, guiScale);
            betterf3$drawColumn(graphics, left, width, true, betterf3$leftCustom ? leftColumn.getHeightSoFar() : 0);
            betterf3$drawColumn(graphics, right, width, false, betterf3$rightCustom ? rightColumn.getHeightSoFar() : 0);
        } finally {
            graphics.pose().popMatrix();
        }
    }

    @Unique
    private void betterf3$drawColumn(
            final GuiGraphicsExtractor graphics,
            final List<Component> lines,
            final int width,
            final boolean left,
            final int top) {
        graphics.pose().pushMatrix();
        try {
            graphics.pose().translate(0, top);
            graphics.pose().scale((float) GeneralOptions.fontScale, (float) GeneralOptions.fontScale);
            if (left) {
                DebugRenderer.drawLeftText(lines, graphics, width, font, null);
            } else {
                DebugRenderer.drawRightText(lines, graphics, width, font, null);
            }
        } finally {
            graphics.pose().popMatrix();
        }
    }

    @Unique
    private void betterf3$animate() {
        if (!GeneralOptions.enableAnimations) {
            return;
        }
        final long time = Util.getMillis();
        if (time - lastAnimationUpdate < 10 || (xPos == 0 && !closingAnimation)) {
            return;
        }
        final int step = Math.max(1, ((START_X_POS / 2 + xPos) / 10) - 9);
        if (closingAnimation) {
            xPos = (int) ((xPos + step) * GeneralOptions.animationSpeed);
            if (xPos >= START_X_POS) {
                closingAnimation = false;
                xPos = START_X_POS;
                minecraft.debugEntries.isOverlayVisible = false;
                minecraft.debugEntries.rebuildCurrentList();
            }
        } else {
            xPos = Math.max(0, (int) (xPos / GeneralOptions.animationSpeed) - step);
        }
        lastAnimationUpdate = time;
    }
}
