package com.jad.bearhunter.observer;

public interface EquipmentSubject {
    void subscribe(EquipmentObserver observer);

    void unsubscribe(EquipmentObserver observer);

    void notifySubscribers();
}
