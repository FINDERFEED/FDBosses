package com.finderfeed.fdbosses.content.util.top_down_camera;

import com.finderfeed.fdlib.network.FDPacket;
import com.finderfeed.fdlib.network.RegisterFDPacket;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

@RegisterFDPacket("fdbosses:top_down_camera")
public class TopDownCameraPacket extends FDPacket {

    private final int inTime;
    private final int stayTime;
    private final int outTime;
    private final float roll;
    private final Vec3 offset;
    private final Vec3 lookDirection;

    public TopDownCameraPacket(int inTime, int stayTime, int outTime, float roll, Vec3 offset, Vec3 lookDirection){
        this.inTime = inTime;
        this.stayTime = stayTime;
        this.outTime = outTime;
        this.roll = roll;
        this.offset = offset;
        this.lookDirection = lookDirection;
    }

    public TopDownCameraPacket(RegistryFriendlyByteBuf buf){
        this(buf.readInt(), buf.readInt(), buf.readInt(), buf.readFloat(), buf.readVec3(), buf.readVec3());
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf){
        buf.writeInt(this.inTime);
        buf.writeInt(this.stayTime);
        buf.writeInt(this.outTime);
        buf.writeFloat(this.roll);
        buf.writeVec3(this.offset);
        buf.writeVec3(this.lookDirection);
    }

    @Override
    public void clientAction(IPayloadContext context){
        TopDownCameraHandler.launch(this.inTime, this.stayTime, this.outTime, this.roll, this.offset, this.lookDirection);
    }

    @Override
    public void serverAction(IPayloadContext context){
    }
}
