package com.jad.bearhunter;

public interface HunterStrategy {

    void execute(HunterTest hunter);

    default void onBanned(HunterTest hunter) {
    }
}
