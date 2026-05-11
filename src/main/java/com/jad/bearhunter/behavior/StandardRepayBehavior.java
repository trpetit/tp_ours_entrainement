package com.jad.bearhunter.behavior;

import com.jad.bearecosystem.city.api.Brouzouf;
import com.jad.bearhunter.HunterTest;

import java.util.ArrayList;
import java.util.List;

public class StandardRepayBehavior implements RepayBehavior {

    private static List<Brouzouf> withdraw(List<Brouzouf> source, int amount) {
        List<Brouzouf> taken = new ArrayList<>(source.subList(0, amount));
        source.subList(0, amount).clear();
        return taken;
    }

    @Override
    public void repay(HunterTest hunter) {
        if (!hunter.getHunterStatusRegistryService().hasAlreadyBorrowed(hunter.hunterId())) {
            return;
        }
        int debt = hunter.getHunterStatusRegistryService().getBorrowedCount(hunter.hunterId());
        if (debt <= 0) {
            return;
        }
        int toRepay = Math.min(debt, hunter.getBrouzoufs().size());
        if (toRepay <= 0) {
            System.out.println(hunter.hunterId() + " : Dette de " + debt + " brouzoufs restante, solde insuffisant.");
            return;
        }
        System.out.println(hunter.hunterId() + " : Remboursement en cours. Dette : " + debt + ", versement : " + toRepay + " brouzoufs.");
        synchronized (hunter.getFurBuyerService()) {
            try {
                List<Brouzouf> payment = withdraw(hunter.getBrouzoufs(), toRepay);
                List<Brouzouf> change = hunter.getFurBuyerService().repay(hunter, payment);
                hunter.getBrouzoufs().addAll(change);
                int remaining = hunter.getHunterStatusRegistryService().getBorrowedCount(hunter.hunterId());
                System.out.println(hunter.hunterId() + " : Remboursement effectué. Dette restante : " + remaining + ". Solde : " + hunter.getBrouzoufs().size() + " brouzoufs.");
            } catch (Exception e) {
                System.err.println(hunter.hunterId() + " : Erreur lors du remboursement -> " + e.getMessage());
            }
        }
    }
}
