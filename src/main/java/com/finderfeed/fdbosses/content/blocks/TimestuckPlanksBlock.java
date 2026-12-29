package com.finderfeed.fdbosses.content.blocks;

import net.minecraft.core.BlockPos;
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

    private static final WeightedRandomList<WeightedEntry.Wrapper<Integer>> VARIANTS = WeightedRandomList.create(
            WeightedEntry.wrap(0, 10),
            WeightedEntry.wrap(1, 4),
            WeightedEntry.wrap(2, 2),
            WeightedEntry.wrap(3, 2),
            WeightedEntry.wrap(4, 4)
    );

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
        BlockPos pos = context.getClickedPos();
        var level = context.getLevel();

        if (this.hasHole(level.getBlockState(pos.above())) || this.hasHole(level.getBlockState(pos.west())) || this.hasHole(level.getBlockState(pos.north()))){
            return this.defaultBlockState();
        }

        var random = RandomSource.create(pos.asLong());
        int hole = VARIANTS.getRandom(random).orElseThrow().data();

        return this.defaultBlockState().setValue(HOLE, hole);
    }

    private boolean hasHole(BlockState state) {
        return state.is(this) && state.getValue(HOLE) != 0;
    }

}
