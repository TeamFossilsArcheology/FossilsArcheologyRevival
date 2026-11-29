package com.github.teamfossilsarcheology.fossil.client.gui;

import com.github.teamfossilsarcheology.fossil.FossilMod;
import com.github.teamfossilsarcheology.fossil.capabilities.ModCapabilities;
import com.github.teamfossilsarcheology.fossil.client.DinopediaBioLoader;
import com.github.teamfossilsarcheology.fossil.config.FossilConfig;
import com.github.teamfossilsarcheology.fossil.entity.Quagga;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.DinosaurEgg;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.Prehistoric;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricFish;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.base.PrehistoricShearable;
import com.github.teamfossilsarcheology.fossil.entity.prehistoric.system.MoodSystem;
import com.github.teamfossilsarcheology.fossil.food.FoodMappingsManager;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Vector3f;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

public class DinopediaScreen extends Screen {
    private static final ResourceLocation DINOPEDIA_BACKGROUND = FossilMod.location("textures/gui/dinopedia.png");
    private static final ResourceLocation MOODS = FossilMod.location("textures/gui/dinopedia_mood.png");
    private static final Component INVALID_USER = new TextComponent("Unknown User");
    private static final Component LOADING_USER = new TextComponent("...");
    private static final Cache<UUID, Component> USERNAMES = CacheBuilder.newBuilder().expireAfterWrite(24, TimeUnit.HOURS).build();
    private static final Cache<UUID, Boolean> FAILED_USERNAMES = CacheBuilder.newBuilder().expireAfterWrite(5, TimeUnit.MINUTES).build();
    private static final Set<UUID> PENDING_USERNAMES = ConcurrentHashMap.newKeySet();
    private static final Component STUNTED_GROWTH = new TranslatableComponent("pedia.fossil.condition.stunted");
    private static final Component SHEARED = new TranslatableComponent("pedia.fossil.condition.sheared");
    private static final Component NOT_SHEARED = new TranslatableComponent("pedia.fossil.condition.not_sheared");
    private static final Component CAN_BE_RIDDEN = new TranslatableComponent("pedia.fossil.condition.can_be_ridden");
    private static final int MOOD_FACE_WIDTH = 16;
    private static final int MOOD_FACE_HEIGHT = 15;
    private static final int MOOD_BAR_WIDTH = 206;
    private static final int MOOD_BAR_HEIGHT = 9;
    private static final int PAGE_1 = 0;
    private static final int PAGE_2 = 1;
    private static final int MAX_PAGES = 2;
    private final LivingEntity entity;
    private List<String> currentBio;
    private final List<Component> toolTipList = new ArrayList<>();
    private static final int X_SIZE = 390;
    private static final int Y_SIZE = 245;
    private int leftPos;
    private int topPos;
    private DinopediaPageButton backButton;
    private DinopediaPageButton forwardButton;
    private int currentPage;

    public DinopediaScreen(LivingEntity entity) {
        super(new TextComponent(""));
        this.entity = entity;
    }

    /**
     * Renders the entity in the dinopedia with a fixed y-rotation and a scale
     */
    public static void renderEntityInDinopedia(int posX, int posY, LivingEntity entity) {
        PoseStack poseStack = RenderSystem.getModelViewStack();
        poseStack.pushPose();
        poseStack.translate(posX, posY, 1050);
        poseStack.scale(1, 1, -1);
        RenderSystem.applyModelViewMatrix();
        PoseStack poseStack2 = new PoseStack();
        poseStack2.translate(0.0, -10, 1000.0);
        int scale = 25;
        if (entity instanceof Prehistoric) {
            scale = (int) (35 / entity.getBbWidth());
        } else if (entity instanceof DinosaurEgg) {
            scale = 110;
        } else if (entity instanceof Quagga) {
            scale = 35;
        }
        poseStack2.scale(scale, scale, scale);
        poseStack2.mulPose(Vector3f.ZP.rotationDegrees(180));
        Lighting.setupForEntityInInventory();
        EntityRenderDispatcher entityRenderDispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
        entityRenderDispatcher.setRenderShadow(false);
        //Look at mob from above
        poseStack2.mulPose(Vector3f.XP.rotationDegrees(-30));
        MultiBufferSource.BufferSource bufferSource = Minecraft.getInstance().renderBuffers().bufferSource();
        RenderSystem.runAsFancy(() -> {
            float yRotO = entity.yBodyRot;
            //Turn mob to the right
            entity.yBodyRot = 110;
            entityRenderDispatcher.render(entity, 0.0, 0.0, 0.0, 0, 1, poseStack2, bufferSource, 0xF000F0);
            entity.yBodyRot = yRotO;
        });
        bufferSource.endBatch();
        entityRenderDispatcher.setRenderShadow(true);
        poseStack.popPose();
        RenderSystem.applyModelViewMatrix();
        Lighting.setupFor3DItems();
    }

