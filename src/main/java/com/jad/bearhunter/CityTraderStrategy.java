package com.jad.bearhunter;

import com.jad.bearecosystem.city.api.Brouzouf;
import com.jad.bearecosystem.forest.api.BearSkin;
import com.jad.bearecosystem.forest.api.SkinQuality;

import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;

public class CityTraderStrategy implements HunterStrategy {

    public static final int NUMBER_OF_CITY_TRADERS = 2;
    private static final LinkedBlockingQueue<Sale> skinBox = new LinkedBlockingQueue<>();

    public static void addBearSkin(HunterTest hunter, BearSkin skin) {
        skinBox.add(new Sale(hunter, skin));
    }

    private static int[] calculateShares(SkinQuality quality) {
        return switch (quality) {
            case HIGH -> new int[]{2, 3};
            case MEDIUM -> new int[]{1, 2};
            default -> new int[]{1, 0};
        };
    }

    @Override
    public void execute(HunterTest trader) {
        Sale sale = skinBox.poll();
        if (sale != null) {
            sellAtMarket(trader, sale);
        }
    }

    private void sellAtMarket(HunterTest trader, Sale sale) {
        System.out.println("(Citadin) " + trader.hunterId() + " prend une peau de " + sale.hunter().hunterId());
        synchronized (trader.getFurBuyerService()) {
            try {
                List<Brouzouf> revenue = trader.getFurBuyerService().buyFur(trader, sale.bearSkin());
                if (revenue != null && !revenue.isEmpty()) {
                    distributeRevenue(trader, sale, revenue);
                }
            } catch (Exception e) {
                System.err.println(trader.hunterId() + " : erreur lors de la vente -> " + e.getMessage());
            }
        }
    }

    private void distributeRevenue(HunterTest trader, Sale sale, List<Brouzouf> revenue) {
        boolean isBanned = trader.getHunterStatusRegistryService().isBanned(sale.hunter().hunterId());
        if (isBanned) {
            trader.getBrouzoufs().addAll(revenue);
            System.out.println(sale.hunter().hunterId() + " est banni, " + trader.hunterId() + " récupère tout !");
            System.out.println("(Citadin) " + trader.hunterId() + " possède désormais " + trader.getBrouzoufs().size() + " brouzoufs.");
            return;
        }
        int[] shares = calculateShares(sale.bearSkin().getQuality());
        int commission = shares[0];
        int hunterShare = shares[1];
        trader.getBrouzoufs().addAll(revenue.subList(0, commission));
        if (hunterShare > 0) {
            sale.hunter().getBrouzoufs().addAll(revenue.subList(commission, revenue.size()));
            System.out.println("Vente terminée : " + sale.hunter().hunterId() + " reçoit " + hunterShare + " brouzoufs.");
        }
        System.out.println("(Citadin) " + trader.hunterId() + " possède désormais " + trader.getBrouzoufs().size() + " brouzoufs.");
    }

    private record Sale(HunterTest hunter, BearSkin bearSkin) {
    }
}
