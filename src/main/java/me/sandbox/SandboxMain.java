package me.sandbox;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** Adds /resetkit on top of SandboxPlugin. */
public class SandboxMain extends SandboxPlugin {
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (command.getName().equalsIgnoreCase("resetkit")) {
            if (!(sender instanceof Player p)) {
                sender.sendMessage("\u00a7cOnly players can use this command.");
                return true;
            }
            if (!p.getWorld().getName().equals("sandbox")) {
                p.sendMessage("\u00a7cYou can only use /resetkit inside the sandbox.");
                return true;
            }
            Kit.give(p);
            p.sendMessage("\u00a7aYour kit has been reset!");
            return true;
        }
        return super.onCommand(sender, command, label, args);
    }
}
