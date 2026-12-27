package com.finderfeed.fdbosses.content.entities.netzach.dimension.platform_controller;

import com.finderfeed.fdbosses.init.BossTileEntities;
import com.finderfeed.fdlib.systems.bedrock.animations.animation_system.tile.FDEntityBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class PlatformControllerBlock extends FDEntityBlock {

    public PlatformControllerBlock() {
        super(Properties.ofFullCopy(Blocks.IRON_BLOCK));
    }

    @Override
    public PlatformControllerBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return BossTileEntities.PLATFORM_CONTROLLER.get().create(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide){
            if (level.getBlockEntity(pos) instanceof PlatformControllerBlockEntity controller){
                controller.openScreen((ServerPlayer) player);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
