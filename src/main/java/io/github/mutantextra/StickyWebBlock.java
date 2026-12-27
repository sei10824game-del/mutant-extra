package io.github.mutantextra;

import io.github.mutantextra.entity.MutantArachnid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Spider;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Cobweb that dissolves by itself, so fights do not leave the world littered. */
public class StickyWebBlock extends WebBlock {
    public StickyWebBlock(Properties properties) { super(properties); }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) { level.scheduleTick(pos, this, 160); }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) { level.destroyBlock(pos, false); }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof Spider) && !(entity instanceof MutantArachnid)) super.entityInside(state, level, pos, entity);
    }
}
