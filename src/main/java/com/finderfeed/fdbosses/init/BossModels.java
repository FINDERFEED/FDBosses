package com.finderfeed.fdbosses.init;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdlib.systems.FDRegistries;
import com.finderfeed.fdlib.systems.bedrock.models.FDModelInfo;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class BossModels {

    public static final DeferredRegister<FDModelInfo> INFOS = DeferredRegister.create(FDRegistries.MODELS, FDBosses.MOD_ID);

    public static final Supplier<FDModelInfo> CHESED = INFOS.register("chesed",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"),1f));
    public static final Supplier<FDModelInfo> CHESED_INFLATED = INFOS.register("chesed_inflated",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"),1.2f));
    public static final Supplier<FDModelInfo> CHESED_CRYSTAL_LAYER = INFOS.register("chesed_crystal_layer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"),1.01f));
    public static final Supplier<FDModelInfo> CHESED_ELECTRIC_SPHERE = INFOS.register("chesed_electric_sphere",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"electric_orb"),1f));
    public static final Supplier<FDModelInfo> CHESED_CRYSTAL = INFOS.register("chesed_crystal",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_crystal"),1f));
    public static final Supplier<FDModelInfo> CHESED_MONOLITH = INFOS.register("chesed_monolith",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_monolith"),1f));
    public static final Supplier<FDModelInfo> CHESED_KINETIC_FIELD = INFOS.register("chesed_kinetic_field",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_kinetic_field"),1f));
    public static final Supplier<FDModelInfo> BOSS_SPAWNER = INFOS.register("boss_spawner",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"boss_spawner"),1f));
    public static final Supplier<FDModelInfo> BOSS_SPAWNER_CRYSTAL_LAYER = INFOS.register("boss_spawner_crystal_layer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"boss_spawner"),1.01f));
    public static final Supplier<FDModelInfo> CHESED_RAY_REFLECTOR = INFOS.register("chesed_ray_reflector",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_ray_reflector"),1f));

    public static final Supplier<FDModelInfo> WIP_MODEL = INFOS.register("wip",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"wip"),1f));

    //Malkuth
    public static final Supplier<FDModelInfo> MALKUTH = INFOS.register("malkuth",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_SCREEN = INFOS.register("malkuth_screen",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_screen"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_SWORD = INFOS.register("malkuth_sword",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_sword"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_CRUSH_ATTACK = INFOS.register("malkuth_crush_attack",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_crush_attack"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_CANNON = INFOS.register("malkuth_cannon",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_cannon"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_CANNON_PROJECTILE = INFOS.register("malkuth_cannon_projectile",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_cannon_projectile"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_EARTHQUAKE_PART = INFOS.register("malkuth_earthquake_part",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_earthquake_part"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_BOULDER_ICE = INFOS.register("malkuth_boulder_ice",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_boulder_ice"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_BOULDER_FIRE = INFOS.register("malkuth_boulder_fire",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_boulder_fire"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_PLATFORM = INFOS.register("malkuth_platform",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_platform"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_REPAIR_CRYSTAL = INFOS.register("malkuth_repair_crystal",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_repair_crystal"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_SPAWNER = INFOS.register("malkuth_boss_spawner",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_boss_spawner"),1f));

    public static final Supplier<FDModelInfo> MALKUTH_WARRIOR = INFOS.register("malkuth_warrior",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_warrior"),1f));


    //Geburah
    public static final Supplier<FDModelInfo> GEBURAH = INFOS.register("geburah",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"geburah"),1f));
    public static final Supplier<FDModelInfo> GEBURAH_LAYER = INFOS.register("geburah_layer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"geburah_no_core"),1.01f));
    public static final Supplier<FDModelInfo> JUDGEMENT_BALL = INFOS.register("judgement_ball",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"judgement_ball"),1f));
    public static final Supplier<FDModelInfo> JUDGEMENT_BALL_LAYER = INFOS.register("judgement_ball_layer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"judgement_ball"),1.05f));
    public static final Supplier<FDModelInfo> JUSTICE_HAMMER = INFOS.register("justice_hammer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"justice_hammer"),1.0f));
    public static final Supplier<FDModelInfo> JUDGEMENT_BIRD = INFOS.register("judgement_bird",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"judgement_bird"),1.0f));
    public static final Supplier<FDModelInfo> JUDGEMENT_BIRD_LAYER = INFOS.register("judgement_bird_layer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"judgement_bird"),1.05f));
    public static final Supplier<FDModelInfo> GEBURAH_BELL = INFOS.register("geburah_bell",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"geburah_bell"),1f));
    public static final Supplier<FDModelInfo> JUSTITIA = INFOS.register("justitia",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"justitia"),1f));

    //Items
    public static final Supplier<FDModelInfo> CHESED_ITEM = INFOS.register("chesed_item",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_item"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_FIST = INFOS.register("malkuth_fist",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_fist"),1f));
    public static final Supplier<FDModelInfo> MALKUTH_FIST_LAYER = INFOS.register("malkuth_fist_layer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_fist"),1.1f));
    public static final Supplier<FDModelInfo> MALKUTH_FIST_FLYING = INFOS.register("malkuth_fist_flying",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_fist_flying"),1.0f));
    public static final Supplier<FDModelInfo> DIVINE_GEAR = INFOS.register("divine_gear",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"divine_gear"),1.0f));


    //Netzach
    public static final Supplier<FDModelInfo> NETZACH_ETERNITY_SPIRIT = INFOS.register("netzach_eternity_spirit", () -> new FDModelInfo(FDBosses.location("netzach_eternity_spirit"), 1f));
    public static final Supplier<FDModelInfo> NETZACH_ETERNITY_SPIRIT_BUTTON = INFOS.register("netzach_eternity_spirit_button", () -> new FDModelInfo(FDBosses.location("netzach_eternity_spirit_button"), 1f));
    public static final Supplier<FDModelInfo> NETZACH_PLATFORM_CONTROLLER = INFOS.register("netzach_platform_controller", () -> new FDModelInfo(FDBosses.location("netzach_platform_controller"), 1f));
    public static final Supplier<FDModelInfo> NETZACH = INFOS.register("netzach",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"),1.0f));
    public static final Supplier<FDModelInfo> NETZACH_LAYER = INFOS.register("netzach_layer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"),1.05f));
    public static final Supplier<FDModelInfo> NETZACH_CANE = INFOS.register("netzach_cane",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach_cane"),1.0f));
    public static final Supplier<FDModelInfo> NETZACH_CANE_LAYER = INFOS.register("netzach_cane_layer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach_cane"),1.05f));
    public static final Supplier<FDModelInfo> NETZACH_BAZOOKA = INFOS.register("netzach_bazooka",()->new FDModelInfo(FDBosses.location("netzach_bazooka"),1.0f));
    public static final Supplier<FDModelInfo> NETZACH_REVOLVER_BULLET = INFOS.register("netzach_revolver_bullet",()->new FDModelInfo(FDBosses.location("netzach_revolver_bullet"),1.0f));
    public static final Supplier<FDModelInfo> NETZACH_REVOLVER_BULLET_LAYER = INFOS.register("netzach_revolver_bullet_layer",()->new FDModelInfo(FDBosses.location("netzach_revolver_bullet"),1.35f));
    public static final Supplier<FDModelInfo> NETZACH_ROCKET = INFOS.register("netzach_rocket",()->new FDModelInfo(FDBosses.location("netzach_rocket"),1.0f));
    public static final Supplier<FDModelInfo> NETZACH_REVOLVER = INFOS.register("netzach_revolver",()->new FDModelInfo(FDBosses.location("netzach_revolver"),1.0f));
    public static final Supplier<FDModelInfo> GEAR_ATTACK = INFOS.register("gear_attack",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"gear_attack"),1.0f));
    public static final Supplier<FDModelInfo> PLAYER_MODEL = INFOS.register("player_model",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"player_model"),1.0f));
    public static final Supplier<FDModelInfo> CLOCK_PENDULUM = INFOS.register("clock_pendulum",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_pendulum"),1.0f));
    public static final Supplier<FDModelInfo> CLOCK_ATTACK_ARROW = INFOS.register("clock_arrow",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_arrow"),1.0f));
    public static final Supplier<FDModelInfo> TIME_STABILIZER = INFOS.register("time_stabilizer",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"time_stabilizer"),1.0f));
    public static final Supplier<FDModelInfo> CLOCK_WYVERN = INFOS.register("clock_wyvern",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_dragon"),1.0f));
    public static final Supplier<FDModelInfo> CLOCK_WYVERN_CHARGING_SPOT = INFOS.register("clock_wyvern_charging_body",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern_charging_body"),1.0f));
    public static final Supplier<FDModelInfo> DOOM_TRAIN_TUNNEL = INFOS.register("doom_train_tunnel",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"doom_train_tunnel"),1.0f));
    public static final Supplier<FDModelInfo> DOOM_TRAIN = INFOS.register("doom_train",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"doom_train"),1.0f));
    public static final Supplier<FDModelInfo> DOOM_TRAIN_WAGON = INFOS.register("doom_train_wagon",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"doom_train_wagon"),1.0f));
    public static final Supplier<FDModelInfo> DOOM_TRAIN_RAILS = INFOS.register("doom_train_rails",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"doom_train_rails"),1.0f));
    public static final Supplier<FDModelInfo> DOOM_TRAIN_RAILS_TURN = INFOS.register("doom_train_rails_turn",()->new FDModelInfo(ResourceLocation.tryBuild(FDBosses.MOD_ID,"doom_trrain_rails_turn"),1.0f));


}
