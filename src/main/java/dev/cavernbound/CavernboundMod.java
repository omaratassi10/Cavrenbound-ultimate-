package dev.cavernbound;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

import static net.minecraft.server.command.CommandManager.literal;

public class CavernboundMod implements ModInitializer {
    private static final Random RANDOM = new Random();
    private static int eventTicks = 20 * 60 * 8;
    private static boolean randomEventsEnabled = true;

    @Override
    public void onInitialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("cavernbound")
                .then(literal("event").executes(ctx -> {
                    runRandomEvent(ctx.getSource().getServer(), ctx.getSource());
                    return 1;
                }))
                .then(literal("toggle").executes(ctx -> {
                    randomEventsEnabled = !randomEventsEnabled;
                    ctx.getSource().sendFeedback(() -> Text.literal(
                        "Cavernbound random events: " + (randomEventsEnabled ? "ON" : "OFF")), false);
                    return 1;
                }))
                .then(literal("help").executes(ctx -> {
                    ctx.getSource().sendFeedback(() -> Text.literal(
                        "Cavernbound: /cavernbound event | /cavernbound toggle"), false);
                    return 1;
                }))
            );
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!randomEventsEnabled || server.getPlayerManager().getPlayerList().isEmpty()) return;
            if (--eventTicks <= 0) {
                runRandomEvent(server, server.getCommandSource());
                eventTicks = 20 * 60 * (6 + RANDOM.nextInt(7));
            }
        });
    }

    private static void runRandomEvent(MinecraftServer server, ServerCommandSource source) {
        int event = RANDOM.nextInt(5);
        switch (event) {
            case 0 -> {
                broadcast(server, "§6[Cavernbound] §eThe cave trembles! Watch your footing.");
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    if (player.getServerWorld().getRegistryKey() == World.OVERWORLD && player.getY() < 50) {
                        player.addVelocity((RANDOM.nextDouble() - 0.5) * 0.35, 0.18,
                                           (RANDOM.nextDouble() - 0.5) * 0.35);
                        player.velocityModified = true;
                    }
                }
            }
            case 1 -> {
                broadcast(server, "§6[Cavernbound] §eEchoes in the dark... hostile creatures are nearby.");
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    if (player.getServerWorld().getRegistryKey() == World.OVERWORLD && player.getY() < 45) {
                        spawnHostile(player, RANDOM.nextInt(3));
                    }
                }
            }
            case 2 -> {
                broadcast(server, "§6[Cavernbound] §bA mineral surge! Explore nearby caves for a short-lived reward.");
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    if (player.getY() < 55) {
                        player.giveItemStack(new ItemStack(
                            RANDOM.nextBoolean() ? Items.RAW_IRON : Items.RAW_COPPER,
                            2 + RANDOM.nextInt(3)));
                    }
                }
            }
            case 3 -> {
                broadcast(server, "§6[Cavernbound] §dThe air grows strange... a brief nightfall begins.");
                ServerWorld overworld = server.getWorld(World.OVERWORLD);
                if (overworld != null) {
                    overworld.setTimeOfDay(13000);
                }
            }
            default -> {
                broadcast(server, "§6[Cavernbound] §aA moment of calm. Your expedition gets a small supply drop.");
                for (ServerPlayerEntity player : server.getPlayerManager().getPlayerList()) {
                    player.giveItemStack(new ItemStack(Items.TORCH, 4));
                    player.giveItemStack(new ItemStack(Items.COOKED_BEEF, 2));
                }
            }
        }
        source.sendFeedback(() -> Text.literal("Cavernbound event triggered."), false);
    }

    private static void spawnHostile(ServerPlayerEntity player, int kind) {
        ServerWorld world = player.getServerWorld();
        BlockPos pos = player.getBlockPos().add(RANDOM.nextInt(9) - 4, 0, RANDOM.nextInt(9) - 4);

        if (!world.isChunkLoaded(pos)) return;
        if (world.getBlockState(pos.down()).isAir()
            || !world.getBlockState(pos).isAir()
            || !world.getBlockState(pos.up()).isAir()) return;

        HostileEntity mob = switch (kind) {
            case 0 -> EntityType.ZOMBIE.create(world);
            case 1 -> EntityType.SKELETON.create(world);
            default -> EntityType.SPIDER.create(world);
        };

        if (mob != null) {
            mob.refreshPositionAndAngles(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
            world.spawnEntity(mob);
        }
    }

    private static void broadcast(MinecraftServer server, String message) {
        server.getPlayerManager().broadcast(Text.literal(message), false);
    }
}
