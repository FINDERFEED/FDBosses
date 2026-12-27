package com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.packets;

import com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.PlatformControllerBlockEntity;
import com.finderfeed.fdlib.network.FDPacket;
import com.finderfeed.fdlib.network.RegisterFDPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@RegisterFDPacket("fdbosses:close_platform_controller")
public class PlatformControllerScreenClosedPacket extends FDPacket {

    private final BlockPos controllerPos;

    public PlatformControllerScreenClosedPacket(BlockPos controllerPos) {
        this.controllerPos = controllerPos;
    }

    public PlatformControllerScreenClosedPacket(RegistryFriendlyByteBuf buf) {
        this(buf.readBlockPos());
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(this.controllerPos);
    }

    @Override
    public void clientAction(IPayloadContext context) {
    }

    @Override
    public void serverAction(IPayloadContext context) {
        var player = context.player();
        var level = player.level();
        if (level.getBlockEntity(this.controllerPos) instanceof PlatformControllerBlockEntity controller){
            controller.screenWasClosed(player);
        }
    }
}
