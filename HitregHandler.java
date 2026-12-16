package net.vansen.betterhitreggui.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.Entity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.vansen.betterhitreggui.BetterHitregGUI;
import net.vansen.betterhitreggui.gui.HitregMenuScreen;
import org.lwjgl.input.Mouse;

import java.lang.reflect.Field;

public class HitregHandler {
    private boolean masterEnabled = true;
    private boolean zeroMissDelay = true;
    private boolean instantRaytrace = true;
    private boolean showHud = true;

    private boolean prevLeftDown = false;
    private int sessionHits = 0;
    private Field leftClickCounterField;

    public HitregHandler() {
        for (Field f : Minecraft.class.getDeclaredFields()) {
            if (f.getType() == int.class) {
                try {
                    f.setAccessible(true);
                    int val = f.getInt(Minecraft.getMinecraft());
                    if (val == 0 || val == 10) {
                        leftClickCounterField = f;
                        break;
                    }
                } catch (Exception ignored) {
                }
            }
        }
    }

    public boolean isMasterEnabled() { return masterEnabled; }
    public void setMasterEnabled(boolean masterEnabled) { this.masterEnabled = masterEnabled; }

    public boolean isZeroMissDelay() { return zeroMissDelay; }
    public void setZeroMissDelay(boolean zeroMissDelay) { this.zeroMissDelay = zeroMissDelay; }

    public boolean isInstantRaytrace() { return instantRaytrace; }
    public void setInstantRaytrace(boolean instantRaytrace) { this.instantRaytrace = instantRaytrace; }

    public boolean isShowHud() { return showHud; }
    public void setShowHud(boolean showHud) { this.showHud = showHud; }

    public int getSessionHits() { return sessionHits; }
    public void resetSessionHits() { this.sessionHits = 0; }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null || mc.thePlayer == null) {
            return;
        }

        if (BetterHitregGUI.openMenuKey != null && BetterHitregGUI.openMenuKey.isPressed()) {
            mc.displayGuiScreen(new HitregMenuScreen());
            return;
        }

        if (BetterHitregGUI.toggleModKey != null && BetterHitregGUI.toggleModKey.isPressed()) {
            masterEnabled = !masterEnabled;
            BetterHitregGUI.saveConfig();
            mc.thePlayer.addChatMessage(new ChatComponentText(
                    EnumChatFormatting.AQUA + "[BetterHitreg] " +
                            (masterEnabled ? EnumChatFormatting.GREEN + "ENABLED" : EnumChatFormatting.RED + "DISABLED")
            ));
        }
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (!masterEnabled || mc.thePlayer == null || mc.theWorld == null || mc.currentScreen != null) {
            prevLeftDown = false;
            return;
        }

        if (zeroMissDelay) {
            if (mc.leftClickCounter > 0) {
                mc.leftClickCounter = 0;
            }
            if (leftClickCounterField != null) {
                try {
                    if (leftClickCounterField.getInt(mc) > 0) {
                        leftClickCounterField.setInt(mc, 0);
                    }
                } catch (Exception ignored) {
                }
            }
        }

        boolean leftDown = Mouse.isButtonDown(0);
        if (instantRaytrace && leftDown && !prevLeftDown) {
            mc.entityRenderer.getMouseOver(1.0F);
            MovingObjectPosition mop = mc.objectMouseOver;
            if (mop != null && mop.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && mop.entityHit != null) {
                Entity target = mop.entityHit;
                if (target != mc.thePlayer && !target.isDead) {
                    mc.playerController.attackEntity(mc.thePlayer, target);
                    sessionHits++;
                }
            }
        }
        prevLeftDown = leftDown;
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Text event) {
        if (!showHud) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.gameSettings.showDebugInfo) {
            return;
        }

        FontRenderer fr = mc.fontRendererObj;
        String state = masterEnabled
                ? EnumChatFormatting.GREEN + "ON"
                : EnumChatFormatting.RED + "OFF";
        String text = EnumChatFormatting.AQUA + "[Hitreg] " + state + EnumChatFormatting.GRAY + " | Hits: " + EnumChatFormatting.WHITE + sessionHits;
        ScaledResolution sr = new ScaledResolution(mc);
        int x = 6;
        int y = sr.getScaledHeight() - 14;
        fr.drawStringWithShadow(text, x, y, 0xFFFFFF);
    }
}
