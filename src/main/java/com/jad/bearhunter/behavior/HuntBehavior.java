package com.jad.bearhunter.behavior;

import com.jad.bearecosystem.forest.api.DeadBear;
import com.jad.bearhunter.HunterTest;

import java.util.Optional;

public interface HuntBehavior {

    Optional<DeadBear> hunt(HunterTest hunter);
}
