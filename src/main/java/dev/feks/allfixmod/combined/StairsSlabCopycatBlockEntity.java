package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity for the combined stairs+slab copycat. Extends the Copycats+
 * multi-state copycat BE (all its behaviour is inherited via the class and its
 * mixins); a dedicated BlockEntityType is registered for it so that the vanilla
 * type-validity check (type.isValid(state)) passes for our block.
 */
public class StairsSlabCopycatBlockEntity extends MultiStateCopycatBlockEntity {

    public StairsSlabCopycatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
