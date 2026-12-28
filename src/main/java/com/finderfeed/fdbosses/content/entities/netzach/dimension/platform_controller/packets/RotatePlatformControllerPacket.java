package com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.packets;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.PlatformControllerBlockEntity;
import com.finderfeed.fdlib.network.FDPacket;
import com.finderfeed.fdlib.network.RegisterFDPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@RegisterFDPacket("fdbosses:rotate_platform_controller")
public class RotatePlatformControllerPacket extends FDPacket {

    private final BlockPos controllerPos;

    private final float rotation;

    public RotatePlatformControllerPacket(BlockPos controllerPos, float rotation) {
        this.rotation = rotation;
        this.controllerPos = controllerPos;
    }

    public RotatePlatformControllerPacket(RegistryFriendlyByteBuf buf) {
        this(buf.readBlockPos(), buf.readFloat());
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(this.controllerPos);
        buf.writeFloat(this.rotation);
    }

    @Override
    public void clientAction(IPayloadContext context) {
        if (context.player().level().getBlockEntity(this.controllerPos) instanceof PlatformControllerBlockEntity controller){
            controller.setRotation(this.rotation);
        }
    }

    @Override
    public void serverAction(IPayloadContext context) {
        var player = (ServerPlayer) context.player();
        var level = player.level();
        if (level.getBlockEntity(this.controllerPos) instanceof PlatformControllerBlockEntity controller){
            controller.setRotation(player, this.rotation);
        }
    }
}
