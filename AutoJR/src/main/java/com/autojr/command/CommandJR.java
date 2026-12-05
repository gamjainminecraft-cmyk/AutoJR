package com.autojr.command;

import com.autojr.config.JRConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * /jr command — configure AutoJR from chat.
 *
 * Usage:
 *   /jr                      — show help
 *   /jr toggle               — enable / disable
 *   /jr min <ms>             — set minimum delay (ms)
 *   /jr max <ms>             — set maximum delay (ms)
 *   /jr chance <0-100>       — set activation chance (%)
 *   /jr settings             — show current settings
 */
public class CommandJR extends CommandBase {

    @Override
    public String getCommandName() {
        return "jr";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/jr [toggle|min|max|chance|settings]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        // 0 = usable by all players (client-side command)
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            showHelp();
            return;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "toggle":
                JRConfig.toggleEnabled();
                sendMessage(EnumChatFormatting.YELLOW + "AutoJR is now "
                    + (JRConfig.isEnabled()
                        ? EnumChatFormatting.GREEN + "ENABLED"
                        : EnumChatFormatting.RED   + "DISABLED"));
                break;

            case "min":
                requireArg(args, 1, "min");
                int minVal = parsePositiveInt(args[1], "min delay");
                if (minVal > JRConfig.getMaxDelay()) {
                    sendError("min delay (" + minVal + " ms) cannot be greater than max delay ("
                        + JRConfig.getMaxDelay() + " ms). Increase max first.");
                    return;
                }
                JRConfig.setMinDelay(minVal);
                sendMessage(EnumChatFormatting.GREEN + "Min delay set to "
                    + EnumChatFormatting.WHITE + minVal + " ms");
                break;

            case "max":
                requireArg(args, 1, "max");
                int maxVal = parsePositiveInt(args[1], "max delay");
                if (maxVal < JRConfig.getMinDelay()) {
                    sendError("max delay (" + maxVal + " ms) cannot be less than min delay ("
                        + JRConfig.getMinDelay() + " ms). Decrease min first.");
                    return;
                }
                JRConfig.setMaxDelay(maxVal);
                sendMessage(EnumChatFormatting.GREEN + "Max delay set to "
                    + EnumChatFormatting.WHITE + maxVal + " ms");
                break;

            case "chance":
                requireArg(args, 1, "chance");
                double chanceVal = parseChance(args[1]);
                JRConfig.setChance(chanceVal);
                sendMessage(EnumChatFormatting.GREEN + "Chance set to "
                    + EnumChatFormatting.WHITE + chanceVal + "%");
                break;

            case "settings":
                showSettings();
                break;

            default:
                sendError("Unknown subcommand: " + args[0]);
                showHelp();
                break;
        }
    }

    // ── Tab completion ─────────────────────────────────────────────────────────

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, net.minecraft.util.BlockPos pos) {
        if (args.length == 1) {
            return getListOfStringsMatchingLastWord(args,
                "toggle", "min", "max", "chance", "settings");
        }
        return new ArrayList<>();
    }

    // ── Helpers ────────────────────────────────────────────────────────────────

    private void showHelp() {
        send(EnumChatFormatting.GOLD + "── AutoJR Commands ──────────────────");
        send(EnumChatFormatting.YELLOW + "/jr toggle"
            + EnumChatFormatting.GRAY + "          — enable / disable AutoJR");
        send(EnumChatFormatting.YELLOW + "/jr min <ms>"
            + EnumChatFormatting.GRAY + "       — set minimum delay (ms)");
        send(EnumChatFormatting.YELLOW + "/jr max <ms>"
            + EnumChatFormatting.GRAY + "       — set maximum delay (ms)");
        send(EnumChatFormatting.YELLOW + "/jr chance <0-100>"
            + EnumChatFormatting.GRAY + " — set activation chance (%)");
        send(EnumChatFormatting.YELLOW + "/jr settings"
            + EnumChatFormatting.GRAY + "       — show current settings");
        send(EnumChatFormatting.GOLD + "────────────────────────────────────");
    }

    private void showSettings() {
        boolean en = JRConfig.isEnabled();
        send(EnumChatFormatting.GOLD + "── AutoJR Settings ──────────────────");
        send(EnumChatFormatting.GRAY + "Status : "
            + (en ? EnumChatFormatting.GREEN + "ENABLED" : EnumChatFormatting.RED + "DISABLED"));
        send(EnumChatFormatting.GRAY + "Min delay : "
            + EnumChatFormatting.WHITE + JRConfig.getMinDelay() + " ms");
        send(EnumChatFormatting.GRAY + "Max delay : "
            + EnumChatFormatting.WHITE + JRConfig.getMaxDelay() + " ms");
        send(EnumChatFormatting.GRAY + "Chance    : "
            + EnumChatFormatting.WHITE + JRConfig.getChance() + "%");
        send(EnumChatFormatting.GOLD + "────────────────────────────────────");
    }

    private int parsePositiveInt(String raw, String fieldName) throws CommandException {
        int value;
        try {
            value = Integer.parseInt(raw);
        } catch (NumberFormatException e) {
            throw new CommandException("'" + raw + "' is not a valid integer for " + fieldName + ".");
        }
        if (value < 0) {
            throw new CommandException(fieldName + " must be >= 0, got " + value + ".");
        }
        return value;
    }

    private double parseChance(String raw) throws CommandException {
        double value;
        try {
            value = Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            throw new CommandException("'" + raw + "' is not a valid number for chance.");
        }
        if (value < 0 || value > 100) {
            throw new CommandException("chance must be between 0 and 100, got " + value + ".");
        }
        return value;
    }

    private void requireArg(String[] args, int index, String name) throws CommandException {
        if (args.length <= index) {
            throw new CommandException("Missing value for '" + name + "'. Usage: /jr " + name + " <value>");
        }
    }

    private void sendMessage(String msg) {
        send(EnumChatFormatting.AQUA + "[AutoJR] " + EnumChatFormatting.RESET + msg);
    }

    private void sendError(String msg) {
        send(EnumChatFormatting.RED + "[AutoJR] " + EnumChatFormatting.RESET
            + EnumChatFormatting.RED + msg);
    }

    private void send(String msg) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(msg));
        }
    }
}
