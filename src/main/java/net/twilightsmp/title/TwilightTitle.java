package net.twilightsmp.title;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.protocol.game.ClientboundTabListPacket;

public class TwilightTitle implements ModInitializer {

    // 7 image tiles (U+E000..U+E006), each followed by a -1px space (U+E0FF) to hide the 1px font gap.
    private static final String GLYPHS =
        "\\ue000\\ue0ff\\ue001\\ue0ff\\ue002\\ue0ff\\ue003\\ue0ff\\ue004\\ue0ff\\ue005\\ue0ff\\ue006";

    // Header = the logo (custom font, no shadow) + 2 blank lines so the player list starts below the image.
    private static final String HEADER_JSON =
        "{\"text\":\"\",\"extra\":["
        + "{\"text\":\"" + GLYPHS + "\",\"font\":\"twilightsmp:title\",\"shadow_color\":0},"
        + "{\"text\":\"\\n\\n \"}]}";

    private static final String HEADER_JSON_NO_SHADOW_FIELD =
        "{\"text\":\"\",\"extra\":["
        + "{\"text\":\"" + GLYPHS + "\",\"font\":\"twilightsmp:title\"},"
        + "{\"text\":\"\\n\\n \"}]}";

    private static Component parse(String json) {
        JsonElement el = JsonParser.parseString(json);
        return ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, el).result().orElse(null);
    }

    @Override
    public void onInitialize() {
        Component header = parse(HEADER_JSON);
        if (header == null) header = parse(HEADER_JSON_NO_SHADOW_FIELD);
        if (header == null) header = Component.literal("Twilight SMP");

        final Component finalHeader = header;
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) ->
            handler.send(new ClientboundTabListPacket(finalHeader, Component.empty())));
    }
}
