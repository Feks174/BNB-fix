package dev.feks.allfixmod.combined;

import com.copycatsplus.copycats.foundation.copycat.model.CopycatModelCore;

import java.util.List;

/**
 * Shared model core plumbing for fillable copycat blocks: registers the
 * "shape" and "cavity" multi-state parts.
 */
public abstract class FillableModelCore extends CopycatModelCore {

    @Override
    public void registerModels(List<ModelEntry> entries) {
        registerMultiStatePart(entries, FillableCopycatBlock.PART_SHAPE, false);
        registerMultiStatePart(entries, FillableCopycatBlock.PART_CAVITY, false);
    }
}
