package net.tiyoy.tb.mixin;

import net.minecraft.entity.DamageUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.event.GameEvent;
import net.tiyoy.tb.ModEnchantments;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class TankBusterMixin {

    @Inject(method = "applyDamage", at = @At("HEAD"), cancellable = true)
    private void onApplyDamage(ServerWorld world, DamageSource source, float amount, CallbackInfo ci) {
        if (!(source.getAttacker() instanceof PlayerEntity player)) return;

        RegistryEntry<Enchantment> enchantEntry = world.getRegistryManager()
            .getOrThrow(RegistryKeys.ENCHANTMENT)
            .getOrThrow(ModEnchantments.TANK_BUSTER);

        int level = EnchantmentHelper.getLevel(enchantEntry, player.getMainHandStack());
        if (level <= 0) return;

        LivingEntity self = (LivingEntity)(Object)this;

        if (self.isInvulnerableTo(world, source)) return;

        float armorValue = (float) self.getAttributeValue(EntityAttributes.ARMOR);
        float toughness = (float) self.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);
        float reducedDamage = DamageUtil.getDamageLeft(self, amount, source, armorValue, toughness);

        float piercePercent = level * 0.07F;
        float trueDamage = amount * piercePercent;
        float normalDamage = reducedDamage * (1 - piercePercent);
        float finalDamage = trueDamage + normalDamage;

        System.out.println("[DEBUG] raw=" + amount + " reduced=" + reducedDamage + " final=" + finalDamage);

        // langsung apply damage ke health, skip semua proses vanilla
        self.setHealth(self.getHealth() - finalDamage);
        self.getDamageTracker().onDamage(source, finalDamage);
        self.emitGameEvent(GameEvent.ENTITY_DAMAGE);

        ci.cancel(); // stop method vanilla, kita udah handle manual
    }

    // @Inject(method = "applyArmorToDamage", at = @At("RETURN"), cancellable = true)
    // private void onApplyArmor(DamageSource source, float originalDamage, CallbackInfoReturnable<Float> cir) {
    //     if (!(source.getAttacker() instanceof PlayerEntity player)) return;
    //     if (!(player.getWorld() instanceof ServerWorld serverWorld)) return;

    //     RegistryEntry<Enchantment> enchantEntry = serverWorld.getRegistryManager()
    //         .getOrThrow(RegistryKeys.ENCHANTMENT)
    //         .getOrThrow(ModEnchantments.TANK_BUSTER);

    //     int level = EnchantmentHelper.getLevel(enchantEntry, player.getMainHandStack());

    //     System.out.println("[DEBUG] Armor Piercing level: " + level);

    //     if (level <= 0) return;

    //     float reducedDamage = cir.getReturnValue();
    //     float piercePercent = level * 0.1F;

    //     float trueDamage = originalDamage * piercePercent;
    //     float normalDamage = reducedDamage * (1 - piercePercent);

    //     System.out.println("[DEBUG] original=" + originalDamage + " reduced=" + reducedDamage + " final=" + (trueDamage + normalDamage));

    //     cir.setReturnValue(trueDamage + normalDamage);
    // }
}