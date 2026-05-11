package com.jad.bearhunter;

import com.jad.bearecosystem.city.api.Dog;
import com.jad.bearecosystem.city.api.Gun;

public class RentalContract {

    private final Gun gun;
    private final Dog dog;
    private final HunterTest owner;
    private int huntsRemaining;

    public RentalContract(Gun gun, Dog dog, HunterTest owner) {
        this.gun = gun;
        this.dog = dog;
        this.owner = owner;
        this.huntsRemaining = 3;
    }

    public void decrementHunts() {
        this.huntsRemaining--;
    }

    public boolean isExpired() {
        return this.huntsRemaining <= 0;
    }

    public Gun getGun() {
        return gun;
    }

    public Dog getDog() {
        return dog;
    }

    public HunterTest getOwner() {
        return owner;
    }
}
