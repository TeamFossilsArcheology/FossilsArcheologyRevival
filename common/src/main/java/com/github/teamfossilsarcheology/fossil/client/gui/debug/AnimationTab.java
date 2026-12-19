package com.github.teamfossilsarcheology.fossil.client.gui.debug;

import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationInfo;
import com.github.teamfossilsarcheology.fossil.entity.animation.PausableAnimationController;
import com.github.teamfossilsarcheology.fossil.entity.animation.ProceduralTurnAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricAnimatable;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import com.github.teamfossilsarcheology.fossil.network.debug.C2SForceAnimationMessage;
import com.github.teamfossilsarcheology.fossil.network.debug.C2SRotationMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.DoubleConsumer;

public class AnimationTab<T extends Mob & PrehistoricAnimatable<?>> extends TransformTab<T> {

    protected AnimationTab(DebugScreen debugScreen, @NotNull T mob) {
        super(debugScreen, mob);
    }

    @Override
    protected void init(int width, int height) {
        super.init(width, height);
        addProceduralWidgets(30 + width / 4, width / 4 - 40);
        Map<String, AnimationController<GeoAnimatable>> controllers = entity.getAnimatableInstanceCache().getManagerForId(entity.getId()).getAnimationControllers();
        addWidget(new AnimationList(width - width / 4 + 20, entity.getAllAnimations(), controllers, minecraft, animationObject -> {
            MessageHandler.DEBUG_CHANNEL.sendToServer(new C2SForceAnimationMessage(animationObject.controller(), entity.getId(), animationObject.name(), animationObject.speed(), animationObject.transitionLength(), animationObject.loop()));
        }));
    }

    private void addProceduralWidgets(int x, int widgetWidth) {
        ProceduralTurnAnimation turnAnimation = entity.getProceduralTurnAnimation();
        int y = 30;
        int rowHeight = 22;
        DebugSlider headYaw = createPoseSlider(x, y + rowHeight, widgetWidth, "Head Yaw: ", 60, value -> turnAnimation.setFrozenHeadRot(turnAnimation.getHeadXRot(1), (float) value));
        DebugSlider headPitch = createPoseSlider(x, y + rowHeight * 2, widgetWidth, "Head Pitch: ", 45, value -> turnAnimation.setFrozenHeadRot((float) value, turnAnimation.getHeadYRot(1)));
        DebugSlider tailYaw = createPoseSlider(x, y + rowHeight * 3, widgetWidth, "Tail Yaw: ", turnAnimation.getMaxTailYRot(), value -> turnAnimation.setFrozenTailYRot((float) value));
        DebugSlider tailPitch = createPoseSlider(x, y + rowHeight * 4, widgetWidth, "Tail Pitch: ", turnAnimation.getMaxTailXRot(), value -> turnAnimation.setFrozenTailXRot((float) value));
        DebugSlider bodyPitch = createPoseSlider(x, y + rowHeight * 5, widgetWidth, "Body Pitch: ", 90, value -> turnAnimation.setFrozenBodyXRot((float) value));
        DebugSlider flyingRoll = createPoseSlider(x, y + rowHeight * 6, widgetWidth, "Fly Roll: ", 60, value -> turnAnimation.setFrozenFlyingRot(turnAnimation.getFlyingPitch(1), (float) value));
        DebugSlider flyingPitch = createPoseSlider(x, y + rowHeight * 7, widgetWidth, "Fly Pitch: ", 90, value -> turnAnimation.setFrozenFlyingRot((float) value, turnAnimation.getFlyingRoll(1)));
        Tooltip flyingTooltip = Tooltip.create(Component.literal("Only for models with a rotation_air animation using rider_rot"));
        flyingRoll.setTooltip(flyingTooltip);
        flyingPitch.setTooltip(flyingTooltip);
        List<DebugSlider> sliders = new ArrayList<>(List.of(headYaw, headPitch, tailYaw, tailPitch, bodyPitch));
        if (entity instanceof PrehistoricFlying) {
            sliders.add(flyingRoll);
            sliders.add(flyingPitch);
        }
        Button reset = Button.builder(Component.literal("Reset Pose"), button -> sliders.forEach(slider -> slider.setSliderValue(0.5, true)))
                .bounds(x, y + rowHeight * (sliders.size() + 1), widgetWidth, 20)
                .build();
        Runnable refresh = () -> {
            boolean frozen = turnAnimation.isFrozen();
            sliders.forEach(slider -> slider.visible = frozen);
            reset.visible = frozen;
            headYaw.setValue(turnAnimation.getHeadYRot(1));
            headPitch.setValue(turnAnimation.getHeadXRot(1));
            tailYaw.setValue(turnAnimation.getTailYRot(1, 1));
            tailPitch.setValue(turnAnimation.getTailXRot(1, 1));
            bodyPitch.setValue(turnAnimation.getBodyXRot(1));
            flyingRoll.setValue(turnAnimation.getFlyingRoll(1));
            flyingPitch.setValue(turnAnimation.getFlyingPitch(1));
        };
        CycleButton<Boolean> freeze = addWidget(CycleButton.onOffBuilder(turnAnimation.isFrozen())
                .create(x, y, widgetWidth, 20, Component.literal("Freeze Pose"), (cycleButton, frozen) -> {
                    turnAnimation.setFrozen(frozen);
                    refresh.run();
                }));
        freeze.setTooltip(Tooltip.create(Component.literal("Freezes the procedural anims (client side only)")));
        sliders.forEach(this::addWidget);
        addWidget(reset);
        refresh.run();
    }