    @Override
    protected void init() {
        leftPos = (width - X_SIZE) / 2;
        topPos = (height - Y_SIZE) / 2;
        backButton = addRenderableWidget(new DinopediaPageButton(leftPos + 10, topPos + Y_SIZE - 45, 200, 100, false, button -> pageBack()));
        if (entity instanceof Prehistoric || entity instanceof Quagga || entity instanceof PrehistoricFish) {
            forwardButton = addRenderableWidget(
                    new DinopediaPageButton(leftPos + X_SIZE - 43, topPos + Y_SIZE - 45, 200, 100, true, button -> pageForward()));
        }
        updateButtonVisibility();
    }

    /**
     * Moves the display back one page
     */
    protected void pageBack() {
        if (currentPage > 0) {
            currentPage--;
        }
        updateButtonVisibility();
    }

    /**
     * Moves the display forward one page
     */
    protected void pageForward() {
        if (currentPage < getMaxPages() - 1) {
            currentPage++;
        }
        updateButtonVisibility();
    }

    private void updateButtonVisibility() {
        if (forwardButton != null) {
            forwardButton.visible = currentPage < getMaxPages() - 1;
        }
        backButton.visible = currentPage > 0;
    }

    @Override
    public void render(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
        renderBackground(poseStack);
        renderBackgroundLayer(poseStack);
        super.render(poseStack, mouseX, mouseY, partialTick);
        renderForegroundLayer(poseStack, mouseX, mouseY);
        if (!toolTipList.isEmpty()) {
            renderComponentTooltip(poseStack, toolTipList, mouseX, mouseY);
            toolTipList.clear();
        }
    }

