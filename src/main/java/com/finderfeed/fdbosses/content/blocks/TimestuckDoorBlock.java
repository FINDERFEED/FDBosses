package com.finderfeed.fdbosses.content.blocks;

import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class TimestuckDoorBlock extends DoorBlock {

    public static final BooleanProperty BROKEN = BooleanProperty.create("broken");

    public TimestuckDoorBlock() {
        super(BlockSetType.OAK, Properties.ofFullCopy(Blocks.OAK_DOOR));
        this.registerDefaultState(this.defaultBlockState().setValue(BROKEN, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BROKEN);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(BROKEN, context.isSecondaryUseActive());
    }
}
