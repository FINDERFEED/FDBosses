package com.finderfeed.fdbosses.init;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdbosses.content.blocks.NoEntitySpawnBlock;
import com.finderfeed.fdbosses.content.blocks.TimestuckDoorBlock;
import com.finderfeed.fdbosses.content.blocks.TimestuckLanternBlock;
import com.finderfeed.fdbosses.content.blocks.TimestuckPlanksBlock;
import com.finderfeed.fdbosses.content.blocks.TimestuckStreetLanternBlock;
import com.finderfeed.fdbosses.content.blocks.TrophyBlock;
import com.finderfeed.fdbosses.content.entities.geburah.respawn_point_setter_block.GeburahRespiteBlock;
import com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller.PlatformControllerBlock;
import com.finderfeed.fdbosses.content.tile_entities.TrophyBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Random;
import java.util.function.Supplier;

public class BossBlocks {

    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, FDBosses.MOD_ID);

    public static final Supplier<PlatformControllerBlock> PLATFORM_CONTROLLER = BLOCKS.register("platform_controller", PlatformControllerBlock::new);

    public static final Supplier<Block> NO_ENTITY_SPAWN_BLOCK = BLOCKS.register("no_entity_spawn_block",()->new NoEntitySpawnBlock());

    public static final Supplier<TrophyBlock> CHESED_TROPHY = BLOCKS.register("chesed_trophy",()->new TrophyBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F)
                    .instabreak()
                    .noOcclusion(),
            BossAnims.CHESED_IDLE,
            null,
            (pos,state)-> BossTileEntities.CHESED_TROPHY.get().create(pos,state)
    ));

    public static final Supplier<TrophyBlock> MALKUTH_TROPHY = BLOCKS.register("malkuth_trophy",()->new TrophyBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F)
                    .instabreak()
                    .noOcclusion(),
            BossAnims.MALKUTH_SCREEN_IDLE,
            null,
            (pos,state)-> BossTileEntities.MALKUTH_TROPHY.get().create(pos,state)
    ));

    public static final Supplier<TrophyBlock> GEBURAH_TROPHY = BLOCKS.register("geburah_trophy",()->new TrophyBlock(
            BlockBehaviour.Properties.of().mapColor(MapColor.STONE).instrument(NoteBlockInstrument.BASEDRUM).strength(1.5F, 6.0F)
                    .instabreak()
                    .noOcclusion(),
            null,
            null,
            (pos,state)-> BossTileEntities.GEBURAH_TROPHY.get().create(pos,state)
    ));


    public static final Supplier<Block> JUSTICESTONE_BRICKS = BLOCKS.register("justicestone_bricks", ()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final Supplier<Block> JUSTICESTONE_BRICKS_SLAB = BLOCKS.register("justicestone_bricks_slab", ()->new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final Supplier<Block> CHISELED_JUSTICESTONE_BRICKS = BLOCKS.register("chiseled_justicestone_bricks", ()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final Supplier<Block> JUSTICESTONE_BEAM = BLOCKS.register("justicestone_beam", ()->new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final Supplier<Block> JUSTICESTONE_COLUMN = BLOCKS.register("justicestone_column", ()->new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final Supplier<Block> JUSTICESTONE_WALL = BLOCKS.register("justicestone_wall", ()->new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_WALL).forceSolidOn()));
    public static final Supplier<Block> JUSTICESTONE_COLUMN_WALL = BLOCKS.register("justicestone_column_wall", ()->new WallBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_BRICK_WALL).forceSolidOn()));
    public static final Supplier<Block> JUSTICESTONE_STAIRS = BLOCKS.register("justicestone_stairs", ()->new StairBlock(JUSTICESTONE_BRICKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_STAIRS)));
    public static final Supplier<Block> POLISHED_JUSTICESTONE = BLOCKS.register("polished_justicestone", ()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final Supplier<Block> POLISHED_JUSTICESTONE_SLAB = BLOCKS.register("polished_justicestone_slab", ()->new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.STONE)));
    public static final Supplier<Block> POLISHED_JUSTICESTONE_STAIRS = BLOCKS.register("polished_justicestone_stairs", ()->new StairBlock(POLISHED_JUSTICESTONE.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.STONE_STAIRS)));
    public static final Supplier<Block> GEBURAH_RESPAWN_POINT_SETTER = BLOCKS.register("geburah_respite_point", ()->new GeburahRespiteBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BEDROCK)));

    public static final Supplier<Block> TIMESTUCK_LOG = BLOCKS.register("timestuck_log", ()->new RotatedPillarBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_LOG)));
    public static final Supplier<Block> TIMESTUCK_PLANKS = BLOCKS.register("timestuck_planks", TimestuckPlanksBlock::new);
    public static final Supplier<Block> TIMESTUCK_STAIRS = BLOCKS.register("timestuck_stairs", ()->new StairBlock(TIMESTUCK_PLANKS.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_STAIRS)));
    public static final Supplier<Block> TIMESTUCK_SLAB = BLOCKS.register("timestuck_slab", ()->new SlabBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_SLAB)));
    public static final Supplier<Block> TIMESTUCK_FENCE = BLOCKS.register("timestuck_fence", ()->new FenceBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE)));
    public static final Supplier<Block> TIMESTUCK_FENCE_GATE = BLOCKS.register("timestuck_fence_gate", ()->new FenceGateBlock(WoodType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_FENCE_GATE)));
    public static final Supplier<Block> TIMESTUCK_DOOR = BLOCKS.register("timestuck_door", TimestuckDoorBlock::new);
    public static final Supplier<Block> TIMESTUCK_GLASS_BLOCK = BLOCKS.register("timestuck_glass_block", ()->new TransparentBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS)));
    public static final Supplier<Block> TIMESTUCK_GLASS_PANE = BLOCKS.register("timestuck_glass_pane", ()->new IronBarsBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.GLASS_PANE)));
    public static final Supplier<Block> TIMESTUCK_BUTTON = BLOCKS.register("timestuck_button", ()->new ButtonBlock(BlockSetType.OAK, 30, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_BUTTON)));
    public static final Supplier<Block> TIMESTUCK_PRESSURE_PLATE = BLOCKS.register("timestuck_pressure_plate", ()->new PressurePlateBlock(BlockSetType.OAK, BlockBehaviour.Properties.ofFullCopy(Blocks.OAK_PRESSURE_PLATE)));
    public static final Supplier<Block> TIMESTUCK_LANTERN = BLOCKS.register("timestuck_lantern", TimestuckLanternBlock::new);
    public static final Supplier<Block> TIMESTUCK_STREET_LANTERN = BLOCKS.register("timestuck_street_lantern", TimestuckStreetLanternBlock::new);
    public static final Supplier<Block> TIMESTUCK_BRASS_BLOCK = BLOCKS.register("timestuck_brass_block", ()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)));
    public static final Supplier<Block> TIMESTUCK_BRASS_PLATE = BLOCKS.register("timestuck_brass_plate", ()->new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_BLOCK)));

}
