package net.tiyoy.tb;

import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.util.Identifier;

public class ModEnchantments {

    public static final RegistryKey<Enchantment> TANK_BUSTER = RegistryKey.of(
        RegistryKeys.ENCHANTMENT,
        Identifier.of(Tb.MOD_ID, "tank_buster")
    );

    public static void initialiaze() {

    }
}
