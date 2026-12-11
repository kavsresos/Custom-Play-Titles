package com.example.clienttitles;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;
import java.util.Map;

public class ClientTitles implements ClientModInitializer {
    public static final String MOD_ID = "clienttitles";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final int WHITE = 0xFFFFFF;

    private static final Map<String, Integer> NAMED = Map.ofEntries(
            Map.entry("black", 0x000000), Map.entry("dark_blue", 0x0000AA),
            Map.entry("dark_green", 0x00AA00), Map.entry("dark_aqua", 0x00AAAA),
            Map.entry("dark_red", 0xAA0000), Map.entry("dark_purple", 0xAA00AA),
            Map.entry("gold", 0xFFAA00), Map.entry("gray", 0xAAAAAA),
            Map.entry("dark_gray", 0x555555), Map.entry("blue", 0x5555FF),
            Map.entry("green", 0x55FF55), Map.entry("aqua", 0x55FFFF),
            Map.entry("red", 0xFF5555), Map.entry("light_purple", 0xFF55FF),
            Map.entry("yellow", 0xFFFF55), Map.entry("white", 0xFFFFFF),
            Map.entry("purple", 0xAA00AA), Map.entry("pink", 0xFF55FF),
            Map.entry("orange", 0xFFAA00));

    @Override
    public void onInitializeClient() {
        TitleStore.load();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommands.literal("title")
                // /title list
                .then(ClientCommands.literal("list").executes(ctx -> {
                    if (TitleStore.all().isEmpty()) {
                        ctx.getSource().sendFeedback(Component.literal("No client-side titles set."));
                        return 1;
                    }
                    TitleStore.all().forEach((name, e) -> ctx.getSource().sendFeedback(
                            Component.literal(name + " -> ").append(styled(e.title, e.color))));
                    return 1;
                }))
                // /title remove <user>
                .then(ClientCommands.literal("remove")
                    .then(ClientCommands.argument("user", StringArgumentType.word()).executes(ctx -> {
                        String user = StringArgumentType.getString(ctx, "user");
                        boolean removed = TitleStore.remove(user);
                        ctx.getSource().sendFeedback(Component.literal(
                                removed ? "Removed title for " + user : "No title set for " + user));
                        return removed ? 1 : 0;
                    })))
                // /title <user> <title...> [color]
                .then(ClientCommands.argument("user", StringArgumentType.word())
                    .then(ClientCommands.argument("rest", StringArgumentType.greedyString()).executes(ctx -> {
                        String user = StringArgumentType.getString(ctx, "user");
                        String rest = StringArgumentType.getString(ctx, "rest").trim();

                        int color = WHITE;
                        String title = rest;
                        int lastSpace = rest.lastIndexOf(' ');
                        if (lastSpace > 0) {
                            Integer parsed = parseColor(rest.substring(lastSpace + 1));
                            if (parsed != null) {
                                color = parsed;
                                title = rest.substring(0, lastSpace).trim();
                            }
                        }
                        if (title.isEmpty()) {
                            ctx.getSource().sendFeedback(Component.literal("Usage: /title <user> <title> [color]"));
                            return 0;
                        }
                        TitleStore.set(user, title, color);
                        ctx.getSource().sendFeedback(Component.literal("Set title for " + user + ": ")
                                .append(styled(title, color)));
                        return 1;
                    }))));
        });
    }

    public static Component styled(String text, int rgb) {
        return Component.literal(text).withStyle(Style.EMPTY.withColor(rgb));
    }

    /** Accepts #RRGGBB, RRGGBB-with-#, #RGB, or a Minecraft color name like "red" / "dark_purple". */
    static Integer parseColor(String s) {
        if (s.startsWith("#")) {
            String hex = s.substring(1);
            try {
                if (hex.length() == 3) {
                    int r = Integer.parseInt(hex.substring(0, 1), 16);
                    int g = Integer.parseInt(hex.substring(1, 2), 16);
                    int b = Integer.parseInt(hex.substring(2, 3), 16);
                    return ((r * 17) << 16) | ((g * 17) << 8) | (b * 17);
                }
                if (hex.length() == 6) return Integer.parseInt(hex, 16);
            } catch (NumberFormatException ignored) {}
            return null;
        }
        Integer named = NAMED.get(s.toLowerCase(Locale.ROOT));
        if (named != null) return named;
        return null;
    }
}
