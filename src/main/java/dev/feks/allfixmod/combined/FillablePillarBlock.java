package dev.feks.allfixmod.combined;

import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The fillable pillar: an 8x8 column along the clicked axis with a fillable
 * cavity in the corners.
 */
public class FillablePillarBlock extends FillableColumnBlock {

    public FillablePillarBlock(BlockBehaviour.Properties properties) {
        super(properties, 4);
    }
}