    private static DebugSlider createPoseSlider(int x, int y, int width, String name, double maxAngle, DoubleConsumer setter) {
        return new DebugSlider(x, y, width, 20, Component.literal(name), Component.literal(""), -maxAngle, maxAngle, 0, 1, 3, true) {
            @Override
            protected void applyValue() {
                setter.accept(getValue());
            }
        };
    }

    private static class AnimationList extends AbstractAnimationList {
        private final Map<String, AbstractWidget> pauseButtons = new HashMap<>();
        private final Map<String, DebugSlider> pauseSliders = new HashMap<>();

        public AnimationList(int x0, Map<String, ? extends AnimationInfo> animations, Map<String, AnimationController<GeoAnimatable>> controllers, Minecraft minecraft, Consumer<AnimationObject> function) {
            super(x0, 250, 21, 120, animations, minecraft, function);
            int buttonX = x0;
            int buttonY = y0 - 110;
            if (controllers.isEmpty()) {
                return;
            }
            List<String> controllerNames = controllers.keySet().stream().toList();
            currentControllerName = controllerNames.get(0);
            addWidget(CycleButton.builder(Component::literal).withValues(controllerNames).withInitialValue(currentControllerName)
                    .create(buttonX, buttonY, 200, 20, Component.literal("Controller"),
                            (button, controller) -> {
                                //Only show pause button for active controller
                                removeWidget(pauseButtons.get(currentControllerName));
                                removeWidget(pauseSliders.get(currentControllerName));
                                addWidget(pauseButtons.get(controller));
                                addWidget(pauseSliders.get(controller));
                                currentControllerName = controller;
                            }));
            addWidget(new DebugSlider(buttonX, buttonY + 21, 99, 20, Component.literal("Transition: "), Component.literal(""), 0, 20, transitionLength, 1, 3, true) {
                @Override
                protected void applyValue() {
                    transitionLength = (int) (stepSize * Math.round(Mth.lerp(value, minValue, maxValue) / stepSize));
                }
            });
            addWidget(new DebugSlider(buttonX + 102, buttonY + 21, 99, 20, Component.literal("Speed: "), Component.literal(""), 0, 3, speed, 0.05, 3, true) {
                @Override
                protected void applyValue() {
                    speed = (float) (stepSize * Math.round(Mth.lerp(value, minValue, maxValue) / stepSize));
                }
            });
            addWidget(OptionInstance.createBoolean("Loop", loop, newLoop -> this.loop = newLoop)
                    .createButton(Minecraft.getInstance().options, buttonX, buttonY + 42, 99));

            for (String controllerName : controllerNames) {
                if (controllers.get(controllerName) instanceof PausableAnimationController<?> pausableAnimationController) {
                    var slider = createPauseSlider(pausableAnimationController, buttonX, buttonY);
                    var button = CycleButton.onOffBuilder(pausableAnimationController.isPaused())
                            .create(buttonX + 102, buttonY + 42, 99, 20, Component.literal("Pause"), (cycleButton, paused) -> {
                                pausableAnimationController.pause(paused);
                                //Only show the pause slider when paused
                                slider.visible = paused;
                                if (pausableAnimationController.getCurrentAnimation() != null) {
                                    //Update max value of pause slider
                                    slider.maxValue = pausableAnimationController.getCurrentAnimation().animation().length();
                                }
                                if (Boolean.TRUE.equals(paused)) {
                                    slider.setSliderValue(pausableAnimationController.getCurrentTick() / slider.maxValue, true);
                                }
                            });
                    pauseSliders.put(controllerName, slider);
                    pauseButtons.put(controllerName, button);
                    if (controllerName.equals(currentControllerName)) {
                        addWidget(button);
                        addWidget(slider);
                    }
                }
            }
        }

        private static @NotNull DebugSlider createPauseSlider(PausableAnimationController<?> pausableAnimationController, int buttonX, int buttonY) {
            double tick = pausableAnimationController.getCurrentTick();
            double maxTick = tick;
            if (pausableAnimationController.getCurrentAnimation() != null) {
                maxTick = pausableAnimationController.getCurrentAnimation().animation().length() - 1;
            }
            var slider = new DebugSlider(buttonX, buttonY + 63, 200, 20, Component.literal("Time: "), Component.literal(""), 0, maxTick,
                    tick, 1, 3, true) {
                @Override
                protected void applyValue() {
                    pausableAnimationController.overrideTick(stepSize * Math.round(Mth.lerp(value, minValue, maxValue) / stepSize));
                }
            };
            slider.visible = pausableAnimationController.isPaused();
            return slider;
        }

        @Override
        protected int getEntryLeftPos() {
            return super.getEntryLeftPos() + width / 2;
        }

        @Override
        protected int getScrollbarPosition() {
            return super.getScrollbarPosition() + width / 2 - 4;
        }
    }
}
