package com.github.teamfossilsarcheology.fossil.client.gui.debug;

import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFish;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import com.github.teamfossilsarcheology.fossil.network.debug.SyncDebugInfoMessage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.TextComponent;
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
        addWidget(CycleButton.onOffBuilder(baby).create(20, yPos += 30, 150, 20, new TextComponent("Baby"),
                (cycleButton, value) -> baby = value));
        addWidget(new DebugSlider(20, yPos += 30, 150, 20, new TextComponent("Scale: "), new TextComponent(""), 0.1, Math.max(2.5, scale), scale, 0.05, 2, true) {
            @Override
            protected void applyValue() {
                scale = stepSize * Math.round(Mth.lerp(value, minValue, maxValue) / stepSize);
                entity.setScale((float) scale);
            }
        });
        addWidget(new Button(20, yPos += 30, 150, 20, new TextComponent("Set Info"), button -> {
            MessageHandler.DEBUG_CHANNEL.sendToServer(new SyncDebugInfoMessage(entity.getId(), "", baby ? -1 : 0, (int) Math.round(scale * 1000), 0, 0, 0, 0));
        }, (button, poseStack, i, j) -> debugScreen.renderTooltip(poseStack, new TextComponent("Set the info above on the server"), i, j)));
    }

    @Override
    protected void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        super.render(poseStack, mouseX, mouseY, partialTick);
        int yPos = 5;
        drawString(poseStack, minecraft.font, new TextComponent("Baby: " + entity.isBaby()), 175, yPos += 30, 16777215);
        drawString(poseStack, minecraft.font, new TextComponent("Scale: " + entity.getScale()), 175, yPos += 30, 16777215);
    }
}
