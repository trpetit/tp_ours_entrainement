package com.jad.bearhunter;

public class LenderStrategy extends ClassicHunterStrategy {

    private boolean debtFree = false;

    @Override
    public void execute(HunterTest hunter) {
        checkDebts(hunter);
        if (!debtFree) {
            super.execute(hunter);
        } else {
            depositEquipmentAtDesk(hunter);
        }
    }

    private void checkDebts(HunterTest hunter) {
        if (debtFree) {
            return;
        }
        if (hunter.getHunterStatusRegistryService().hasAlreadyBorrowed(hunter.hunterId())) {
            if (hunter.getHunterStatusRegistryService().getBorrowedCount(hunter.hunterId()) == 0) {
                this.debtFree = true;
                System.out.println(hunter.hunterId() + " n'a plus de dettes ! Il devient prêteur.");
            }
        }
    }

    private void depositEquipmentAtDesk(HunterTest hunter) {
        if (hunter.getGun().isPresent() && !hunter.getDogs().isEmpty()) {
            RentalDesk.getInstance().depositEquipment(hunter);
        }
    }
}
