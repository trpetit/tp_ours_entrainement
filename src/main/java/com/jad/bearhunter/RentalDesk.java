package com.jad.bearhunter;

import com.jad.bearhunter.observer.EquipmentObserver;
import com.jad.bearhunter.observer.EquipmentSubject;

import java.util.ArrayList;
import java.util.List;

public class RentalDesk implements EquipmentSubject {

    private static final RentalDesk INSTANCE = new RentalDesk();

    private final List<EquipmentObserver> subscribers = new ArrayList<>();
    private RentalContract currentContract = null;

    private RentalDesk() {
    }

    public static RentalDesk getInstance() {
        return INSTANCE;
    }

    @Override
    public synchronized void subscribe(EquipmentObserver observer) {
        if (!subscribers.contains(observer)) {
            subscribers.add(observer);
        }
    }

    @Override
    public synchronized void unsubscribe(EquipmentObserver observer) {
        subscribers.remove(observer);
    }

    @Override
    public synchronized void notifySubscribers() {
        for (EquipmentObserver subscriber : subscribers) {
            subscriber.onEquipmentAvailable();
        }
    }

    public synchronized void depositEquipment(HunterTest owner) {
        if (this.currentContract == null && owner.getGun().isPresent() && !owner.getDogs().isEmpty()) {
            this.currentContract = new RentalContract(owner.getGun().get(), owner.getDogs().get(0), owner);
            owner.setGun(null);
            owner.clearDogs();
            System.out.println("COMPTOIR : " + owner.hunterId() + " propose son équipement. Notification des abonnés...");
            notifySubscribers();
        }
    }

    public synchronized RentalContract rentEquipment(HunterTest renter) {
        if (this.currentContract != null && renter.getBrouzoufs().size() >= 2) {
            currentContract.getOwner().getBrouzoufs().add(renter.getBrouzoufs().remove(0));
            currentContract.getOwner().getBrouzoufs().add(renter.getBrouzoufs().remove(0));
            RentalContract signed = this.currentContract;
            this.currentContract = null;
            if (renter.getStrategy() instanceof EquipmentObserver observer) {
                unsubscribe(observer);
            }
            return signed;
        }
        return null;
    }

    public synchronized void returnEquipment(RentalContract contract) {
        HunterTest owner = contract.getOwner();
        owner.setGun(contract.getGun());
        owner.addDog(contract.getDog());
        System.out.println("COMPTOIR : Matériel rendu à " + owner.hunterId());
    }
}
