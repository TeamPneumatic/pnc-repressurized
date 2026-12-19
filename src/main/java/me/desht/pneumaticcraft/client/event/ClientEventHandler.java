/*
 * This file is part of pnc-repressurized.
 *
 *     pnc-repressurized is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     pnc-repressurized is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with pnc-repressurized.  If not, see <https://www.gnu.org/licenses/>.
 */

package me.desht.pneumaticcraft.client.event;

import java.util.List;
import me.desht.pneumaticcraft.api.client.IFOVModifierItem;
import me.desht.pneumaticcraft.api.item.ICustomDurabilityBar;
import me.desht.pneumaticcraft.api.lib.Names;
import me.desht.pneumaticcraft.client.gui.AbstractPneumaticCraftContainerScreen;
import me.desht.pneumaticcraft.client.gui.AbstractPneumaticCraftScreen;
import me.desht.pneumaticcraft.client.gui.IExtraGuiHandling;
import me.desht.pneumaticcraft.client.gui.pneumatic_armor.ArmorMainScreen;
import me.desht.pneumaticcraft.client.gui.widget.IDrawAfterRender;
import me.desht.pneumaticcraft.client.util.ClientUtils;
import me.desht.pneumaticcraft.common.config.ConfigHelper;
import me.desht.pneumaticcraft.common.config.subconfig.AuxConfigHandler;
import me.desht.pneumaticcraft.common.config.subconfig.IAuxConfig;
import me.desht.pneumaticcraft.common.item.IShiftScrollable;
import me.desht.pneumaticcraft.common.item.PneumaticArmorItem;
import me.desht.pneumaticcraft.common.item.minigun.MinigunItem;
import me.desht.pneumaticcraft.common.network.NetworkHandler;
import me.desht.pneumaticcraft.common.network.PacketShiftScrollWheel;
import me.desht.pneumaticcraft.common.pneumatic_armor.CommonArmorHandler;
import me.desht.pneumaticcraft.common.pneumatic_armor.CommonUpgradeHandlers;
import me.desht.pneumaticcraft.common.pneumatic_armor.JetBootsStateTracker;
import me.desht.pneumaticcraft.common.pneumatic_armor.JetBootsStateTracker.JetBootsState;
import me.desht.pneumaticcraft.common.registry.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.HitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;


@EventBusSubscriber(modid = Names.MOD_ID, value = Dist.CLIENT)
public class ClientEventHandler {
    private static float currentScreenRoll = 0F;
    private static int crouchSelected = -1;  // selected hotbar slot when player starts to sneak

    @SubscribeEvent
    public static void screenTilt(ViewportEvent.ComputeCameraAngles event) {
        if (event.getCamera().entity() instanceof Player player) {
            if (PneumaticArmorItem.isPneumaticArmorPiece(player, EquipmentSlot.FEET) && !player.onGround()) {
                float targetRoll;
                float div = 50F;
                JetBootsState jbState = JetBootsStateTracker.getClientTracker().getJetBootsState(player);
                if (jbState.isActive() && !jbState.isBuilderMode()) {
                    float roll = player.yHeadRot - player.yHeadRotO;
                    if (Math.abs(roll) < 0.0001) {
                        targetRoll = 0F;
                    } else {
                        targetRoll = Math.signum(roll) * ConfigHelper.client().armor.maxJetBootsFlightRoll.get();
                        div = Math.abs(100F / roll);
                    }
                } else {
                    targetRoll = 0F;
                }
                currentScreenRoll += (targetRoll - currentScreenRoll) / div;
                event.setRoll(currentScreenRoll);
            } else {
                currentScreenRoll = 0F;
            }
        }
    }

    @SubscribeEvent
    public static void playerPreRotateEvent(RenderPlayerEvent.Pre<?> event) {
        AvatarRenderState renderState = event.getRenderState();
        if (!renderState.isFallFlying && ClientUtils.getClientLevel().getEntity(renderState.id) instanceof Player player) {
            JetBootsState state = JetBootsStateTracker.getClientTracker().getJetBootsState(player);
            if (state != null && state.shouldRotatePlayer()) {
                renderState.walkAnimationSpeed = 0f;
            }
        }
    }

    @SubscribeEvent
    public static void adjustFOVEvent(ComputeFovModifierEvent event) {
        float modifier = 1.0f;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = event.getPlayer().getItemBySlot(slot);
            if (stack.getItem() instanceof IFOVModifierItem fovModifier) {
                modifier *= fovModifier.getFOVModifier(stack, event.getPlayer(), slot);
            }
        }

