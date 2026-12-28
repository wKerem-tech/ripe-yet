package io.github.wkeremtech.ripeyet;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.BeehiveBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/** What a block has to tell. {@code max} 0 means there is no bar to draw. */
public record Reading(Component text, int value, int max) {
    public boolean done() {
        return max > 0 && value >= max;
    }

    /** Null for blocks without progress. */
    public static Reading of(BlockState state) {
        if (state.getBlock() instanceof CropBlock crop) return grown(crop.getAge(state), crop.getMaxAge());
        if (state.getBlock() instanceof StemBlock) return grown(state.getValue(StemBlock.AGE), StemBlock.MAX_AGE);
        if (state.getBlock() instanceof NetherWartBlock) return grown(state.getValue(NetherWartBlock.AGE), NetherWartBlock.MAX_AGE);
        if (state.getBlock() instanceof CocoaBlock) return grown(state.getValue(CocoaBlock.AGE), CocoaBlock.MAX_AGE);
        if (state.getBlock() instanceof SweetBerryBushBlock) return grown(state.getValue(SweetBerryBushBlock.AGE), SweetBerryBushBlock.MAX_AGE);
        if (state.getBlock() instanceof PitcherCropBlock) return grown(state.getValue(PitcherCropBlock.AGE), PitcherCropBlock.MAX_AGE);
        if (state.is(Blocks.TORCHFLOWER)) return grown(1, 1);
        if (state.getBlock() instanceof BeehiveBlock) {
            int honey = state.getValue(BeehiveBlock.HONEY_LEVEL);
            return new Reading(Component.translatable("ripe-yet.honey", honey, 5), honey, 5);
        }
        if (state.getBlock() instanceof ComposterBlock) {
            int level = state.getValue(ComposterBlock.LEVEL);
            if (level == 8) return new Reading(Component.translatable("ripe-yet.ready"), 1, 1);
            return filled(level, 7);
        }
        if (state.getBlock() instanceof LayeredCauldronBlock) return filled(state.getValue(LayeredCauldronBlock.LEVEL), 3);
        if (state.is(Blocks.LAVA_CAULDRON)) return filled(3, 3);
        if (state.getBlock() instanceof CakeBlock) {
            int left = 7 - state.getValue(CakeBlock.BITES);
            return new Reading(left == 1 ? Component.translatable("ripe-yet.slice") : Component.translatable("ripe-yet.slices", left), left, 0);
        }
        if (state.getBlock() instanceof RespawnAnchorBlock) return filled(state.getValue(RespawnAnchorBlock.CHARGE), 4);
        if (state.is(Blocks.TURTLE_EGG) || state.is(Blocks.SNIFFER_EGG)) return percent(state, BlockStateProperties.HATCH, 2);
        if (state.is(Blocks.DRIED_GHAST)) return percent(state, BlockStateProperties.DRIED_GHAST_HYDRATION_LEVELS, 3);
        if (state.getBlock() instanceof FarmBlock) {
            boolean wet = state.getValue(FarmBlock.MOISTURE) == FarmBlock.MAX_MOISTURE;
            return new Reading(Component.translatable(wet ? "ripe-yet.wet" : "ripe-yet.dry"), 0, 0);
        }
        if (state.getBlock() instanceof RedStoneWireBlock) {
            return new Reading(Component.translatable("ripe-yet.power", state.getValue(RedStoneWireBlock.POWER)), 0, 0);
        }
        return null;
    }

    private static Reading grown(int age, int max) {
        Component text = age >= max ? Component.translatable("ripe-yet.ripe") : Component.literal(age * 100 / max + "%");
        return new Reading(text, age, max);
    }

    private static Reading percent(BlockState state, IntegerProperty property, int max) {
        int value = state.getValue(property);
        return new Reading(Component.literal(value * 100 / max + "%"), value, max);
    }

    private static Reading filled(int value, int max) {
        Component text = value == 0 ? Component.translatable("ripe-yet.none") : Component.translatable("ripe-yet.filled", value, max);
        return new Reading(text, value, max);
    }
}
