package net.vansen.betterhitreggui.command;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.vansen.betterhitreggui.BetterHitregGUI;
import net.vansen.betterhitreggui.gui.HitregMenuScreen;

import java.util.Collections;
import java.util.List;

public class HitregGuiCommand extends CommandBase {
    @Override
    public String getCommandName() {
        return "hitreg";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/hitreg [menu | on | off]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args, "menu", "on", "off");
        }
        return Collections.emptyList();
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) {
        if (args.length == 0 || "menu".equalsIgnoreCase(args[0])) {
            MinecraftForge.EVENT_BUS.register(new Object() {
                @SubscribeEvent
                public void onTick(TickEvent.ClientTickEvent event) {
                    if (event.phase == TickEvent.Phase.END) {
                        MinecraftForge.EVENT_BUS.unregister(this);
                        Minecraft.getMinecraft().displayGuiScreen(new HitregMenuScreen());
                    }
                }
            });
            return;
        }

        if ("on".equalsIgnoreCase(args[0])) {
            BetterHitregGUI.getHandler().setMasterEnabled(true);
            BetterHitregGUI.saveConfig();
            sender.addChatMessage(new ChatComponentText(EnumChatFormatting.AQUA + "BetterHitreg " + EnumChatFormatting.GREEN + "ENABLED"));
        } else if ("off".equalsIgnoreCase(args[0])) {
            BetterHitregGUI.getHandler().setMasterEnabled(false);
            BetterHitregGUI.saveConfig();
            sender.addChatMessage(new ChatComponentText(EnumChatFormatting.AQUA + "BetterHitreg " + EnumChatFormatting.RED + "DISABLED"));
        } else {
            sender.addChatMessage(new ChatComponentText(EnumChatFormatting.RED + "Usage: " + getCommandUsage(sender)));
        }
    }
}