        event.setNewFovModifier(event.getNewFovModifier() * modifier);
    }

    @SubscribeEvent
    public static void fogDensityEvent(ViewportEvent.RenderFog event) {
        if (event.getCamera().getFluidInCamera() == FogType.WATER && event.getCamera().entity() instanceof Player) {
            CommonArmorHandler handler = CommonArmorHandler.getHandlerForPlayer();
            if (handler.upgradeUsable(CommonUpgradeHandlers.scubaHandler, true)) {
                event.setNearPlaneDistance(20f);
                event.setFarPlaneDistance(50f);
            }
        } else if (isPlayerHeadInOil()) {
            event.setNearPlaneDistance(0.25F);
            event.setFarPlaneDistance(2.0F);
        }
    }

    @SubscribeEvent
    public static void fogColorEvent(ViewportEvent.ComputeFogColor event) {
        if (isPlayerHeadInOil()) {
            event.setRed(0.1f);
            event.setGreen(0.1f);
            event.setBlue(0.1f);
        }
    }

    private static boolean isPlayerHeadInOil() {
        Player player = Minecraft.getInstance().player;
        return player != null && !player.isSpectator() && player.level().getBlockState(BlockPos.containing(player.getEyePosition())).getBlock() == ModBlocks.OIL.get();
    }

    @SubscribeEvent
    public static void guiContainerForeground(ScreenEvent.Render.Foreground event) {
        if (!(event.getScreen() instanceof AbstractContainerScreen<?> container)) {
            return;
        }

        // this event isn't translated to the container's position, unlike the old ContainerScreenEvent.Render.Foreground
        GuiGraphicsExtractor graphics = event.getGuiGraphics();
        graphics.pose().pushMatrix();
        graphics.pose().translate(container.getLeftPos(), container.getTopPos());

        // general extra rendering
        if (container instanceof IExtraGuiHandling e) {
            e.drawExtras(event);
        }

        // custom durability bars
        for (Slot s : container.getMenu().slots) {
            if (s.getItem().getItem() instanceof ICustomDurabilityBar custom) {
                if (custom.shouldShowCustomDurabilityBar(s.getItem())) {
                    int x = s.x;
                    int y = s.y;
                    int width = Math.round(custom.getCustomDurability(s.getItem()) * 13);
                    int col = custom.getCustomDurabilityColour(s.getItem());
                    int yOff = custom.isShowingOtherBar(s.getItem()) ? 0 : 1;
                    if (yOff == 1) {
                        graphics.fill(x + 2, y + 14, x + 2 + width, y + 15, 0xFF282828);
                    }
                    graphics.fill(x + 2, y + 12 + yOff, x + 15, y + 13 + yOff, 0xFF000000);
                    graphics.fill(x + 2, y + 12 + yOff, x + 2 + width, y + 13 + yOff, 0xFF000000 | col);
                }
            }
        }

        graphics.pose().popMatrix();
    }

    @SubscribeEvent
    public static void onGuiDrawPost(ScreenEvent.Render.Post event) {
        if (event.getScreen() instanceof AbstractPneumaticCraftContainerScreen || event.getScreen() instanceof AbstractPneumaticCraftScreen) {
            List<IDrawAfterRender> toDraw = event.getScreen().children().stream()
                    .filter(l -> l instanceof IDrawAfterRender)
                    .map(l -> (IDrawAfterRender) l)
                    .toList();
            if (!toDraw.isEmpty()) {
                event.getGuiGraphics().nextStratum();
                toDraw.forEach(d -> d.renderAfterEverythingElse(event.getGuiGraphics(), event.getMouseX(), event.getMouseY(), event.getPartialTick()));
            }
        }
    }

    @SubscribeEvent
    public static void onShiftScroll(InputEvent.MouseScrollingEvent event) {
        Player player = ClientUtils.getClientPlayer();
        if (player.isShiftKeyDown() && crouchSelected >= 0 && player.getInventory().getSelectedSlot() == crouchSelected) {
            if (!tryHand(event, InteractionHand.MAIN_HAND)) tryHand(event, InteractionHand.OFF_HAND);
        }
    }

    private static boolean tryHand(InputEvent.MouseScrollingEvent event, InteractionHand hand) {
        ItemStack stack = ClientUtils.getClientPlayer().getItemInHand(hand);
        if (stack.getItem() instanceof IShiftScrollable s) {
            NetworkHandler.sendToServer(new PacketShiftScrollWheel(event.getScrollDeltaY() > 0, InteractionHand.MAIN_HAND));
            s.onShiftScrolled(ClientUtils.getClientPlayer(), event.getScrollDeltaY() > 0, InteractionHand.MAIN_HAND);
            event.setCanceled(true);
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Pre event) {
        if (event.getEntity().level().isClientSide()) {
            if (event.getEntity().isShiftKeyDown()) {
                if (crouchSelected == -1) crouchSelected = event.getEntity().getInventory().getSelectedSlot();
            } else {
                crouchSelected = -1;
            }
        }
        if (event.getEntity().getMainHandItem().getItem() instanceof MinigunItem) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.keyAttack.isDown() && (mc.hitResult == null || mc.hitResult.getType() == HitResult.Type.MISS)) {
                MinigunItem.manualZoom = Math.max(0.2f, MinigunItem.manualZoom - 0.02f);
            } else {
                MinigunItem.manualZoom = Math.min(1f, MinigunItem.manualZoom + 0.05f);
            }
        } else {
            MinigunItem.manualZoom = 1f;
        }
    }

    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event) {
        // Item#inventoryTick() is server-side only in 26.1; the local player's held minigun still needs a client tick
        Player player = event.getEntity();
        if (player.level().isClientSide() && player == Minecraft.getInstance().player
                && player.getMainHandItem().getItem() instanceof MinigunItem minigunItem) {
            minigunItem.clientTick(player.getMainHandItem(), player);
        }
    }

    @SubscribeEvent
    public static void onClientConnect(ClientPlayerNetworkEvent.LoggingIn event) {
        AuxConfigHandler.postInit(IAuxConfig.Sidedness.CLIENT);
        ArmorMainScreen.initHelmetCoreComponents();
    }
}