    /**
     * Renders the background texture and the entity
     */
    private void renderBackgroundLayer(PoseStack poseStack) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShaderTexture(0, DINOPEDIA_BACKGROUND);
        blit(poseStack, leftPos, topPos, 0, 0, X_SIZE, Y_SIZE, 390, 390);
        if (currentPage == PAGE_1) {
            renderEntityInDinopedia(leftPos + 100, topPos + 80, entity);
        }
    }

    /**
     * Renders the information about the entity
     */
    private void renderForegroundLayer(PoseStack poseStack, int mouseX, int mouseY) {
        if (currentPage == PAGE_1) {
            renderFirstPage(poseStack, mouseX, mouseY);
        } else if (currentPage >= PAGE_2) {
            if (currentBio == null) {
                currentBio = loadBio(entity);
                updateButtonVisibility();
            }
            if (!currentBio.isEmpty()) {
                renderPrehistoricBio(poseStack);
            }
        }
    }

    private int getMaxPages() {
        if (currentBio == null) {
            return MAX_PAGES;
        }
        return 2 + currentBio.size() / 42;
    }

    /**
     * Returns the x position so that the scaled element will be centered on the left or right page
     */
    private float getScaledX(boolean left, int width, float scale) {
        return (leftPos + (left ? 0 : X_SIZE / 2f) + (X_SIZE / 2f - width * scale) / 2) / scale;
    }

    private static float roundToHalf(double value) {
        return Math.round(value * 2) / 2f;
    }

    /**
     * Renders the first page usually containing direct info about the mob/egg
     */
    private void renderFirstPage(PoseStack poseStack, int mouseX, int mouseY) {
        int col = (157 << 16) | (126 << 8) | 103;
        boolean drawLeftPage = true;
        if (entity instanceof Animal animal) {
            float embryoProgress = ModCapabilities.getEmbryoProgress(animal);
            if (embryoProgress > 0) {
                drawLeftPage = false;
                float quot = roundToHalf(embryoProgress / (FossilConfig.getInt(FossilConfig.PREGNANCY_DURATION) + 1) * 100);
                var progress = new TranslatableComponent("pedia.fossil.pregnantTime", quot);
                font.draw(poseStack, progress, getScaledX(true, font.width(progress), 1), topPos + 135f, col);
                poseStack.pushPose();
                float scale = 1.5f;
                poseStack.scale(scale, scale, scale);
                TranslatableComponent name = new TranslatableComponent("pedia.fossil.pregnant", entity.getType().getDescription());
                font.draw(poseStack, name, getScaledX(true, font.width(name), scale), (topPos + 85) / scale, (66 << 16) | (48 << 8) | 36);
                poseStack.popPose();
            }
        }
        renderFirstPageRight(poseStack, mouseX, mouseY);
        if (entity instanceof Prehistoric dino && drawLeftPage) {
            poseStack.pushPose();
            float scale = 1.5f;
            poseStack.scale(scale, scale, scale);
            Component name = entity.getType().getDescription();
            font.draw(poseStack, name, getScaledX(true, font.width(name), scale), (topPos + 85) / scale, (66 << 16) | (48 << 8) | 36);
            poseStack.popPose();
            int x = leftPos + 30;
            int y = topPos + 85;
            font.draw(poseStack, new TranslatableComponent("pedia.fossil.age", dino.getAgeInDays()), x, y + 20f, col);
            font.draw(poseStack, new TranslatableComponent("pedia.fossil.health", entity.getHealth() + "/" + entity.getMaxHealth()), x, y + 30f, col);
            font.draw(poseStack, new TranslatableComponent("pedia.fossil.hunger", dino.getHunger() + "/" + dino.getMaxHunger()), x, y + 40f, col);
            var dietText = dino.data().diet().getName();
            renderHoverInfo(poseStack, x, y + 50, mouseX, mouseY, dietText, dino.data().diet().getDescription());
            var tempText = dino.aiResponseType().getName();
            renderHoverInfo(poseStack, x, y + 60, mouseX, mouseY, tempText, dino.aiResponseType().getDescription());
            font.draw(poseStack, dino.getGender().getName(), x, y + 70f, col);
            if (dino.getOwnerUUID() == null) {
                font.draw(poseStack, new TranslatableComponent("pedia.fossil.untamed"), x, y + 80f, col);
            } else {
                font.draw(poseStack, new TranslatableComponent("pedia.fossil.owner", getOwnerName(dino.getOwnerUUID())), x, y + 80f, col);
            }
            var order = dino.getCurrentOrder();
            renderHoverInfo(poseStack, x, y + 90, mouseX, mouseY, order.getName(), order.getDescription());

            font.draw(poseStack, new TranslatableComponent("pedia.fossil.order.item", new TranslatableComponent(dino.getOrderItem().getDescriptionId())), x, y + 100f, col);

            var activity = dino.aiActivityType();
            renderHoverInfo(poseStack, x, y + 110, mouseX, mouseY, activity.getName(), activity.getDescription());

            font.draw(poseStack, new TranslatableComponent("pedia.fossil.population", dino.data().maxPopulation()), x, y + 120f, col);
        } else if (entity instanceof DinosaurEgg egg) {
            poseStack.pushPose();
            float scale = 1.5f;
            poseStack.scale(scale, scale, scale);
            var name = new TranslatableComponent("pedia.fossil.egg", egg.getPrehistoricEntityInfo().displayName.get());
            font.draw(poseStack, name, getScaledX(true, font.width(name), scale), (topPos + 85) / scale, (66 << 16) | (48 << 8) | 36);
            poseStack.popPose();
            int time = Mth.floor((float) egg.getHatchingTime() / egg.getTotalHatchingTime() * 100);
            var progress = new TranslatableComponent("pedia.fossil.egg.time", Math.max(time, 0));
            font.draw(poseStack, progress, getScaledX(true, font.width(progress), 1), topPos + 120f, (157 << 16) | (126 << 8) | 103);

            Component status;
            if (egg.isInWater()) {
                status = new TranslatableComponent("pedia.fossil.egg.status.wet").withStyle(style -> style.withColor(ChatFormatting.AQUA));
            } else {
                if (egg.isTooCold()) {
                    status = new TranslatableComponent("pedia.fossil.egg.status.cold").withStyle(style -> style.withColor(ChatFormatting.BLUE));
                } else {
                    status = new TranslatableComponent("pedia.fossil.egg.status.warm").withStyle(style -> style.withColor(ChatFormatting.GOLD));
                }
            }
            status = new TranslatableComponent("pedia.fossil.egg.status", status);
            font.draw(poseStack, status, getScaledX(true, font.width(status), 1), topPos + 140f, (157 << 16) | (126 << 8) | 103);
        } else if (entity instanceof PrehistoricFish || entity instanceof Quagga) {
            poseStack.pushPose();
            float scale = 1.5f;
            poseStack.scale(scale, scale, scale);
            Component name = entity.getType().getDescription();
            font.draw(poseStack, name, getScaledX(true, font.width(name), scale), (topPos + 85) / scale, (66 << 16) | (48 << 8) | 36);
            poseStack.popPose();
        }
    }

    /**
     * Used to render dino info and potentially render its tooltip
     */
    private void renderHoverInfo(PoseStack poseStack, int x, int y, int mouseX, int mouseY, Component text, Component hoverText) {
        font.draw(poseStack, text, x, y, (157 << 16) | (126 << 8) | 103);
        if (mouseX >= x && mouseY >= y && mouseX < x + font.width(text) && mouseY < y + font.lineHeight) {
            toolTipList.add(hoverText);
        }
    }

    /**
     * Renders the mood bar and food list
     */
    private void renderFirstPageRight(PoseStack poseStack, int mouseX, int mouseY) {
        if (entity instanceof Prehistoric dino) {
            RenderSystem.setShaderTexture(0, MOODS);
            poseStack.pushPose();
            float scale = 1.75f;
            poseStack.scale(scale, scale, scale);
            int x = (int) getScaledX(false, MOOD_FACE_WIDTH, scale);
            int y = (int) ((topPos + 16) / scale);
            MoodSystem moodSystem = dino.moodSystem;
            blit(poseStack, x, y, moodSystem.getMoodFace().uOffset, 10, MOOD_FACE_WIDTH, MOOD_FACE_HEIGHT);
            poseStack.popPose();
            x = (int) (x * scale);
            y = (int) (y * scale);
            if (toolTipList.isEmpty() && mouseX >= x && mouseY >= y && mouseX < x + MOOD_FACE_WIDTH * scale && mouseY < y + MOOD_FACE_HEIGHT * scale) {
                toolTipList.add(moodSystem.getMoodFace().getName());
                toolTipList.add(moodSystem.getMoodFace().getDescription());
            }

            poseStack.pushPose();
            scale = 0.75f;
            poseStack.scale(scale, scale, scale);
            x = (int) getScaledX(false, MOOD_BAR_WIDTH, scale);
            y = (int) ((topPos + 49) / scale);
            blit(poseStack, x, y, 0, 0, MOOD_BAR_WIDTH, MOOD_BAR_HEIGHT);
            poseStack.popPose();
            x = (int) (x * scale);
            y = (int) (y * scale);
            if (toolTipList.isEmpty() && mouseX >= x && mouseY >= y && mouseX < x + MOOD_BAR_WIDTH * scale && mouseY < y + MOOD_BAR_HEIGHT * scale) {
                var mood = new TextComponent(String.valueOf(moodSystem.getMood())).withStyle(style -> style.withColor(moodSystem.getMoodFace().color));
                toolTipList.add(new TranslatableComponent("pedia.fossil.mood_status", mood));
            }

            poseStack.pushPose();
            x = (int) getScaledX(false, 4, 1);
            y = topPos + 9 + 38;
            blit(poseStack, x - moodSystem.getMoodPosition(), y, 0, 26, 4, 10);
            poseStack.popPose();

            var foodMap = FoodMappingsManager.INSTANCE.getItemCache().get(dino.data().diet());
            var keys = foodMap.stream().limit(64).toList();
            int itemCount = 0;
            int renderSize = 16;
            for (ItemLike itemLike : keys) {
                x = (leftPos + X_SIZE / 2 + (X_SIZE / 2 - renderSize * 8) / 2) + renderSize * (itemCount % 8);
                y = topPos + 65 + renderSize * (itemCount / 8);
                itemCount++;
                ItemStack itemStack = new ItemStack(itemLike);
                itemRenderer.renderAndDecorateItem(itemStack, x, y);
                if (toolTipList.isEmpty() && mouseX >= x && mouseY >= y && mouseX < x + renderSize && mouseY < y + renderSize) {
                    toolTipList.addAll(getTooltipFromItem(itemStack));
                }
            }
            x = leftPos + 4 + X_SIZE / 2;
            y = topPos + 70 + renderSize * (itemCount / 8);
            if (dino.isAgingDisabled()) {
                x += 16;
                itemRenderer.renderAndDecorateItem(new ItemStack(Items.POISONOUS_POTATO), x, y);
                if (toolTipList.isEmpty() && mouseX >= x && mouseY >= y && mouseX < x + renderSize && mouseY < y + renderSize) {
                    toolTipList.add(STUNTED_GROWTH);
                }
            }
            if (dino instanceof PrehistoricShearable shearable) {
                x += 16;
                itemRenderer.renderAndDecorateItem(new ItemStack(Items.SHEARS), x, y);
                if (shearable.isSheared()) {
                    itemRenderer.renderAndDecorateItem(new ItemStack(Blocks.BARRIER), x, y);
                }
                if (toolTipList.isEmpty() && mouseX >= x && mouseY >= y && mouseX < x + renderSize && mouseY < y + renderSize) {
                    toolTipList.add(shearable.isSheared() ? SHEARED : NOT_SHEARED);
                }
            }
            if (dino.canBeRidden()) {
                x += 16;
                itemRenderer.renderAndDecorateItem(new ItemStack(Items.SADDLE), x, y);
                if (toolTipList.isEmpty() && mouseX >= x && mouseY >= y && mouseX < x + renderSize && mouseY < y + renderSize) {
                    toolTipList.add(CAN_BE_RIDDEN);
                }
            }
            if (Minecraft.getInstance().player.isCreative()) {
                var tag = dino.getDebugTag();
                if (dino.isNoAi() || tag.getBoolean("disableGoalAI") || tag.getBoolean("disableMoveAI") || tag.getBoolean("disableLookAI")) {
                    x += 16;
                    itemRenderer.renderAndDecorateItem(new ItemStack(Items.DEBUG_STICK), x, y);
                    if (toolTipList.isEmpty() && mouseX >= x && mouseY >= y && mouseX < x + renderSize && mouseY < y + renderSize) {
                        toolTipList.add(new TextComponent(String.format("Disabled AI: %b, Goal: %b, Move: %b, Look: %b", dino.isNoAi(), tag.getBoolean("disableGoalAI"), tag.getBoolean("disableMoveAI"), tag.getBoolean("disableLookAI"))));
                    }
                }
                if (!dino.getVariantId().isBlank()) {
                    x += 16;
                    itemRenderer.renderAndDecorateItem(new ItemStack(Items.RED_DYE), x, y);
                    if (toolTipList.isEmpty() && mouseX >= x && mouseY >= y && mouseX < x + renderSize && mouseY < y + renderSize) {
                        toolTipList.add(new TextComponent("Variant: " + dino.getVariantId()));
                    }
                }
            }
        }
    }

    private void renderMoodBar() {

    }

    private List<String> loadBio(LivingEntity entity) {
        String name;
        if (entity instanceof Prehistoric) {
            name = ((Prehistoric) entity).info().resourceName;
        } else if (entity instanceof PrehistoricFish) {
            name = ((PrehistoricFish) entity).info().resourceName;
        } else if (entity instanceof Quagga) {
            name = "quagga";
        } else {
            return List.of();
        }
        final String bio = DinopediaBioLoader.INSTANCE.getDinopediaBio(name);
        StringSplitter stringSplitter = font.getSplitter();
        List<String> list = new ArrayList<>();
        stringSplitter.splitLines(bio, X_SIZE / 2, Style.EMPTY, true, (style, i, j) -> {
            String string2 = bio.substring(i, j);
            list.add(StringUtils.stripEnd(string2, " \n"));
        });
        return list;
    }

    private void renderPrehistoricBio(PoseStack poseStack) {
        poseStack.pushPose();
        float scale = 0.75f;
        poseStack.scale(scale, scale, scale);
        int right = 0;
        int left = 0;
        int offset = currentPage - 1;
        List<String> currentLines = currentBio.stream().skip(offset * 42L).limit(42).toList();
        for (int i = 0; i < currentLines.size(); i++) {
            if (i <= 20) {//1344, 32 per line
                font.draw(poseStack, currentLines.get(i), getScaledX(true, X_SIZE / 2, scale), (topPos + 10 + font.lineHeight * ++left) / scale, 0x9D7E67);
            } else {
                font.draw(poseStack, currentLines.get(i), getScaledX(false, X_SIZE / 2, scale), (topPos + 10 + font.lineHeight * ++right) / scale, 0x9D7E67);
            }
        }
        poseStack.popPose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    static class DinopediaPageButton extends Button {
        private final boolean isForward;

        public DinopediaPageButton(int x, int y, int width, int height, boolean isForward, OnPress onPress) {
            super(x, y, width, height, new TextComponent(""), onPress);
            this.isForward = isForward;
        }

        @Override
        public void renderButton(PoseStack poseStack, int mouseX, int mouseY, float partialTick) {
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderTexture(0, DINOPEDIA_BACKGROUND);
            blit(poseStack, x, y, isForward ? 0 : 34, 223, 34, 30);
        }

        @Override
        public void playDownSound(SoundManager handler) {
            handler.play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1));
        }
    }

    /**
     * Returns the name of the player with the given UUID. Players that are not online are looked up asynchronously
     * because the session server request can take several seconds.
     */
    private static Component getOwnerName(UUID uuid) {
        Component cached = USERNAMES.getIfPresent(uuid);
        if (cached != null) {
            return cached;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.getConnection() != null) {
            PlayerInfo playerInfo = mc.getConnection().getPlayerInfo(uuid);
            if (playerInfo != null) {
                Component name = new TextComponent(playerInfo.getProfile().getName());
                USERNAMES.put(uuid, name);
                return name;
            }
        }
        if (FAILED_USERNAMES.getIfPresent(uuid) != null) {
            return INVALID_USER;
        }
        if (PENDING_USERNAMES.add(uuid)) {
            CompletableFuture.runAsync(() -> {
                try {
                    GameProfile gameProfile = mc.getMinecraftSessionService().fillProfileProperties(new GameProfile(uuid, null), true);
                    if (gameProfile.isComplete()) {
                        USERNAMES.put(uuid, new TextComponent(gameProfile.getName()));
                    } else {
                        FAILED_USERNAMES.put(uuid, true);
                    }
                } catch (Exception e) {
                    FAILED_USERNAMES.put(uuid, true);
                } finally {
                    PENDING_USERNAMES.remove(uuid);
                }
            }, Util.backgroundExecutor());
        }
        return LOADING_USER;
    }
}
