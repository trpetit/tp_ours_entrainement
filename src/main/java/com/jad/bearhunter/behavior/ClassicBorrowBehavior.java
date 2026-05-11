package com.jad.bearhunter.behavior;

import com.jad.bearecosystem.city.api.Brouzouf;
import com.jad.bearecosystem.forest.api.BannedHunterException;
import com.jad.bearhunter.HunterTest;

import java.util.List;

public class ClassicBorrowBehavior implements BorrowBehavior {

    @Override
    public void borrow(HunterTest hunter) {
        if (hunter.getBrouzoufs().size() < 6 && hunter.getGun().isEmpty()) {
            synchronized (hunter.getFurBuyerService()) {
                try {
                    System.out.println(hunter.hunterId() + " demande un prêt...");
                    List<Brouzouf> obtained = hunter.getFurBuyerService().lend(hunter, 6);
                    hunter.getBrouzoufs().addAll(obtained);
                    System.out.println(hunter.hunterId() + " : Prêt accordé. Solde : " + hunter.getBrouzoufs().size() + " brouzoufs.");
                } catch (BannedHunterException e) {
                    throw e;
                } catch (Exception e) {
                    System.err.println(hunter.hunterId() + " : Erreur lors du prêt -> " + e.getMessage());
                }
            }
        }
    }
}
