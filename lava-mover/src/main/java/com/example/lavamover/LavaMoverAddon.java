package com.example.lavamover;

import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Modules;

public class LavaMoverAddon extends MeteorAddon {
    @Override
    public void onInitialize() {
        Modules.get().add(new LavaBucketMover());
    }

    @Override
    public String getPackage() {
        return "com.example.lavamover";
    }
}
