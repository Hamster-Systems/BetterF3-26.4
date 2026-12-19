package me.cominixo.betterf3.modules;

import com.electronwill.nightconfig.core.Config;
import java.util.Arrays;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import me.cominixo.betterf3.utils.DebugLine;
import me.cominixo.betterf3.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.TextColor;

/**
 * The Sound module.
 */
public class SoundModule extends BaseModule {

    private static final Pattern CHANNEL_COUNT = Pattern.compile("(\\d+)\\s*/\\s*(\\d+)");

    /**
     * Total color.
     */
    public TextColor maximumColor;

    /**
     * Default total color.
     */
    public final TextColor defaultMaximumColor = legacyColor(ChatFormatting.DARK_AQUA);

    /**
     * Instantiates a new Sound module.
     */
    public SoundModule() {
        this.defaultNameColor = legacyColor(ChatFormatting.GOLD);
        this.defaultValueColor = legacyColor(ChatFormatting.AQUA);

        this.nameColor = defaultNameColor;
        this.valueColor = defaultValueColor;
        this.maximumColor = this.defaultMaximumColor;

        lines.add(new DebugLine("sounds", "format.betterf3.total", true));
        lines.add(new DebugLine("ambient_sounds", "format.betterf3.total", true));
        lines.add(new DebugLine("mood"));
    }

    /**
     * Updates the Sound module.
     *
     * @param client the Minecraft client
     */
    public void update(final Minecraft client) {

        final DebugFact channelFact = new DebugFact();
        client.getSoundManager().fillChannelDebug(channelFact);
        final Matcher channels = CHANNEL_COUNT.matcher(channelFact.result().getString());
        final String[] staticHandlerList = readChannelCount(channels);
        final String[] streamingHandlerList = readChannelCount(channels);

        final String playing = I18n.get("text.betterf3.line.playing");
        final String maximum = I18n.get("text.betterf3.line.maximum");

        // Sound
        lines.get(0)
                .value(Arrays.asList(
                        Utils.styledText(playing, valueColor),
                        Utils.styledText(maximum, this.maximumColor),
                        Utils.styledText(staticHandlerList[0], valueColor),
                        Utils.styledText(staticHandlerList[1], this.maximumColor)));

        // Ambient Sound
        lines.get(1)
                .value(Arrays.asList(
                        Utils.styledText(playing, valueColor),
                        Utils.styledText(maximum, this.maximumColor),
                        Utils.styledText(streamingHandlerList[0], valueColor),
                        Utils.styledText(streamingHandlerList[1], this.maximumColor)));

        // Mood
        if (client.player != null) {
            lines.get(2).value(Math.round(client.player.getCurrentMood() * 100.0F) + "%");
        }
    }

    private static String[] readChannelCount(final Matcher channels) {
        // The audio engine can be unavailable or return an empty fact during reload.
        // Avoid indexing incomplete debug data or reporting invented channel counts.
        if (channels.find()) {
            return new String[] {channels.group(1), channels.group(2)};
        }
        return new String[] {"-", "-"};
    }

    @Override
    protected void loadModuleConfig(final Config moduleConfig) {
        this.maximumColor = readColor(moduleConfig, "maximum_color", this.defaultMaximumColor);
    }

    @Override
    protected void saveModuleConfig(final Config moduleConfig) {
        writeColor(moduleConfig, "maximum_color", this.maximumColor);
    }
}
