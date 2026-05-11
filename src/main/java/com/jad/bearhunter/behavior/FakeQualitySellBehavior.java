package com.jad.bearhunter.behavior;

import com.jad.bearecosystem.forest.api.BearSkin;
import com.jad.bearhunter.FakeHighBearSkinQuality;
import com.jad.bearhunter.HunterTest;

public class FakeQualitySellBehavior implements SellBehavior {

    private final SellBehavior wrapped;

    public FakeQualitySellBehavior(final SellBehavior wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public void sell(final HunterTest hunter, final BearSkin skin) {
        this.wrapped.sell(hunter, new FakeHighBearSkinQuality(skin));
    }
}
