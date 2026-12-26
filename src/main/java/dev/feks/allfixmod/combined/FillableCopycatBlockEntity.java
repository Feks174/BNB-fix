package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.multistate.MultiStateCopycatBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block entity shared by all fillable copycat blocks (one BlockEntityType with
 * all of them as valid blocks). Extends the Copycats+ multi-state copycat BE;
 * all material storage and rendering behaviour is inherited.
 */
public class FillableCopycatBlockEntity extends MultiStateCopycatBlockEntity {

    public FillableCopycatBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
}
