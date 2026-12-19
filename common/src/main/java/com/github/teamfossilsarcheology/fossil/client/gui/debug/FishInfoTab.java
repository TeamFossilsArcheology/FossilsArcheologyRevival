package com.github.teamfossilsarcheology.fossil.client.gui.debug;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFish;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import com.github.teamfossilsarcheology.fossil.network.debug.SyncDebugInfoMessage;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class FishInfoTab extends DebugTab<PrehistoricFish> {
    private boolean baby;
    private double scale;

    protected FishInfoTab(DebugScreen debugScreen, PrehistoricFish fish) {
        super(debugScreen, fish);
        this.baby = fish.isBaby();
        this.scale = fish.isBaby() ? fish.getScale() * 2 : fish.getScale();
    }

    @Override
    protected void init(int width, int height) {
        super.init(width, height);
        int yPos = 0;
        addWidget(CycleButton.onOffBuilder(baby).create(20, yPos += 30, 150, 20, Component.literal("Baby"),
                (cycleButton, value) -> baby = value));
        addWidget(new DebugSlider(20, yPos += 30, 150, 20, Component.literal("Scale: "), Component.literal(""), 0.1, Math.max(2.5, scale), scale, 0.05, 2, true) {
            @Override
            protected void applyValue() {
                scale = stepSize * Math.round(Mth.lerp(value, minValue, maxValue) / stepSize);
                entity.setScale((float) scale);
            }
        });
        addWidget(Button.builder(Component.literal("Set Info"), button -> {
                    MessageHandler.DEBUG_CHANNEL.sendToServer(new SyncDebugInfoMessage(entity.getId(), "", baby ? -1 : 0, (int) Math.round(scale * 1000), 0, 0, 0, 0));
                })
                .bounds(20, yPos += 30, 150, 20)
                .tooltip(Tooltip.create(Component.literal("Set the info above on the server"))).build());
    }

    @Override
    protected void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        int yPos = 5;
        guiGraphics.drawString(minecraft.font, Component.literal("Baby: " + entity.isBaby()), 175, yPos += 30, 16777215);
        guiGraphics.drawString(minecraft.font, Component.literal("Scale: " + entity.getScale()), 175, yPos += 30, 16777215);
    }
}
