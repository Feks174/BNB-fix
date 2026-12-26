package dev.feks.allfixmod.combined;

import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * The fillable post: a thin 4x4 column along the clicked axis with a fillable
 * cavity around it.
 */
public class FillablePostBlock extends FillableColumnBlock {

    public FillablePostBlock(BlockBehaviour.Properties properties) {
        super(properties, 6);
    }
}