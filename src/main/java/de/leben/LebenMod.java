package de.leben;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class LebenMod implements ModInitializer {

    // ===== Einstellungen =====
    private static final int START_LEBEN = 3;
    private static final int COMBAT_TICKS = 20 * 20; // 20 Sekunden
    // =========================

    private static final Path DATEI = FabricLoader.getInstance().getConfigDir().resolve("leben.json");
    private static final Gson GSON = new Gson();

    private static Map<UUID, Integer> leben = new HashMap<>();
    // Tick, bis zu dem der Spieler im Combat ist
    private static final Map<UUID, Integer> combatBis = new HashMap<>();

    @Override
    public void onInitialize() {
        laden();

        // Spieler wird von einem anderen Spieler getroffen -> beide im Combat
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamage, damage, blocked) -> {
            if (!(entity instanceof ServerPlayer opfer)) return;
            Entity angreifer = source.getEntity(); // bei Pfeilen etc. der Schütze
            if (!(angreifer instanceof ServerPlayer täter) || täter == opfer) return;
            int bis = opfer.level().getServer().getTickCount() + COMBAT_TICKS;
            combatBis.put(opfer.getUUID(), bis);
            combatBis.put(täter.getUUID(), bis);
        });

        // Tod: im Combat -> 1 Leben weg
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof ServerPlayer p)) return;
            MinecraftServer server = p.level().getServer();
            Integer bis = combatBis.remove(p.getUUID());
            boolean imCombat = bis != null && bis > server.getTickCount();
            if (!imCombat) return;

            int neu = get(p) - 1;
            leben.put(p.getUUID(), neu);
            speichern();

            if (neu <= 0) {
                p.connection.disconnect(Component.literal("Du hast alle Leben verloren!"));
            } else {
                p.sendSystemMessage(Component.literal("Du hast ein Leben verloren! Übrig: " + neu + " ❤"));
            }
        });

        // Wer 0 Leben hat, darf nicht mehr rein
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer p = handler.getPlayer();
            if (get(p) <= 0) {
                handler.disconnect(Component.literal("Du hast keine Leben mehr!"));
            }
        });

        // /leben zeigt die Leben
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("leben").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    int l = get(p);
                    ctx.getSource().sendSuccess(() -> Component.literal("Deine Leben: " + "❤".repeat(Math.max(0, l)) + " (" + l + ")"), false);
                    return l;
                })));
    }

    private static int get(ServerPlayer p) {
        return leben.computeIfAbsent(p.getUUID(), k -> START_LEBEN);
    }

    private static void laden() {
        try {
            if (Files.exists(DATEI)) {
                Type typ = new TypeToken<Map<UUID, Integer>>() {}.getType();
                Map<UUID, Integer> geladen = GSON.fromJson(Files.readString(DATEI), typ);
                if (geladen != null) leben = geladen;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void speichern() {
        try {
            Files.writeString(DATEI, GSON.toJson(leben));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
