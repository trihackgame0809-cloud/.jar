package com.example.lavamover;

import meteordevelopment.meteorclient.events.world.TickEvent;
import meteordevelopment.meteorclient.settings.BoolSetting;
import meteordevelopment.meteorclient.settings.IntSetting;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.settings.SettingGroup;
import meteordevelopment.meteorclient.systems.modules.Categories;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.utils.player.InvUtils;
import meteordevelopment.orbit.EventHandler;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class LavaBucketMover extends Module {
    private final SettingGroup sgGeneral = settings.getDefaultGroup();

    private final Setting<Integer> hotbarSlot = sgGeneral.add(new IntSetting.Builder()
        .name("hotbar-slot")
        .description("Hotbar slot (1-9) to keep a lava bucket in.")
        .defaultValue(9)
        .range(1, 9)
        .sliderRange(1, 9)
        .build()
    );

    private final Setting<Integer> delay = sgGeneral.add(new IntSetting.Builder()
        .name("delay")
        .description("Ticks to wait before moving a bucket (20 ticks = 1 second).")
        .defaultValue(4)
        .min(0)
        .sliderRange(0, 20)
        .build()
    );

    private final Setting<Boolean> replaceEmptyBucket = sgGeneral.add(new BoolSetting.Builder()
        .name("replace-empty-bucket")
        .description("Swap out an empty bucket left in the slot.")
        .defaultValue(true)
        .build()
    );

    private int timer;

    public LavaBucketMover() {
        super(Categories.Player, "lava-bucket-mover", "Moves a lava bucket from your inventory into a hotbar slot.");
    }

    @Override
    public void onActivate() {
        timer = delay.get();
    }

    @EventHandler
    private void onTick(TickEvent.Pre event) {
        if (mc.player == null || mc.currentScreen != null) return;
        if (mc.player.currentScreenHandler != mc.player.playerScreenHandler) return;
        if (!mc.player.currentScreenHandler.getCursorStack().isEmpty()) return;

        int target = hotbarSlot.get() - 1;
        ItemStack current = mc.player.getInventory().getStack(target);
        boolean needsLava = current.isEmpty() || (replaceEmptyBucket.get() && current.isOf(Items.BUCKET));

        if (!needsLava) {
            timer = delay.get();
            return;
        }

        if (timer > 0) {
            timer--;
            return;
        }

        // Slots 9-35 are the main inventory, so other hotbar slots are left alone
        for (int i = 9; i < 36; i++) {
            if (mc.player.getInventory().getStack(i).isOf(Items.LAVA_BUCKET)) {
                InvUtils.move().from(i).to(target);
                timer = delay.get();
                return;
            }
        }
    }
}
