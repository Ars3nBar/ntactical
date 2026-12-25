package com.ntactical;

import com.ntactical.block.RadarBlock;
import com.ntactical.block.entity.RadarBlockEntity;
import com.ntactical.entity.BulletEntity;
import com.ntactical.item.TacticalRifleItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.BlockSoundGroup;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class NTacticalMod implements ModInitializer {
    public static final String MOD_ID = "ntactical";

    // 1. РЛС-станция (блок + сущность блока)
    public static final Block RADAR_BLOCK = Registry.register(
            Registries.BLOCK,
            Identifier.of(MOD_ID, "radar_station"),
            new RadarBlock(AbstractBlock.Settings.create()
                    .mapColor(MapColor.IRON_GRAY)
                    .strength(4.5f)
                    .sounds(BlockSoundGroup.METAL)
                    .nonOpaque())
    );

    public static final Item RADAR_ITEM = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "radar_station"),
            new BlockItem(RADAR_BLOCK, new Item.Settings())
    );

    public static final BlockEntityType<RadarBlockEntity> RADAR_BLOCK_ENTITY = Registry.register(
            Registries.BLOCK_ENTITY_TYPE,
            Identifier.of(MOD_ID, "radar_entity"),
            FabricBlockEntityTypeBuilder.create(RadarBlockEntity::new, RADAR_BLOCK).build()
    );

    // 2. Патроны 5.56x45 мм НАТО
    public static final Item AMMO_556 = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "ammo_556"),
            new Item(new Item.Settings().maxCount(64))
    );

    // 3. Тактическая винтовка M4A1-N
    public static final Item TACTICAL_RIFLE = Registry.register(
            Registries.ITEM,
            Identifier.of(MOD_ID, "tactical_rifle"),
            new TacticalRifleItem(new Item.Settings().maxCount(1))
    );

    // 4. Сущность трассирующей пули
    public static final EntityType<BulletEntity> BULLET_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(MOD_ID, "bullet"),
            EntityType.Builder.<BulletEntity>create(BulletEntity::new, SpawnGroup.MISC)
                    .dimensions(0.15f, 0.15f)
                    .maxTrackingRange(128)
                    .trackingTickInterval(1)
                    .build()
    );

    // 5. Креатив-вкладка N-Tactical
    public static final ItemGroup NTACTICAL_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            Identifier.of(MOD_ID, "ntactical_tab"),
            FabricItemGroup.builder()
                    .displayName(Text.literal("N-Tactical"))
                    .icon(() -> new ItemStack(TACTICAL_RIFLE))
                    .entries((context, entries) -> {
                        entries.add(RADAR_ITEM);
                        entries.add(TACTICAL_RIFLE);
                        entries.add(AMMO_556);
                    })
                    .build()
    );

    @Override
    public void onInitialize() {
        // Инициализация N-Tactical завершена
    }
}
