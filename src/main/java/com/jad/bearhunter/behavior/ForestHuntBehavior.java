package com.jad.bearhunter.behavior;

import com.jad.bearecosystem.forest.api.BannedHunterException;
import com.jad.bearecosystem.forest.api.DeadBear;
import com.jad.bearhunter.HunterTest;

import java.util.Optional;

public class ForestHuntBehavior implements HuntBehavior {

    @Override
    public Optional<DeadBear> hunt(HunterTest hunter) {
        if (hunter.getGun().isEmpty() || hunter.getDogs().isEmpty()) {
            return Optional.empty();
        }
        try {
            System.out.println(hunter.hunterId() + " part chasser...");
            Optional<DeadBear> result = hunter.getHuntService().hunt(hunter);
            if (result.isPresent()) {
                System.out.println(hunter.hunterId() + " : Chasse réussie ! Un ours a été tué.");
            } else {
                System.out.println(hunter.hunterId() + " : Rentre bredouille...");
            }
            return result;
        } catch (BannedHunterException e) {
            throw e;
        } catch (Exception e) {
            System.err.println(hunter.hunterId() + " : Erreur durant la chasse -> " + e.getMessage());
            return Optional.empty();
        }
    }
}
