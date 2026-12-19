package com.github.teamfossilsarcheology.fossil.client.gui.debug;

import com.github.teamfossilsarcheology.fossil.entity.animation.AnimationInfo;
import com.github.teamfossilsarcheology.fossil.entity.animation.PausableAnimationController;
import com.github.teamfossilsarcheology.fossil.entity.animation.ProceduralTurnAnimation;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricAnimatable;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFlying;
import com.github.teamfossilsarcheology.fossil.network.MessageHandler;
import com.github.teamfossilsarcheology.fossil.network.debug.C2SForceAnimationMessage;
import net.minecraft.client.CycleOption;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib3.core.controller.AnimationController;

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
        Map<String, AnimationController> controllers = entity.getFactory().getOrCreateAnimationData(entity.getId()).getAnimationControllers();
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
        List<DebugSlider> sliders = new ArrayList<>(List.of(headYaw, headPitch, tailYaw, tailPitch, bodyPitch));
        if (entity instanceof PrehistoricFlying) {
            sliders.add(flyingRoll);
            sliders.add(flyingPitch);
        }
        Button reset = addWidget(new Button(x, y + rowHeight * (sliders.size() + 1), widgetWidth, 20, new TextComponent("Reset Pose"), button -> {
            sliders.forEach(slider -> slider.setSliderValue(0.5, true));
        }));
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
                .create(x, y, widgetWidth, 20, new TextComponent("Freeze Pose"), (cycleButton, frozen) -> {
                    turnAnimation.setFrozen(frozen);
                    refresh.run();
                }));
        sliders.forEach(this::addWidget);
        addWidget(reset);
        refresh.run();
    }

    private static DebugSlider createPoseSlider(int x, int y, int width, String name, double maxAngle, DoubleConsumer setter) {
        return new DebugSlider(x, y, width, 20, new TextComponent(name), new TextComponent(""), -maxAngle, maxAngle, 0, 1, 3, true) {
            @Override
            protected void applyValue() {
                setter.accept(getValue());
            }
        };
    }

    private static class AnimationList extends AbstractAnimationList {
        private final Map<String, AbstractWidget> pauseButtons = new HashMap<>();
        private final Map<String, DebugSlider> pauseSliders = new HashMap<>();

        public AnimationList(int x0, Map<String, ? extends AnimationInfo> animations, Map<String, AnimationController> controllers, Minecraft minecraft, Consumer<AnimationObject> function) {
            super(x0, 250, 21, 120, animations, minecraft, function);
            int buttonX = x0;
            int buttonY = y0 - 110;
            if (!controllers.isEmpty()) {
                List<String> controllerNames = controllers.keySet().stream().toList();
                currentControllerName = controllerNames.get(0);
                addWidget(CycleOption.create("Controller", () -> controllerNames, TextComponent::new,
                                options -> currentControllerName, (options, option, controller) -> {
                                    //Only show pause button for active controller
                                    removeWidget(pauseButtons.get(currentControllerName));
                                    removeWidget(pauseSliders.get(currentControllerName));
                                    addWidget(pauseButtons.get(controller));
                                    addWidget(pauseSliders.get(controller));
                                    currentControllerName = controller;
                                })
                        .createButton(Minecraft.getInstance().options, buttonX, buttonY, 200));
                addWidget(new DebugSlider(buttonX, buttonY + 21, 99, 20, new TextComponent("Transition: "), new TextComponent(""), 0, 20, transitionLength, 1, 3, true) {
                    @Override
                    protected void applyValue() {
                        transitionLength = (float) (stepSize * Math.round(Mth.lerp(value, minValue, maxValue) / stepSize));
                    }
                });
                addWidget(new DebugSlider(buttonX + 102, buttonY + 21, 99, 20, new TextComponent("Speed: "), new TextComponent(""), 0, 3, speed, 0.05, 3, true) {
                    @Override
                    protected void applyValue() {
                        speed = (float) (stepSize * Math.round(Mth.lerp(value, minValue, maxValue) / stepSize));
                    }
                });
                addWidget(CycleOption.createOnOff("Loop", options -> loop, (options, option, loop) -> this.loop = loop)
                        .createButton(Minecraft.getInstance().options, buttonX, buttonY + 42, 99));

                for (String controllerName : controllerNames) {
                    if (controllers.get(controllerName) instanceof PausableAnimationController<?> pausableAnimationController) {
                        var slider = createPauseSlider(pausableAnimationController, buttonX, buttonY);
                        var button = CycleOption.createOnOff("Pause", options -> pausableAnimationController.isPaused(), (options, option, paused) -> {
                            pausableAnimationController.pause(paused);
                            //Only show the pause slider when paused
                            slider.visible = paused;
                            if (pausableAnimationController.getCurrentAnimation() != null) {
                                //Update max value of pause slider
                                slider.maxValue = pausableAnimationController.getCurrentAnimation().animationLength;
                            }
                            if (Boolean.TRUE.equals(paused)) {
                                slider.setSliderValue(pausableAnimationController.getCurrentTick() / slider.maxValue, true);
                            }
                        }).createButton(Minecraft.getInstance().options, buttonX + 102, buttonY + 42, 99);
                        pauseSliders.put(controllerName, slider);
                        pauseButtons.put(controllerName, button);
                        if (controllerName.equals(currentControllerName)) {
                            addWidget(button);
                            addWidget(slider);
                        }
                    }
                }
            }
        }

        private @NotNull DebugSlider createPauseSlider(PausableAnimationController<?> pausableAnimationController, int buttonX, int buttonY) {
            double tick = pausableAnimationController.getCurrentTick();
            double maxTick = tick;
            if (pausableAnimationController.getCurrentAnimation() != null) {
                maxTick = pausableAnimationController.getCurrentAnimation().animationLength - 1;
            }
            var slider = new DebugSlider(buttonX, buttonY + 63, 200, 20, new TextComponent("Time: "), new TextComponent(""), 0, maxTick,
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
