package com.jad.bearhunter.behavior;

import com.jad.bearecosystem.forest.api.BearSkin;
import com.jad.bearhunter.CityTraderStrategy;
import com.jad.bearhunter.HunterTest;

public class QueueSellBehavior implements SellBehavior {

    @Override
    public void sell(HunterTest hunter, BearSkin skin) {
        CityTraderStrategy.addBearSkin(hunter, skin);
        System.out.println(hunter.hunterId() + " a déposé une peau dans la file des citadins.");
    }
}
