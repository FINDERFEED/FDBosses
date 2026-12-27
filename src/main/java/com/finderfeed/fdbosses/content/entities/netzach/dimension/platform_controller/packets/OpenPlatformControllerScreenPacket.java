package com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.packets;

import com.finderfeed.fdbosses.BossClientPackets;
import com.finderfeed.fdlib.network.FDPacket;
import com.finderfeed.fdlib.network.RegisterFDPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@RegisterFDPacket("fdbosses:open_platform_controller")
public class OpenPlatformControllerScreenPacket extends FDPacket {

    private final BlockPos controllerPos;
    private final Vec3 cutsceneDirection;

    public OpenPlatformControllerScreenPacket(BlockPos controllerPos, Vec3 cutsceneDirection) {
        this.controllerPos = controllerPos;
        this.cutsceneDirection = cutsceneDirection;
    }

    public OpenPlatformControllerScreenPacket(RegistryFriendlyByteBuf buf) {
        this(buf.readBlockPos(), buf.readVec3());
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(this.controllerPos);
        buf.writeVec3(this.cutsceneDirection);
    }

    @Override
    public void clientAction(IPayloadContext context) {
        BossClientPackets.openPlatformControllerScreen(this.controllerPos, this.cutsceneDirection);
    }

    @Override
    public void serverAction(IPayloadContext context) {
    }
}
