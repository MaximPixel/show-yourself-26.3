package ru.feytox.showmeurnick.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class ShowMeUrNickClient implements ClientModInitializer {
    public static int ticksAfterCheck = 200;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (ticksAfterCheck < 200) {
                ticksAfterCheck += 1;
            }
        });
    }

    public static void showNick() {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }

        Entity target = getTargetedEntity();
        if (target == null) {
            target = client.crosshairPickEntity;
        }
        if (!(target instanceof Player)) {
            return;
        }

        float distance = client.player.distanceTo(target);
        if (distance <= ShowMeUrNickConfig.maxDistance && distance >= ShowMeUrNickConfig.minDistance
                && distance <= 64 && ticksAfterCheck >= (int) ((distance / 64) * 200)) {
            ticksAfterCheck = 0;
            String message = ShowMeUrNickConfig.format
                    .replace("$NICK$", target.getName().getString())
                    .replace('&', '§');
            client.player.sendOverlayMessage(Component.literal(message));
        }
    }

    @Nullable
    public static Entity getTargetedEntity() {
        Minecraft client = Minecraft.getInstance();
        Entity camera = client.getCameraEntity();
        if (camera == null || client.level == null) {
            return null;
        }

        float partialTick = 1.0F;
        double range = ShowMeUrNickConfig.maxDistance;
        HitResult blockHit = camera.pick(range, partialTick, false);
        Vec3 start = camera.getEyePosition(partialTick);
        double limitSquared = blockHit == null ? range * range : start.distanceToSqr(blockHit.getLocation());

        Vec3 ray = camera.getViewVector(partialTick).scale(range);
        AABB searchBox = camera.getBoundingBox().expandTowards(ray).inflate(1.0);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(camera, start, start.add(ray), searchBox,
                entity -> !entity.isSpectator() && entity.isPickable(), limitSquared);
        if (hit == null) {
            return null;
        }

        Entity target = hit.getEntity();
        double hitDistanceSquared = start.distanceToSqr(hit.getLocation());
        // Vanilla's crosshair target handles nearby entities.
        if (hitDistanceSquared > 9.0 && (hitDistanceSquared < limitSquared || blockHit == null)
                && (target instanceof LivingEntity || target instanceof ItemFrame)) {
            return target;
        }
        return null;
    }
}
