package com.example.clienttitles;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

public class ClientTitles implements ClientModInitializer {
    public static final String MOD_ID = "clienttitles";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final int WHITE = 0xFFFFFF;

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
        ChatFormatting f = ChatFormatting.getByName(s.toLowerCase(Locale.ROOT));
        if (f != null && f.isColor() && f.getColor() != null) return f.getColor();
        return null;
    }
}
