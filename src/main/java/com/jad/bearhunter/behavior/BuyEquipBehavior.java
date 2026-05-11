package com.jad.bearhunter.behavior;

import com.jad.bearecosystem.city.api.Brouzouf;
import com.jad.bearecosystem.city.api.Dog;
import com.jad.bearecosystem.city.api.Gun;
import com.jad.bearecosystem.forest.api.BannedHunterException;
import com.jad.bearhunter.HunterTest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BuyEquipBehavior implements EquipBehavior {

    private static List<Brouzouf> withdraw(List<Brouzouf> source, int amount) {
        List<Brouzouf> taken = new ArrayList<>(source.subList(0, amount));
        source.subList(0, amount).clear();
        return taken;
    }

    @Override
    public void equip(HunterTest hunter) {
        buyGun(hunter);
        buyDog(hunter);
    }

    private void buyGun(HunterTest hunter) {
        if (hunter.getGun().isPresent() || hunter.getBrouzoufs().size() < 4) {
            return;
        }
        synchronized (hunter.getArmoryService()) {
            try {
                List<Brouzouf> payment = withdraw(hunter.getBrouzoufs(), 4);
                Optional<Gun> gun = hunter.getArmoryService().sellGun(hunter, payment);
                if (gun.isPresent()) {
                    hunter.setGun(gun.get());
                    System.out.println(hunter.hunterId() + " : Fusil acheté. Reste " + hunter.getBrouzoufs().size() + " brouzoufs.");
                } else {
                    hunter.getBrouzoufs().addAll(payment);
                }
            } catch (BannedHunterException e) {
                throw e;
            } catch (Exception e) {
                System.err.println(hunter.hunterId() + " : Erreur à l'armurerie -> " + e.getMessage());
            }
        }
    }

    private void buyDog(HunterTest hunter) {
        if (!hunter.getDogs().isEmpty() || hunter.getBrouzoufs().size() < 2) {
            return;
        }
        synchronized (hunter.getKennelService()) {
            try {
                List<Brouzouf> payment = withdraw(hunter.getBrouzoufs(), 2);
                Optional<Dog> dog = hunter.getKennelService().sellDog(hunter, "Tibo", payment);
                if (dog.isPresent()) {
                    hunter.addDog(dog.get());
                    System.out.println(hunter.hunterId() + " : Chien adopté. Reste " + hunter.getBrouzoufs().size() + " brouzoufs.");
                } else {
                    hunter.getBrouzoufs().addAll(payment);
                }
            } catch (BannedHunterException e) {
                throw e;
            } catch (Exception e) {
                System.err.println(hunter.hunterId() + " : Erreur au chenil -> " + e.getMessage());
            }
        }
    }
}
