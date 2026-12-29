package com.finderfeed.fdbosses.content.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

public class TimestuckPlanksBlock extends Block {

    public static final IntegerProperty HOLE = IntegerProperty.create("hole", 0, 4);

    public TimestuckPlanksBlock() {
        super(Properties.ofFullCopy(Blocks.OAK_PLANKS));
        this.registerDefaultState(this.defaultBlockState().setValue(HOLE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HOLE);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        var player = context.getPlayer();
        if (player == null) return this.defaultBlockState();

        if (!player.isCrouching()){
            return this.defaultBlockState();
        }

        var random = context.getLevel().random;
        return this.defaultBlockState().setValue(HOLE, 1 + random.nextInt(4));
    }


}
