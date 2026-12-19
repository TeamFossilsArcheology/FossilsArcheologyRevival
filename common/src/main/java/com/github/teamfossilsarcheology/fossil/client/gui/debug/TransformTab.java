package com.github.teamfossilsarcheology.fossil.client.gui.debug;

import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import com.github.teamfossilsarcheology.fossil.network.debug.C2SPositionMessage;
import com.github.teamfossilsarcheology.fossil.network.debug.C2SRotationMessage;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class TransformTab<E extends Entity> extends DebugTab<E> {
    private float rotYBase;
    private float rotXBase;
    private final Vec3 positionBase;

    protected TransformTab(DebugScreen debugScreen, @NotNull E entity) {
        super(debugScreen, entity);
        this.rotYBase = entity instanceof LivingEntity living ? living.yBodyRot : entity.getYRot();
        this.rotXBase = entity.getXRot();
        this.positionBase = entity.position();
    }


    @Override
    protected void init(int width, int height) {
        super.init(width, height);
        int yLeft = 0;
        DebugSlider sliderY = addWidget(
                new DebugSlider(20, 30 + (yLeft++) * 30, width / 4, 20, Component.literal("Rotation Y: "), Component.literal(""), 0, 360, 0, 5, 3,
                        true) {
                    @Override
                    protected void applyValue() {
                        float rotY = (float) (stepSize * Math.round(Mth.lerp(value, minValue, maxValue) / stepSize));
                        float newRot = (rotYBase + rotY) % 360;
                        MessageHandler.DEBUG_CHANNEL.sendToServer(new C2SRotationMessage(entity.getId(), newRot, C2SRotationMessage.Y_ROT));
                        entity.setYBodyRot(newRot);
                        entity.setYRot(newRot);
                        entity.setYHeadRot(newRot);
                    }
                });
        DebugSlider sliderX = addWidget(
                new DebugSlider(20, 30 + (yLeft++) * 30, width / 4, 20, Component.literal("Rotation X: "), Component.literal(""), 0, 360, 0, 5, 3,
                        true) {
                    @Override
                    protected void applyValue() {
                        float rotX = (float) (stepSize * Math.round(Mth.lerp(value, minValue, maxValue) / stepSize));
                        float newRot = (rotXBase + rotX) % 360;
                        MessageHandler.DEBUG_CHANNEL.sendToServer(new C2SRotationMessage(entity.getId(), newRot, C2SRotationMessage.X_ROT));
                        entity.setXRot(newRot);
                    }
                });
        addWidget(new Button(20, 30 + (yLeft++) * 30, width / 6, 20, Component.literal("Reset Rotation"), button -> {
            rotYBase = 0;
            rotXBase = 0;
            sliderY.setSliderValue(0, true);
            sliderX.setSliderValue(0, true);
        }, (button, poseStack, i, j) -> {
            debugScreen.renderTooltip(poseStack, Component.literal("client side only"), i, j);
        }));
        addPositionWidgets(20, 120, width / 4);
    }

    private void addPositionWidgets(int x, int y, int widgetWidth) {
        int rowHeight = 22;
        List<DebugSlider> sliders = new ArrayList<>();
        for (Direction.Axis axis : Direction.Axis.values()) {
            MutableComponent prefix = Component.literal("Move " + axis.getName().toUpperCase(Locale.ROOT) + ": ");
            DebugSlider slider = addWidget(new DebugSlider(x, y + rowHeight * axis.ordinal(), widgetWidth, 20, prefix, Component.literal(""), -10, 10, 0, 0.05, 3, true) {
                @Override
                protected void applyValue() {
                    double position = positionBase.get(axis) + getValue();
                    MessageHandler.DEBUG_CHANNEL.sendToServer(new C2SPositionMessage(entity.getId(), axis, position));
                    if (entity.isControlledByLocalInstance()) {
                        entity.setPos(entity.position().with(axis, position));
                    }
                }

                @Override
                public void renderToolTip(PoseStack poseStack, int mouseX, int mouseY) {
                    debugScreen.renderTooltip(poseStack, Component.literal("Arrow keys for small steps. Disable AI to prevent the mob from falling"), mouseX, mouseY);
                }
            });
            sliders.add(slider);
        }
        addWidget(new Button(x, y + rowHeight * 3, width / 6, 20, Component.literal("Reset Position"), button -> {
            sliders.forEach(slider -> slider.setSliderValue(0.5, true));
        }, (button, poseStack, i, j) -> {
            debugScreen.renderTooltip(poseStack, Component.literal("Reset back to when the screen was opened"), i, j);
        }));
    }
}
