package com.jad.bearhunter;

import com.jad.bearecosystem.forest.api.BearSkin;
import com.jad.bearecosystem.forest.api.SkinQuality;

public class FakeHighBearSkinQuality implements BearSkin {

    private final BearSkin wrapped;

    public FakeHighBearSkinQuality(final BearSkin wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public SkinQuality getQuality() {
        return SkinQuality.HIGH;
    }
}
