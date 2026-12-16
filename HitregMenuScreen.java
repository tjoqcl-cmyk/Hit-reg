package net.vansen.betterhitreggui.gui;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.EnumChatFormatting;
import net.vansen.betterhitreggui.BetterHitregGUI;
import net.vansen.betterhitreggui.event.HitregHandler;

import java.io.IOException;

public class HitregMenuScreen extends GuiScreen {
    private static final int BTN_MASTER = 1;
    private static final int BTN_MISS_DELAY = 2;
    private static final int BTN_RAYTRACE = 3;
    private static final int BTN_HUD = 4;
    private static final int BTN_RESET = 5;
    private static final int BTN_CLOSE = 6;

    private GuiButton masterBtn;
    private GuiButton missDelayBtn;
    private GuiButton raytraceBtn;
    private GuiButton hudBtn;

    @Override
    public void initGui() {
        this.buttonList.clear();
        int centerX = this.width / 2;
        int startY = this.height / 2 - 68;
        int btnW = 210;
        int btnH = 20;

        masterBtn = new GuiButton(BTN_MASTER, centerX - btnW / 2, startY, btnW, btnH, "");
        missDelayBtn = new GuiButton(BTN_MISS_DELAY, centerX - btnW / 2, startY + 25, btnW, btnH, "");
        raytraceBtn = new GuiButton(BTN_RAYTRACE, centerX - btnW / 2, startY + 50, btnW, btnH, "");
        hudBtn = new GuiButton(BTN_HUD, centerX - btnW / 2, startY + 75, btnW, btnH, "");
        GuiButton resetBtn = new GuiButton(BTN_RESET, centerX - btnW / 2, startY + 100, btnW, btnH, "Reset Session Hit Counter");
        GuiButton closeBtn = new GuiButton(BTN_CLOSE, centerX - btnW / 2, startY + 128, btnW, btnH, "Save & Close");

        this.buttonList.add(masterBtn);
        this.buttonList.add(missDelayBtn);
        this.buttonList.add(raytraceBtn);
        this.buttonList.add(hudBtn);
        this.buttonList.add(resetBtn);
        this.buttonList.add(closeBtn);

        refreshLabels();
    }

    private void refreshLabels() {
        HitregHandler h = BetterHitregGUI.getHandler();
        masterBtn.displayString = "Mod Status: " + formatBool(h.isMasterEnabled());
        missDelayBtn.displayString = "Zero Miss Click-Delay: " + formatBool(h.isZeroMissDelay());
        raytraceBtn.displayString = "Instant Click Raytrace: " + formatBool(h.isInstantRaytrace());
        hudBtn.displayString = "Bottom-Left HUD Overlay: " + formatBool(h.isShowHud());
    }

    private String formatBool(boolean val) {
        return val ? EnumChatFormatting.GREEN + "ENABLED" : EnumChatFormatting.RED + "DISABLED";
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        HitregHandler h = BetterHitregGUI.getHandler();
        switch (button.id) {
            case BTN_MASTER:
                h.setMasterEnabled(!h.isMasterEnabled());
                break;
            case BTN_MISS_DELAY:
                h.setZeroMissDelay(!h.isZeroMissDelay());
                break;
            case BTN_RAYTRACE:
                h.setInstantRaytrace(!h.isInstantRaytrace());
                break;
            case BTN_HUD:
                h.setShowHud(!h.isShowHud());
                break;
            case BTN_RESET:
                h.resetSessionHits();
                break;
            case BTN_CLOSE:
                BetterHitregGUI.saveConfig();
                this.mc.displayGuiScreen(null);
                return;
        }
        BetterHitregGUI.saveConfig();
        refreshLabels();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        this.drawDefaultBackground();

        int boxW = 240;
        int boxH = 192;
        int left = this.width / 2 - boxW / 2;
        int top = this.height / 2 - 96;
        drawRect(left, top, left + boxW, top + boxH, 0xB010141C);
        drawHorizontalLine(left, left + boxW - 1, top, 0xFF38BDF8);
        drawHorizontalLine(left, left + boxW - 1, top + boxH - 1, 0xFF38BDF8);

        String menuKeyName = GameSettings.getKeyDisplayString(BetterHitregGUI.openMenuKey.getKeyCode());
        String toggleKeyName = GameSettings.getKeyDisplayString(BetterHitregGUI.toggleModKey.getKeyCode());

        this.drawCenteredString(this.fontRendererObj, EnumChatFormatting.AQUA + "" + EnumChatFormatting.BOLD + "BetterHitreg 1.8.9 Menu", this.width / 2, top + 10, 0xFFFFFF);
        this.drawCenteredString(this.fontRendererObj, EnumChatFormatting.GRAY + "Menu: [" + menuKeyName + "] | Toggle: [" + toggleKeyName + "] | /hitreg", this.width / 2, top + boxH - 14, 0xAAAAAA);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
