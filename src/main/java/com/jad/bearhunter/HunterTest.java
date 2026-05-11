package com.jad.bearhunter;

import com.jad.bearecosystem.city.api.*;
import com.jad.bearecosystem.forest.api.*;
import com.jad.bearhunter.behavior.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class HunterTest implements Hunter {

    private final HunterId hunterId;
    private final List<Dog> dogs;
    private final ArmoryService armoryService;
    private final KennelService kennelService;
    private final HuntService huntService;
    private final FurBuyerService furBuyerService;
    private final HunterStatusRegistryService hunterStatusRegistryService;
    private final List<Brouzouf> brouzoufs;
    private final BorrowBehavior borrowBehavior;
    private final EquipBehavior equipBehavior;
    private final HuntBehavior huntBehavior;
    private final SellBehavior sellBehavior;
    private final RepayBehavior repayBehavior;
    private Gun gun;
    private HunterStrategy strategy;

    public HunterTest(final String name,
                      final ArmoryService armoryService,
                      final KennelService kennelService,
                      final FurBuyerService furBuyerService,
                      final HuntService huntService,
                      final HunterStatusRegistryService hunterStatusRegistryService,
                      final BorrowBehavior borrowBehavior,
                      final EquipBehavior equipBehavior,
                      final HuntBehavior huntBehavior,
                      final SellBehavior sellBehavior,
                      final RepayBehavior repayBehavior) {
        this.hunterId = new HunterId(name);
        this.armoryService = armoryService;
        this.kennelService = kennelService;
        this.huntService = huntService;
        this.furBuyerService = furBuyerService;
        this.hunterStatusRegistryService = hunterStatusRegistryService;
        this.dogs = new ArrayList<>();
        this.gun = null;
        this.brouzoufs = new ArrayList<>();
        this.borrowBehavior = borrowBehavior;
        this.equipBehavior = equipBehavior;
        this.huntBehavior = huntBehavior;
        this.sellBehavior = sellBehavior;
        this.repayBehavior = repayBehavior;
    }

    // --- Accessors ---

    @Override
    public HunterId hunterId() {
        return this.hunterId;
    }

    @Override
    public Optional<Gun> getGun() {
        return Optional.ofNullable(this.gun);
    }

    public void setGun(Gun gun) {
        this.gun = gun;
    }

    @Override
    public List<Dog> getDogs() {
        return Collections.unmodifiableList(this.dogs);
    }

    public void addDog(Dog dog) {
        this.dogs.add(dog);
    }

    public void clearDogs() {
        this.dogs.clear();
    }

    public List<Brouzouf> getBrouzoufs() {
        return this.brouzoufs;
    }

    public ArmoryService getArmoryService() {
        return this.armoryService;
    }

    public KennelService getKennelService() {
        return this.kennelService;
    }

    public HuntService getHuntService() {
        return this.huntService;
    }

    public FurBuyerService getFurBuyerService() {
        return this.furBuyerService;
    }

    public HunterStatusRegistryService getHunterStatusRegistryService() {
        return this.hunterStatusRegistryService;
    }

    public HunterStrategy getStrategy() {
        return this.strategy;
    }

    public void setStrategy(HunterStrategy strategy) {
        this.strategy = strategy;
    }

    // --- Actions delegating to behaviors ---

    public void borrow() {
        if (this.borrowBehavior != null) this.borrowBehavior.borrow(this);
    }

    public void equip() {
        if (this.equipBehavior != null) this.equipBehavior.equip(this);
    }

    public Optional<DeadBear> hunt() {
        return this.huntBehavior != null ? this.huntBehavior.hunt(this) : Optional.empty();
    }

    public void sell(BearSkin skin) {
        if (this.sellBehavior != null) this.sellBehavior.sell(this, skin);
    }

    public void repay() {
        if (this.repayBehavior != null) this.repayBehavior.repay(this);
    }

    // --- Life cycle ---

    @Override
    public void run() {
        System.out.println("--- Début de la vie de " + this.hunterId() + " ---");
        while (this.brouzoufs.size() < 50) {
            if (this.hunterStatusRegistryService.isBanned(this.hunterId)) {
                System.out.println(this.hunterId() + " est banni. Arrêt du thread.");
                break;
            }
            try {
                this.strategy.execute(this);
            } catch (BannedHunterException e) {
                System.out.println(this.hunterId() + " a été banni. Arrêt du thread.");
                this.strategy.onBanned(this);
                break;
            } catch (Exception e) {
                System.err.println(this.hunterId() + " : erreur inattendue -> " + e.getMessage());
            }
        }
        System.out.println("--- " + this.hunterId() + " se retire. ---");
    }
}
