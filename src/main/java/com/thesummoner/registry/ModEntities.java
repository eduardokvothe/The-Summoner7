package com.thesummoner.registry;

import com.thesummoner.TheSummonerMod;
import com.thesummoner.entity.SalamanderEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.levelgen.Heightmap;

public class ModEntities {

    public static final Identifier SALAMANDER_ID =
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "salamander");

    public static final ResourceKey<EntityType<?>> SALAMANDER_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, SALAMANDER_ID);

    public static final EntityType<SalamanderEntity> SALAMANDER = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            SALAMANDER_ID,
            EntityType.Builder.of(SalamanderEntity::new, MobCategory.CREATURE)
                    .sized(0.55F, 0.65F)
                    .fireImmune()
                    .build(SALAMANDER_KEY)
    );

    public static final Identifier IMP_DEMON_ID =
            Identifier.fromNamespaceAndPath(TheSummonerMod.MOD_ID, "imp_demon");

    public static final ResourceKey<EntityType<?>> IMP_DEMON_KEY =
            ResourceKey.create(Registries.ENTITY_TYPE, IMP_DEMON_ID);

    public static final EntityType<SalamanderEntity> IMP_DEMON = Registry.register(
            BuiltInRegistries.ENTITY_TYPE,
            IMP_DEMON_ID,
            EntityType.Builder.of(SalamanderEntity::new, MobCategory.CREATURE)
                    .sized(0.55F, 0.65F)
                    .fireImmune()
                    .build(IMP_DEMON_KEY)
    );

    public static void registerEntities() {
        FabricDefaultAttributeRegistry.register(SALAMANDER, SalamanderEntity.createAttributes());
        FabricDefaultAttributeRegistry.register(IMP_DEMON, SalamanderEntity.createAttributes());

        SpawnPlacements.register(
                SALAMANDER,
                SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                PathfinderMob::checkMobSpawnRules
        );

        BiomeModifications.addSpawn(
                BiomeSelectors.tag(BiomeTags.IS_SAVANNA)
                        .or(BiomeSelectors.tag(BiomeTags.IS_BADLANDS))
                        .or(BiomeSelectors.includeByKey(Biomes.DESERT, Biomes.BASALT_DELTAS)),
                MobCategory.CREATURE,
                SALAMANDER,
                8,
                1,
                2
        );
    }
}
