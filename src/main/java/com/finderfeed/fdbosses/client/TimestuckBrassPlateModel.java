package com.finderfeed.fdbosses.client;

import com.finderfeed.fdbosses.FDBosses;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import static java.util.Map.entry;

public class TimestuckBrassPlateModel extends BakedModelWrapper<BakedModel> {

    private static final ModelProperty<int[]> CONNECTIONS = new ModelProperty<>();

    private static final Map<Integer, String> VARIANTS = Map.ofEntries(
            entry(0x01, "cap_down"), entry(0x02, "cap_left"), entry(0x03, "corner_4_nocorner"),
            entry(0x04, "cap_up"), entry(0x05, "log_vertical"), entry(0x06, "corner_1_nocorner"),
            entry(0x07, "log_noright"), entry(0x08, "cap_right"), entry(0x09, "corner_3_nocorner"),
            entry(0x0A, "log"), entry(0x0B, "log_noup"), entry(0x0C, "corner_2_nocorner"),
            entry(0x0D, "log_noleft"), entry(0x0E, "log_nodown"), entry(0x0F, "the_middle"),
            entry(0x13, "corner_4"), entry(0x17, "t_left_u"), entry(0x1B, "t_down_l"),
            entry(0x1F, "x_2"), entry(0x26, "corner_1"), entry(0x27, "t_left_d"),
            entry(0x2E, "t_up_r"), entry(0x2F, "x_1"), entry(0x37, "t_left"),
            entry(0x3F, "x_22"), entry(0x4C, "corner_2"), entry(0x4D, "t_right_d"),
            entry(0x4E, "t_up_l"), entry(0x4F, "x_4"), entry(0x5F, "x_32"),
            entry(0x6E, "t_up"), entry(0x6F, "x_23"), entry(0x7F, "t4"),
            entry(0x89, "corner_3"), entry(0x8B, "t_down_r"), entry(0x8D, "t_right_u"),
            entry(0x8F, "x_3"), entry(0x9B, "t_down"), entry(0x9F, "x_24"),
            entry(0xAF, "x_31"), entry(0xBF, "t3"), entry(0xCD, "t_right"),
            entry(0xCF, "x_21"), entry(0xDF, "t2"), entry(0xEF, "t1"),
            entry(0xFF, "x")
    );

    private BakedModel[] models = new BakedModel[256];

    public TimestuckBrassPlateModel(BakedModel base, Map<ModelResourceLocation, BakedModel> baked) {
        super(base);
        this.models[0] = base;
        VARIANTS.forEach((mask, name) -> this.models[mask] = baked.get(modelId(name)));
    }

    private static ModelResourceLocation modelId(String variant) {
        return ModelResourceLocation.standalone(FDBosses.location("block/timestuck_brass_plate/" + variant));
    }

    public static void forEachVariant(Consumer<ModelResourceLocation> consumer) {
        for (String name : VARIANTS.values()){
            consumer.accept(modelId(name));
        }
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        int[] connections = new int[6];

        for (var face : Direction.values()){
            if (level.getBlockState(pos.relative(face)).is(state.getBlock())) continue;

            Direction up = face == Direction.UP ? Direction.NORTH : face == Direction.DOWN ? Direction.SOUTH : Direction.UP;
            Direction right = face.getAxis() == Direction.Axis.Y ? Direction.EAST : face.getCounterClockWise();
            Direction down = up.getOpposite();
            Direction left = right.getOpposite();

            var block = state.getBlock();
            boolean hasUp = level.getBlockState(pos.relative(up)).is(block);
            boolean hasRight = level.getBlockState(pos.relative(right)).is(block);
            boolean hasDown = level.getBlockState(pos.relative(down)).is(block);
            boolean hasLeft = level.getBlockState(pos.relative(left)).is(block);

            int mask = 0;
            if (hasUp) mask |= 0x01;
            if (hasRight) mask |= 0x02;
            if (hasDown) mask |= 0x04;
            if (hasLeft) mask |= 0x08;

            if (hasUp && hasRight && !level.getBlockState(pos.relative(up).relative(right)).is(block)) mask |= 0x10;
            if (hasRight && hasDown && !level.getBlockState(pos.relative(right).relative(down)).is(block)) mask |= 0x20;
            if (hasDown && hasLeft && !level.getBlockState(pos.relative(down).relative(left)).is(block)) mask |= 0x40;
            if (hasLeft && hasUp && !level.getBlockState(pos.relative(left).relative(up)).is(block)) mask |= 0x80;

            connections[face.ordinal()] = mask;
        }
        return data.derive().with(CONNECTIONS, connections).build();
    }

    @Override
    public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random, ModelData data, RenderType type) {
        int[] connections = data.get(CONNECTIONS);
        if (side == null || connections == null) return super.getQuads(state, side, random, data, type);

        return this.models[connections[side.ordinal()]].getQuads(state, side, random, data, type);
    }
}
