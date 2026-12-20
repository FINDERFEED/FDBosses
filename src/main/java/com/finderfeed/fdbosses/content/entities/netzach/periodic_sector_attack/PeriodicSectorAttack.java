package com.finderfeed.fdbosses.content.entities.netzach.periodic_sector_attack;

import com.finderfeed.fdbosses.BossUtil;
import com.finderfeed.fdbosses.content.entities.netzach.NetzachEntity;
import com.finderfeed.fdbosses.content.entities.netzach.backtrack_entity.BacktrackEntity;
import com.finderfeed.fdbosses.content.entities.netzach.giant_clock_arrow_attack.GiantClockArrowAttack;
import com.finderfeed.fdbosses.init.BossEntities;
import com.finderfeed.fdlib.FDClientHelpers;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.IEntityWithComplexSpawn;

import java.util.ArrayList;
import java.util.List;

public class PeriodicSectorAttack extends Entity implements IEntityWithComplexSpawn {

    private static final int WAVES = 3;

    private float radius;
    private int sectorsPerSide;
    protected int interval;
    private int[] sectors;

    private int warningSector = -1;

    public PeriodicSectorAttack(EntityType<?> type, Level level){
        super(type, level);
        this.noCulling = true;
    }

    public static PeriodicSectorAttack summon(Level level, Vec3 center, float radius, int sectorsPerSide, int interval){
        var attack = new PeriodicSectorAttack(BossEntities.PERIODIC_SECTOR_ATTACK.get(), level);
        attack.setPos(BossUtil.targetGroundPos(level, center, 40));
        attack.radius = radius;
        attack.sectorsPerSide = sectorsPerSide;
        attack.interval = interval;
        attack.fillRandomAttackValues();
        level.addFreshEntity(attack);

        return attack;
    }

    private void fillRandomAttackValues(){
        this.sectors = new int[sectorsPerSide * sectorsPerSide];

        for (int i = 0; i < this.sectors.length; i++){
            this.sectors[i] = 1 + this.random.nextInt(WAVES);
        }
    }

    @Override
    public void tick(){
        super.tick();
        if (this.level().isClientSide){
            Player player = FDClientHelpers.getClientPlayer();
            AABB area = this.getAttackArea();

            if (player != null && player.isAlive() && !player.isSpectator() && area.contains(player.position())){
                this.warningSector = this.findBacktrackSector(player, area);
            }else{
                this.warningSector = -1;
            }
        }else{
            if (tickCount < interval * 4){
                if (tickCount % interval == 0){
                    int waveId = tickCount / interval;
                    this.recordPlayers(waveId, interval * WAVES);
                }
            }else{
                int tick = tickCount - interval * 4;
                if (tick % interval == 0){
                    int waveId = tick / interval + 1;
                    if (waveId <= WAVES){
                        this.launchArrows(waveId);
                    }else{
                        this.setRemoved(RemovalReason.DISCARDED);
                    }
                }
            }

        }
    }

    private AABB getAttackArea(){
        return new AABB(-this.radius, -1, -this.radius, this.radius, NetzachEntity.ARENA_HEIGHT, this.radius).move(this.position());
    }

    private int findBacktrackSector(Player player, AABB area){
        double size = 2.0 * this.radius / this.sectorsPerSide;
        int x = (int) ((player.getX() - area.minX) / size);
        int z = (int) ((player.getZ() - area.minZ) / size);

        var sector = new AABB(area.minX + x * size, area.minY, area.minZ + z * size, area.minX + (x + 1) * size, area.maxY, area.minZ + (z + 1) * size);

        var backtracks = this.level().getEntitiesOfClass(BacktrackEntity.class, sector, backtrack -> backtrack.getOwner() == player && sector.contains(backtrack.position()));

        return backtracks.isEmpty() ? -1 : z * this.sectorsPerSide + x;
    }

    public int getWarningSector(){
        return this.warningSector;
    }

    private void recordPlayers(int wave, int returnTick){
        var area = this.getAttackArea();
        List<Integer> punishedSectors = new ArrayList<>();

        for (var player : this.level().getEntitiesOfClass(ServerPlayer.class, area, player -> {
            return player.isAlive() && !player.isSpectator() && area.contains(player.position());
        })){

            int index = this.findBacktrackSector(player, area);
            if (index != -1 && !punishedSectors.contains(index)){
                this.launchArrow(index);
                punishedSectors.add(index);
            }

            player.playNotifySound(SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 1f, 0.7f + (wave - 1) * 0.35f);
            BacktrackEntity.summon(player, returnTick, BossUtil.targetGroundPos(this.level(), player.position(), 40));

        }

    }

    private void launchArrows(int wave){
        for (int i = 0; i < this.sectors.length; i++){
            if (this.sectors[i] == wave){
                this.launchArrow(i);
            }
        }
    }

    private void launchArrow(int index){
        Vec3 center = this.position().add(this.getSectorX(index), 0, this.getSectorZ(index));
        double rndAngle = this.level().random.nextDouble() * 2 * Math.PI;
        double tilt = Math.toRadians(5 + this.level().random.nextDouble() * 7.5);
        double horizontal = Math.sin(tilt);
        Vec3 direction = new Vec3(horizontal * Math.cos(rndAngle), Math.cos(tilt), horizontal * Math.sin(rndAngle));
        GiantClockArrowAttack.summon(this.level(), center, direction, this.getSectorSize() / 2, 0, 10f, true);
    }

    public float getRadius(){
        return this.radius;
    }

    public int getSectorsPerSide(){
        return this.sectorsPerSide;
    }

    public float getSectorSize(){
        return 2 * this.radius / this.sectorsPerSide;
    }

    public int getSectorCount(){
        return this.sectors.length;
    }

    public int getSectorId(int index){
        return this.sectors[index];
    }

    public float getSectorX(int index){
        return (index % this.sectorsPerSide + 0.5f) * this.getSectorSize() - this.radius;
    }

    public float getSectorZ(int index){
        return (index / this.sectorsPerSide + 0.5f) * this.getSectorSize() - this.radius;
    }

    @Override
    public void writeSpawnData(RegistryFriendlyByteBuf buffer){
        buffer.writeFloat(this.radius);
        buffer.writeVarInt(this.sectorsPerSide);
        buffer.writeVarIntArray(this.sectors);
        buffer.writeVarInt(this.interval);
    }

    @Override
    public void readSpawnData(RegistryFriendlyByteBuf buffer){
        this.radius = buffer.readFloat();
        this.sectorsPerSide = buffer.readVarInt();
        this.sectors = buffer.readVarIntArray();
        this.interval = buffer.readVarInt();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder){
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag){
        tag.putFloat("radius", this.radius);
        tag.putInt("sectors_per_side", this.sectorsPerSide);
        tag.putIntArray("sectors", this.sectors);
        tag.putInt("interval", this.interval);
        tag.putInt("age", this.tickCount);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag){
        this.radius = tag.getFloat("radius");
        this.sectorsPerSide = tag.getInt("sectors_per_side");
        this.sectors = tag.getIntArray("sectors");
        this.interval = tag.getInt("interval");
        this.tickCount = tag.getInt("age");
    }
}
