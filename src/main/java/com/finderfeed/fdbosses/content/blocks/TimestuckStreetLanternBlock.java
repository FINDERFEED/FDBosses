package com.finderfeed.fdbosses.content.blocks;

import com.finderfeed.fdbosses.init.BossBlocks;
import com.finderfeed.fdlib.systems.multiblock.MultiblockBlock;
import com.finderfeed.fdlib.systems.multiblock.MultiblockShape;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Locale;

public class TimestuckStreetLanternBlock extends MultiblockBlock {

    public static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);

    private static final VoxelShape BASE = Shapes.or(
            Block.box(6, 0, 6, 10, 10, 10),
            Block.box(6.5, 10, 6.5, 9.5, 16, 9.5)
    );
    private static final VoxelShape POLE = Block.box(7, 0, 7, 9, 16, 9);
    private static final VoxelShape JOINT = Block.box(6.5, -0.5, 6.5, 9.5, 2.5, 9.5);

    public TimestuckStreetLanternBlock() {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK).noOcclusion().pushReaction(PushReaction.BLOCK), TimestuckStreetLanternBlock::createShape);
        this.registerDefaultState(this.defaultBlockState().setValue(PART, Part.DOWN));
    }

    private static MultiblockShape createShape() {
        var base = BossBlocks.TIMESTUCK_STREET_LANTERN.get().defaultBlockState();
        var builder = MultiblockShape.builder(base);
        for (Part part : Part.values()){
            if (part != Part.DOWN){
                builder.addMultiblockPartOffset(part.offset, base.setValue(PART, part));
            }
        }
        return builder.build();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PART);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (context.getLevel().isOutsideBuildHeight(context.getClickedPos().offset(Part.UP.offset))) return null;
        return super.getStateForPlacement(context);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        return switch (state.getValue(PART)){
            case DOWN -> BASE;
            case POLE_BOTTOM, POLE_MIDDLE, POLE_TOP -> POLE;
            case UP -> Shapes.or(JOINT, beam(facing, 0, 11));
            case UP_NEXT, UP_NEXT_NEXT -> beam(facing, 0, 16);
        };
    }

    private static VoxelShape beam(Direction facing, int from, int to) {
        return switch (facing){
            case SOUTH -> Block.box(7, 0, from, 9, 2, to);
            case WEST -> Block.box(16 - to, 0, 7, 16 - from, 2, 9);
            case NORTH -> Block.box(7, 0, 16 - to, 9, 2, 16 - from);
            case EAST -> Block.box(from, 0, 7, to, 2, 9);
            default -> Shapes.empty();
        };
    }

    public enum Part implements StringRepresentable {
        DOWN(0, 0),
        POLE_BOTTOM(1, 0),
        POLE_MIDDLE(2, 0),
        POLE_TOP(3, 0),
        UP(4, 0),
        UP_NEXT(4, -1),
        UP_NEXT_NEXT(4, -2);

        private final BlockPos offset;

        Part(int y, int z) {
            this.offset = new BlockPos(0, y, z);
        }

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}
