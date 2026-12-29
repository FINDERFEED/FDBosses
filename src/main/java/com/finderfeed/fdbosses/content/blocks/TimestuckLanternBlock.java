package com.finderfeed.fdbosses.content.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class TimestuckLanternBlock extends LanternBlock {

    private static final VoxelShape STANDING_SHAPE = Shapes.or(
            Block.box(5.5, 1, 5.5, 10.5, 5, 10.5),
            Block.box(5, 5, 5, 11, 10, 11)
    );

    private static final VoxelShape HANGING_SHAPE = STANDING_SHAPE.move(0, 1.0 / 16, 0);

    public TimestuckLanternBlock() {
        super(Properties.ofFullCopy(Blocks.LANTERN));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(HANGING) ? HANGING_SHAPE : STANDING_SHAPE;
    }

}
