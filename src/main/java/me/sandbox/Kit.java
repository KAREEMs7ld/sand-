package me.sandbox;

import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.PotionMeta;
import org.bukkit.potion.PotionType;

public final class Kit {
    private Kit() {
    }

    public static void give(Player player) {
        PlayerInventory inv = player.getInventory();
        inv.clear();

        // Armor
        inv.setHelmet(gear(Material.NETHERITE_HELMET, Enchantment.PROTECTION, 4, Enchantment.RESPIRATION, 3, Enchantment.AQUA_AFFINITY, 1));
        inv.setChestplate(gear(Material.NETHERITE_CHESTPLATE, Enchantment.PROTECTION, 4));
        inv.setLeggings(gear(Material.NETHERITE_LEGGINGS, Enchantment.BLAST_PROTECTION, 4, Enchantment.SWIFT_SNEAK, 3));
        inv.setBoots(gear(Material.NETHERITE_BOOTS, Enchantment.PROTECTION, 4, Enchantment.FEATHER_FALLING, 4, Enchantment.DEPTH_STRIDER, 3));
        inv.setItemInOffHand(new ItemStack(Material.TOTEM_OF_UNDYING));

        // Hotbar
        inv.setItem(0, gear(Material.NETHERITE_SWORD, Enchantment.SHARPNESS, 5, Enchantment.SWEEPING_EDGE, 3, Enchantment.KNOCKBACK, 1, Enchantment.LOOTING, 3));
        inv.setItem(1, new ItemStack(Material.OBSIDIAN, 64));
        inv.setItem(2, new ItemStack(Material.END_CRYSTAL, 64));
        inv.setItem(3, new ItemStack(Material.ENDER_PEARL, 16));
        inv.setItem(4, new ItemStack(Material.GOLDEN_APPLE, 64));
        inv.setItem(5, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(6, gear(Material.NETHERITE_PICKAXE, Enchantment.FORTUNE, 3, Enchantment.EFFICIENCY, 5));
        inv.setItem(7, new ItemStack(Material.RESPAWN_ANCHOR, 64));
        inv.setItem(8, new ItemStack(Material.GLOWSTONE, 64));

        // Row 1 (slots 9-17)
        inv.setItem(9, new ItemStack(Material.OBSIDIAN, 64));
        inv.setItem(10, new ItemStack(Material.END_CRYSTAL, 64));
        inv.setItem(11, gear(Material.CROSSBOW, Enchantment.MULTISHOT, 1, Enchantment.QUICK_CHARGE, 3));
        inv.setItem(12, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(13, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(14, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(15, gearNoMending(Material.NETHERITE_SPEAR, Enchantment.LUNGE, 3, Enchantment.SHARPNESS, 5));
        inv.setItem(16, gear(Material.MACE, Enchantment.WIND_BURST, 1, Enchantment.DENSITY, 5));
        inv.setItem(17, new ItemStack(Material.EXPERIENCE_BOTTLE, 64));

        // Row 2 (slots 18-26)
        inv.setItem(18, new ItemStack(Material.COBWEB, 64));
        inv.setItem(19, new ItemStack(Material.GLOWSTONE, 64));
        inv.setItem(20, new ItemStack(Material.ENDER_PEARL, 16));
        inv.setItem(21, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(22, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(23, gearNoMending(Material.NETHERITE_AXE, Enchantment.SHARPNESS, 5, Enchantment.EFFICIENCY, 5));
        inv.setItem(24, potion(Material.SPLASH_POTION, PotionType.STRONG_STRENGTH, 1));
        inv.setItem(25, potion(Material.SPLASH_POTION, PotionType.STRONG_SWIFTNESS, 1));
        inv.setItem(26, new ItemStack(Material.EXPERIENCE_BOTTLE, 64));

        // Row 3 (slots 27-35)
        inv.setItem(27, new ItemStack(Material.ENDER_PEARL, 16));
        inv.setItem(28, new ItemStack(Material.ENDER_PEARL, 16));
        inv.setItem(29, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(30, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(31, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(32, new ItemStack(Material.TOTEM_OF_UNDYING));
        inv.setItem(33, potion(Material.TIPPED_ARROW, PotionType.SLOW_FALLING, 64));
        inv.setItem(34, gear(Material.SHIELD));
        inv.setItem(35, new ItemStack(Material.EXPERIENCE_BOTTLE, 64));
    }

    /** Item with the given enchants + Unbreaking III + Mending. */
    private static ItemStack gear(Material type, Object... enchants) {
        ItemStack item = gearNoMending(type, enchants);
        item.addUnsafeEnchantment(Enchantment.MENDING, 1);
        return item;
    }

    /** Item with the given enchants + Unbreaking III (no Mending). */
    private static ItemStack gearNoMending(Material type, Object... enchants) {
        ItemStack item = new ItemStack(type);
        for (int i = 0; i < enchants.length; i += 2) {
            item.addUnsafeEnchantment((Enchantment) enchants[i], (Integer) enchants[i + 1]);
        }
        item.addUnsafeEnchantment(Enchantment.UNBREAKING, 3);
        return item;
    }

    private static ItemStack potion(Material type, PotionType effect, int amount) {
        ItemStack item = new ItemStack(type, amount);
        PotionMeta meta = (PotionMeta) item.getItemMeta();
        meta.setBasePotionType(effect);
        item.setItemMeta((ItemMeta) meta);
        return item;
    }
}
