package com.finderfeed.fdbosses.init;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdbosses.content.entities.geburah.respawn_point_setter_block.GeburahRespiteBlockEntity;
import com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.PlatformControllerBlockEntity;
import com.finderfeed.fdbosses.content.tile_entities.ChesedTrophyTileEntity;
import com.finderfeed.fdbosses.content.tile_entities.GeburahTrophyBlockEntity;
import com.finderfeed.fdbosses.content.tile_entities.MalkuthTrophyBlockEntity;
import com.finderfeed.fdbosses.content.tile_entities.TrophyBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class BossTileEntities {

    public static final DeferredRegister<BlockEntityType<?>> TILE_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FDBosses.MOD_ID);

    public static final Supplier<BlockEntityType<? extends TrophyBlockEntity>> CHESED_TROPHY = TILE_ENTITIES.register("chesed_trophy_tile_entity",()->BlockEntityType.Builder.<ChesedTrophyTileEntity>of(
            ChesedTrophyTileEntity::new,BossBlocks.CHESED_TROPHY.get()
    ).build(null));

    public static final Supplier<BlockEntityType<? extends TrophyBlockEntity>> MALKUTH_TROPHY = TILE_ENTITIES.register("malkuth_trophy_tile_entity",()->BlockEntityType.Builder.<MalkuthTrophyBlockEntity>of(
            MalkuthTrophyBlockEntity::new,BossBlocks.MALKUTH_TROPHY.get()
    ).build(null));

    public static final Supplier<BlockEntityType<? extends TrophyBlockEntity>> GEBURAH_TROPHY = TILE_ENTITIES.register("geburah_trophy_tile_entity",()->BlockEntityType.Builder.<GeburahTrophyBlockEntity>of(
            GeburahTrophyBlockEntity::new,BossBlocks.GEBURAH_TROPHY.get()
    ).build(null));

    public static final Supplier<BlockEntityType<PlatformControllerBlockEntity>> PLATFORM_CONTROLLER = TILE_ENTITIES.register("platform_controller", () -> BlockEntityType.Builder.of(
            PlatformControllerBlockEntity::new, BossBlocks.PLATFORM_CONTROLLER.get()
    ).build(null));

    public static final Supplier<BlockEntityType<GeburahRespiteBlockEntity>> GEBURAH_RESPITE_BLOCK = TILE_ENTITIES.register("geburah_respite_point",()->BlockEntityType.Builder.of(
            GeburahRespiteBlockEntity::new,BossBlocks.GEBURAH_RESPAWN_POINT_SETTER.get()
    ).build(null));

}
