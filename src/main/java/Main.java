import com.jad.bearecosystem.api.BearEcosystem;
import com.jad.bearecosystem.city.api.ArmoryService;
import com.jad.bearecosystem.city.api.FurBuyerService;
import com.jad.bearecosystem.city.api.KennelService;
import com.jad.bearecosystem.forest.api.HuntService;
import com.jad.bearecosystem.forest.api.Hunter;
import com.jad.bearecosystem.forest.api.HunterStatusRegistryService;
import com.jad.bearhunter.CityTraderStrategy;
import com.jad.bearhunter.ClassicHunterStrategy;
import com.jad.bearhunter.HunterTest;
import com.jad.bearhunter.behavior.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public enum Main {
    ;

    static final int WAITING_TIME_BEFORE_SCAN_HUNTERS = 10000;
    static final int NUMBER_OF_HUNTERS = 100;

    public static void main(String[] args) {
        BearEcosystem ecosystem = BearEcosystem.create();
        List<Hunter> hunters = Main.createHunters(ecosystem);
        long delaySeconds = 1L;
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(Math.max(1, hunters.size()));
        for (Hunter h : hunters) {
            scheduler.schedule(h, delaySeconds, TimeUnit.SECONDS);
        }
        int activeHunters = 0;
        int bannedHunters = 0;
        do {
            try {
                Thread.sleep(Main.WAITING_TIME_BEFORE_SCAN_HUNTERS);
                activeHunters = ecosystem.getHunterStatusRegistry().countActiveHunters();
                bannedHunters = ecosystem.getHunterStatusRegistry().countBannedHunters();
                System.out.println("Chasseurs actifs : " + activeHunters + "  Chasseurs bannis : " + bannedHunters);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                System.err.println(exception.getMessage());
            }
        } while (activeHunters != 0);
        scheduler.shutdown();
    }

    private static List<Hunter> createHunters(final BearEcosystem ecosystem) {
        ArmoryService armory = ecosystem.getArmoryService();
        KennelService kennel = ecosystem.getKennelService();
        FurBuyerService furBuyer = ecosystem.getFurBuyerService();
        HuntService huntService = ecosystem.getHuntService();
        HunterStatusRegistryService hunterStatusRegistry = ecosystem.getHunterStatusRegistry();

        List<Hunter> hunters = new ArrayList<>();
        for (int i = 0; i < Main.NUMBER_OF_HUNTERS; i++) {
            HunterTest hunter;
            if (i < CityTraderStrategy.NUMBER_OF_CITY_TRADERS) {
                hunter = new HunterTest("Trader" + i,
                        armory, kennel, furBuyer, huntService, hunterStatusRegistry,
                        null,
                        null,
                        null,
                        null,
                        null);
                hunter.setStrategy(new CityTraderStrategy());
            } else if (i == Main.NUMBER_OF_HUNTERS - 1) {
                hunter = new HunterTest("Faussaire",
                        armory, kennel, furBuyer, huntService, hunterStatusRegistry,
                        new ClassicBorrowBehavior(),
                        new BuyEquipBehavior(),
                        new ForestHuntBehavior(),
                        new FakeQualitySellBehavior(new QueueSellBehavior()),
                        new StandardRepayBehavior());
                hunter.setStrategy(new ClassicHunterStrategy());
            } else {
                hunter = new HunterTest("Hunter" + i,
                        armory, kennel, furBuyer, huntService, hunterStatusRegistry,
                        new ClassicBorrowBehavior(),
                        new BuyEquipBehavior(),
                        new ForestHuntBehavior(),
                        new QueueSellBehavior(),
                        new StandardRepayBehavior());
                hunter.setStrategy(new ClassicHunterStrategy());
            }
            hunters.add(hunter);
        }
        return hunters;
    }
}
