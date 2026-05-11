package com.jad.bearhunter;

import com.jad.bearecosystem.city.api.Brouzouf;
import com.jad.bearecosystem.forest.api.BannedHunterException;
import com.jad.bearecosystem.forest.api.DeadBear;
import com.jad.bearhunter.observer.EquipmentObserver;

import java.util.List;
import java.util.Optional;

public class ClassicHunterStrategy implements HunterStrategy, EquipmentObserver {

    private boolean equipmentAlertReceived = false;
    private RentalContract currentRentalContract = null;

    @Override
    public void onEquipmentAvailable() {
        this.equipmentAlertReceived = true;
    }

    @Override
    public void onBanned(HunterTest hunter) {
        if (this.currentRentalContract != null) {
            System.out.println(hunter.hunterId() + " banni : retour du matériel de location au propriétaire.");
            RentalDesk.getInstance().returnEquipment(this.currentRentalContract);
            this.currentRentalContract = null;
        }
    }

    @Override
    public void execute(HunterTest hunter) {
        tryRent(hunter);
        hunter.borrow();
        hunter.equip();
        Optional<DeadBear> kill = hunter.hunt();
        handleRentalContract(hunter);
        if (kill.isPresent()) {
            hunter.sell(kill.get().getSkin());
            hunter.repay();
        }
    }

    private void tryRent(HunterTest hunter) {
        if (!this.equipmentAlertReceived || hunter.getGun().isPresent() || !hunter.getDogs().isEmpty()) {
            return;
        }
        borrowToRent(hunter);
        rentIfPossible(hunter);
    }

    private void borrowToRent(HunterTest hunter) {
        if (hunter.getBrouzoufs().size() >= 2) {
            return;
        }
        synchronized (hunter.getFurBuyerService()) {
            try {
                System.out.println(hunter.hunterId() + " emprunte pour pouvoir louer.");
                List<Brouzouf> obtained = hunter.getFurBuyerService().lend(hunter, 6);
                hunter.getBrouzoufs().addAll(obtained);
            } catch (BannedHunterException e) {
                throw e;
            } catch (Exception e) {
                System.err.println(hunter.hunterId() + " : erreur lors de l'emprunt pour louer -> " + e.getMessage());
            }
        }
    }

    private void rentIfPossible(HunterTest hunter) {
        if (hunter.getBrouzoufs().size() >= 2) {
            RentalContract contract = RentalDesk.getInstance().rentEquipment(hunter);
            if (contract != null) {
                this.currentRentalContract = contract;
                hunter.setGun(contract.getGun());
                hunter.addDog(contract.getDog());
                System.out.println(hunter.hunterId() + " a loué l'équipement avec succès !");
            }
        }
        this.equipmentAlertReceived = false;
    }

    private void handleRentalContract(HunterTest hunter) {
        if (this.currentRentalContract == null) {
            return;
        }
        this.currentRentalContract.decrementHunts();
        if (this.currentRentalContract.isExpired()) {
            System.out.println(hunter.hunterId() + " : fin du contrat de location (3 chasses). Restitution du matériel...");
            RentalDesk.getInstance().returnEquipment(this.currentRentalContract);
            this.currentRentalContract = null;
            hunter.setGun(null);
            hunter.clearDogs();
        }
    }
}
