package com.thirdwick.worldtweaks.feature;

import com.thirdwick.worldtweaks.hud.CompassHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

public final class BlockTarget {
    private final double distance;
    private final String direction;
    private final BlockPos blockPos;

    private BlockTarget(double distance, String direction, BlockPos blockPos) {
        this.distance = distance;
        this.direction = direction;
        this.blockPos = blockPos;
    }

    public static BlockTarget find(Minecraft minecraft, float range) {
        EntityPlayerSP player = minecraft.thePlayer;
        if (player == null || minecraft.theWorld == null)
            return null;

        Vec3 eyes = player.getPositionEyes(1f);
        Vec3 look = player.getLook(1f);
        Vec3 end = eyes.addVector(look.xCoord * range, look.yCoord * range, look.zCoord * range);
        MovingObjectPosition hit = minecraft.theWorld.rayTraceBlocks(eyes, end, false, false, true);
        if (hit == null || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK || hit.getBlockPos() == null) {
            return null;
        }

        BlockPos blockPos = hit.getBlockPos();
        double x = blockPos.getX() + 0.5D - player.posX;
        double z = blockPos.getZ() + 0.5D - player.posZ;
        String direction;
        if (Math.abs(x) > Math.abs(z)) {
            direction = x < 0 ? "west" : "east";
        } else if (Math.abs(z) > 0) {
            direction = z < 0 ? "north" : "south";
        } else {
            direction = CompassHud.direction(player.rotationYaw).toLowerCase(java.util.Locale.ROOT);
        }
        return new BlockTarget(eyes.distanceTo(hit.hitVec), direction, blockPos);
    }

    public double getDistance() {
        return distance;
    }

    public BlockPos getBlockPos() {
        return blockPos;
    }

    public int getRoundedDistance() {
        return MathHelper.floor_double(distance + 0.5D);
    }

    public String getDirection() {
        return direction;
    }

    public String toChatMessage() {
        return getRoundedDistance() + (getRoundedDistance() == 1 ? " block " : " blocks ") + direction;
    }

    public String toChatMessage(int format, boolean includeCoordinates) {
        int blocks = getRoundedDistance();
        String distance = blocks + (blocks == 1 ? " block" : " blocks");
        String message;
        switch (Math.max(0, Math.min(2, format))) {
        case 1:
            message = direction + " " + distance;
            break;
        case 2:
            message = blocks + " " + direction;
            break;
        default:
            message = distance + " " + direction;
        }
        if (includeCoordinates) {
            message += " (" + blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ() + ")";
        }
        return message;
    }
}
