package com.ntactical.item;

import com.ntactical.NTacticalMod;
import com.ntactical.entity.BulletEntity;
import net.minecraft.client.render.item.BuiltinModelItemRenderer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.NbtComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.*;
import software.bernie.geckolib.model.DefaultedItemGeoModel;
import software.bernie.geckolib.renderer.GeoItemRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.function.Consumer;

public class TacticalRifleItem extends Item implements GeoItem {
    private static final int MAX_AMMO = 30;
    private static final RawAnimation SHOOT_ANIM = RawAnimation.begin().thenPlay("animation.rifle.shoot");
    private static final RawAnimation RELOAD_ANIM = RawAnimation.begin().thenPlay("animation.rifle.reload");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public TacticalRifleItem(Settings settings) {
        super(settings);
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity player, Hand hand) {
        ItemStack stack = player.getStackInHand(hand);
        int currentAmmo = getAmmo(stack);

        // Если магазин пуст — пробуем перезарядиться из инвентаря
        if (currentAmmo <= 0) {
            if (tryReload(world, player, stack)) {
                player.getItemCooldownManager().set(this, 35); // 1.75 сек на перезарядку
                return TypedActionResult.consume(stack);
            } else {
                if (!world.isClient) {
                    world.playSound(null, player.getBlockPos(), SoundEvents.BLOCK_DISPENSER_FAIL, SoundCategory.PLAYERS, 1.0f, 1.8f);
                    player.sendMessage(Text.literal("§c[N-Tactical] §7Нет патронов 5.56x45 мм!"), true);
                }
                return TypedActionResult.fail(stack);
            }
        }

        // Выстрел
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            setAmmo(stack, currentAmmo - 1);

            // Спавн пули
            BulletEntity bullet = new BulletEntity(NTacticalMod.BULLET_ENTITY, world);
            bullet.setOwner(player);
            Vec3d look = player.getRotationVec(1.0f);
            bullet.setPosition(player.getX() + look.x * 0.8, player.getEyeY() - 0.1 + look.y * 0.8, player.getZ() + look.z * 0.8);
            bullet.setVelocity(look.x, look.y, look.z, 4.5f, 0.4f); // Высокая скорость, минимальный разброс
            world.spawnEntity(bullet);

            // Звук выстрела + дульная вспышка
            world.playSound(null, player.getBlockPos(), SoundEvents.ENTITY_GENERIC_EXPLODE.value(), SoundCategory.PLAYERS, 0.55f, 2.2f);
            serverWorld.spawnParticles(ParticleTypes.FLAME,
                    player.getX() + look.x * 1.1, player.getEyeY() - 0.1 + look.y * 1.1, player.getZ() + look.z * 1.1,
                    3, 0.02, 0.02, 0.02, 0.01);

            // Запуск 3D-анимации отдачи затвора
            triggerAnim(player, GeoItem.getOrAssignId(stack, serverWorld), "gun_controller", "shoot");
        } else {
            // Легкая отдача камеры на клиенте
            player.setPitch(player.getPitch() - 1.3f);
            player.setYaw(player.getYaw() + (world.random.nextFloat() - 0.5f) * 0.8f);
        }

        // Скорострельность: 1 выстрел каждые 3 тика (~600 выстр/мин)
        player.getItemCooldownManager().set(this, 3);
        return TypedActionResult.success(stack, world.isClient);
    }

    private boolean tryReload(World world, PlayerEntity player, ItemStack rifleStack) {
        if (player.getAbilities().creativeMode) {
            setAmmo(rifleStack, MAX_AMMO);
            playReloadEffects(world, player, rifleStack);
            return true;
        }

        int needed = MAX_AMMO;
        int collected = 0;

        for (int i = 0; i < player.getInventory().size(); i++) {
            ItemStack invStack = player.getInventory().getStack(i);
            if (invStack.isOf(NTacticalMod.AMMO_556)) {
                int take = Math.min(needed - collected, invStack.getCount());
                invStack.decrement(take);
                collected += take;
                if (collected >= needed) break;
            }
        }

        if (collected > 0) {
            setAmmo(rifleStack, collected);
            playReloadEffects(world, player, rifleStack);
            return true;
        }
        return false;
    }

    private void playReloadEffects(World world, PlayerEntity player, ItemStack stack) {
        if (!world.isClient && world instanceof ServerWorld serverWorld) {
            world.playSound(null, player.getBlockPos(), SoundEvents.ITEM_ARMOR_EQUIP_IRON.value(), SoundCategory.PLAYERS, 1.0f, 1.4f);
            triggerAnim(player, GeoItem.getOrAssignId(stack, serverWorld), "gun_controller", "reload");
            player.sendMessage(Text.literal("§b[N-Tactical] §aПерезарядка... (" + getAmmo(stack) + "/" + MAX_AMMO + ")"), true);
        }
    }

    private int getAmmo(ItemStack stack) {
        NbtComponent comp = stack.get(DataComponentTypes.CUSTOM_DATA);
        if (comp == null) return MAX_AMMO;
        NbtCompound nbt = comp.copyNbt();
        return nbt.contains("Ammo") ? nbt.getInt("Ammo") : MAX_AMMO;
    }

    private void setAmmo(ItemStack stack, int amount) {
        NbtComponent.set(DataComponentTypes.CUSTOM_DATA, stack, nbt -> nbt.putInt("Ammo", amount));
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        tooltip.add(Text.literal("§7Калибр: §b5.56x45 мм НАТО"));
        tooltip.add(Text.literal("§7Магазин: §a" + getAmmo(stack) + " §7/ §f" + MAX_AMMO));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "gun_controller", 0, state -> PlayState.STOP)
                .triggerableAnim("shoot", SHOOT_ANIM)
                .triggerableAnim("reload", RELOAD_ANIM));
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private GeoItemRenderer<TacticalRifleItem> renderer;

            @Override
            public BuiltinModelItemRenderer getGeoItemRenderer() {
                if (this.renderer == null) {
                    this.renderer = new GeoItemRenderer<>(new DefaultedItemGeoModel<>(Identifier.of(NTacticalMod.MOD_ID, "tactical_rifle")));
                }
                return this.renderer;
            }
        });
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }
}
