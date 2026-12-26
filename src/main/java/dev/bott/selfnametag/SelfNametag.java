package dev.bott.selfnametag;

import java.io.*;
import java.nio.file.*;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

public class SelfNametag implements ClientModInitializer {
    public static boolean showName = true;
    public static boolean showBadges = true;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("selfnametag.properties");

    @Override
    public void onInitializeClient() {
        load();
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
            ClientCommands.literal("ownnametag")
                .then(ClientCommands.literal("name").executes(c -> {
                    showName = !showName;
                    save();
                    c.getSource().sendFeedback(Component.literal("Show Own Nametag: " + (showName ? "ON" : "OFF")));
                    return 1;
                }))
                .then(ClientCommands.literal("badges").executes(c -> {
                    showBadges = !showBadges;
                    save();
                    c.getSource().sendFeedback(Component.literal("Show Own Custom Badges: " + (showBadges ? "ON" : "OFF")));
                    return 1;
                }))));
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(FILE)) {
            p.load(in);
            showName = Boolean.parseBoolean(p.getProperty("showName", "true"));
            showBadges = Boolean.parseBoolean(p.getProperty("showBadges", "true"));
        } catch (IOException e) {
            System.err.println("[selfnametag] Could not load config: " + e);
        }
    }

    private static void save() {
        Properties p = new Properties();
        p.setProperty("showName", Boolean.toString(showName));
        p.setProperty("showBadges", Boolean.toString(showBadges));
        try (OutputStream out = Files.newOutputStream(FILE)) {
            p.store(out, null);
        } catch (IOException e) {
            System.err.println("[selfnametag] Could not save config: " + e);
        }
    }
}
