package com.finderfeed.fdbosses.init;

import com.finderfeed.fdbosses.FDBosses;
import com.finderfeed.fdlib.systems.FDRegistries;
import com.finderfeed.fdlib.systems.bedrock.animations.Animation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BossAnims {


    public static DeferredRegister<Animation> ANIMATIONS = DeferredRegister.create(FDRegistries.ANIMATIONS, FDBosses.MOD_ID);

    public static DeferredHolder<Animation,Animation> CHESED_IDLE = ANIMATIONS.register("chesed_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_BOOM_ATTACK = ANIMATIONS.register("chesed_boom_attack", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_ATTACK = ANIMATIONS.register("chesed_attack", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_ROLL_UP = ANIMATIONS.register("chesed_roll_up", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_ROLL_UP_END = ANIMATIONS.register("chesed_roll_up_end", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_SECOND_PHASE_PREPARE = ANIMATIONS.register("chesed_second_phase_prepare", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_SECOND_PHASE_STRIKE_WALLS = ANIMATIONS.register("chesed_second_phase_strike_walls", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_ROLL_UP_JUST_END /*_ALREADY YOU_ROLLING_BASTARD*/ = ANIMATIONS.register("chesed_roll_up_just_end", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_ROLL = ANIMATIONS.register("chesed_roll", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_ROLL_ROLL = ANIMATIONS.register("chesed_roll_roll", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_CAST = ANIMATIONS.register("chesed_cast", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_EARTHQUAKE_CAST = ANIMATIONS.register("chesed_earthquake_cast", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_ROCKFALL_CAST = ANIMATIONS.register("chesed_rockfall_cast", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> ELECTRIC_ORB_IDLE = ANIMATIONS.register("electric_orb_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"electric_orb"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_CRYSTAL_SPAWN = ANIMATIONS.register("chesed_crystal_spawn", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_crystal_animations"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_MONOLITH_IDLE = ANIMATIONS.register("chesed_monolith_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_monolith"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_MONOLITH_TURN_OFF = ANIMATIONS.register("chesed_monolith_turn_off", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_monolith"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_KINETIC_FIELD_SPAWN = ANIMATIONS.register("kinetic_field_spawn", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"kinetic_field"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_APPEAR = ANIMATIONS.register("chesed_appear", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_SCREEN_APPEAR = ANIMATIONS.register("chesed_screen_appear", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> CHESED_DEATH = ANIMATIONS.register("chesed_death", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed"));
    });
    public static DeferredHolder<Animation,Animation> RAY_REFLECTOR_ACTIVATE = ANIMATIONS.register("ray_reflector_activate", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_ray_reflector_animations"));
    });


    //MALKUTH
    public static DeferredHolder<Animation,Animation> MALKUTH_TEST = ANIMATIONS.register("test_malkuth", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_IDLE = ANIMATIONS.register("malkuth_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SLASH_FIRE = ANIMATIONS.register("malkuth_slash_fire", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SLASH_ICE = ANIMATIONS.register("malkuth_slash_ice", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_JUMP_FORWARD_PREPARE = ANIMATIONS.register("malkuth_jump_forward_prepare", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_JUMP_CRUSH_ATTACK_START = ANIMATIONS.register("malkuth_jump_crush_attack_start", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_JUMP_CRUSH_ATTACK_MIDAIR = ANIMATIONS.register("malkuth_jump_crush_attack_midair", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_JUMP_CRUSH_ATTACK_END = ANIMATIONS.register("malkuth_jump_crush_attack_end", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_PULL_AND_PUNCH = ANIMATIONS.register("malkuth_pull_and_punch", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SCREEN_APPEAR = ANIMATIONS.register("malkuth_screen_appear", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SCREEN_IDLE = ANIMATIONS.register("malkuth_screen_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_CRUSH_ATTACK_CRUSH = ANIMATIONS.register("malkuth_crush_attack_attack", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_crush_attack"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_CANNON_SHOOT = ANIMATIONS.register("malkuth_cannon_shoot", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_cannon"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_CANNON_BREAK = ANIMATIONS.register("malkuth_cannon_break", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_cannon"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_CANNON_REPAIR = ANIMATIONS.register("malkuth_cannon_repair", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_cannon"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_CANNON_SUMMON = ANIMATIONS.register("malkuth_cannon_summon", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_cannon"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_JUMP_AND_LAND = ANIMATIONS.register("malkuth_jump_and_land", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_JUMP_AND_CRUSH = ANIMATIONS.register("malkuth_jump_with_crush", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_CRUSH_ATTACK_FULL = ANIMATIONS.register("malkuth_jump_crush_attack_full", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SWORD_FORWARD = ANIMATIONS.register("malkuth_sword_forward", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_CAROUSEL_SLASH_1 = ANIMATIONS.register("malkuth_carousel_slash_1", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_GIANT_SWORD_ATTACK = ANIMATIONS.register("malkuth_giant_sword_attack", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SINGLE_EARTHQUAKE_FIRE = ANIMATIONS.register("malkuth_single_earthquake_fire", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SINGLE_EARTHQUAKE_ICE = ANIMATIONS.register("malkuth_single_earthquake_ice", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SUMMON_THROW_SIDE_STONES = ANIMATIONS.register("malkuth_summon_throw_side_stones", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_JUMP_TO_FLOAT = ANIMATIONS.register("malkuth_jump_to_float", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_FLOAT = ANIMATIONS.register("malkuth_float", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SUMMON_AND_FIRE_FIREBALLS = ANIMATIONS.register("malkuth_summon_fireballs", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_REPAIR_CRYSTAL_SUMMON = ANIMATIONS.register("malkuth_crystal_summon", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_repair_crystal"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_SUMMON_ANIM = ANIMATIONS.register("malkuth_summon_anim", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_WARRIOR_IDLE = ANIMATIONS.register("malkuth_warrior_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_warrior"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_WARRIOR_ATTACK = ANIMATIONS.register("malkuth_warrior_attack", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_warrior"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_WARRIOR_WALK = ANIMATIONS.register("malkuth_warrior_walk", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_warrior"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_WARRIOR_SLAM_EARTH = ANIMATIONS.register("malkuth_warrior_slam_earth", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_warrior"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_WARRIOR_DIE = ANIMATIONS.register("malkuth_warrior_die", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_warrior"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_DEATH = ANIMATIONS.register("malkuth_death", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth"));
    });

    //GEBURAH
    public static DeferredHolder<Animation,Animation> GEBURAH_STOMP = ANIMATIONS.register("geburah_stomp", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"geburah"));
    });

    public static DeferredHolder<Animation,Animation> GEBURAH_FIRE_CANNONS = ANIMATIONS.register("geburah_fire_all_cannons", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"geburah"));
    });

    public static DeferredHolder<Animation,Animation> JUSTICE_HAMMER_SMACK = ANIMATIONS.register("justice_hammer_smack", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"justice_hammer"));
    });

    public static DeferredHolder<Animation,Animation> GEBURAH_TILT_LEFT = ANIMATIONS.register("geburah_tilt_left", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"geburah"));
    });

    public static DeferredHolder<Animation,Animation> GEBURAH_TILT_RIGHT = ANIMATIONS.register("geburah_tilt_right", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"geburah"));
    });

    public static DeferredHolder<Animation,Animation> JUDGEMENT_BIRD_FLY = ANIMATIONS.register("judgement_bird_fly", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"judgement_bird"));
    });

    public static DeferredHolder<Animation,Animation> JUDGEMENT_BIRD_CAST = ANIMATIONS.register("judgement_bird_cast", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"judgement_bird"));
    });

    public static DeferredHolder<Animation,Animation> GEBURAH_BELL_RING = ANIMATIONS.register("geburah_bell_ring", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"geburah_bell"));
    });

    public static DeferredHolder<Animation,Animation> GEBURAH_APPEAR = ANIMATIONS.register("geburah_appear", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"geburah"));
    });

    //ITEMS
    public static DeferredHolder<Animation,Animation> CHESED_ITEM_IDLE = ANIMATIONS.register("chesed_item_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_item"));
    });

    public static DeferredHolder<Animation,Animation> CHESED_ITEM_USE = ANIMATIONS.register("chesed_item_use", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"chesed_item"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_FIST_FLYING = ANIMATIONS.register("malkuth_fist_flying", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_fist"));
    });

    public static DeferredHolder<Animation,Animation> MALKUTH_FIST_GRAB = ANIMATIONS.register("malkuth_fist_grab", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"malkuth_fist"));
    });

    public static DeferredHolder<Animation,Animation> DIVINE_GEAR_IDLE = ANIMATIONS.register("divine_gear_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"divine_gear"));
    });

    public static DeferredHolder<Animation,Animation> DIVINE_GEAR_SUMMON = ANIMATIONS.register("divine_gear_summon", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"divine_gear"));
    });

    public static DeferredHolder<Animation,Animation> DIVINE_GEAR_DEATH = ANIMATIONS.register("divine_gear_death", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"divine_gear"));
    });

    public static DeferredHolder<Animation,Animation> DIVINE_GEAR_ITEM_IDLE = ANIMATIONS.register("divine_gear_item_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"divine_gear"));
    });


    //NETZACH

    public static final DeferredHolder<Animation,Animation> NETZACH_ETERNITY_SPIRIT_OPEN_CHAINED = ANIMATIONS.register("netzach_eternity_spirit_open_chained", ()->{
        return new Animation(FDBosses.location("netzach_eternity_spirit"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ETERNITY_SPIRIT_IDLE_CHAINED = ANIMATIONS.register("netzach_eternity_spirit_idle_chained", ()->{
        return new Animation(FDBosses.location("netzach_eternity_spirit"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ETERNITY_SPIRIT_FALL_CHAINED = ANIMATIONS.register("netzach_eternity_spirit_fall_chained", ()->{
        return new Animation(FDBosses.location("netzach_eternity_spirit"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ETERNITY_SPIRIT_IDLE = ANIMATIONS.register("netzach_eternity_spirit_idle", ()->{
        return new Animation(FDBosses.location("netzach_eternity_spirit"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ETERNITY_SPIRIT_OPEN = ANIMATIONS.register("netzach_eternity_spirit_open", ()->{
        return new Animation(FDBosses.location("netzach_eternity_spirit"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ETERNITY_SPIRIT_CLOSE = ANIMATIONS.register("netzach_eternity_spirit_close", ()->{
        return new Animation(FDBosses.location("netzach_eternity_spirit"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ETERNITY_SPIRIT_BUTTON_SHOW = ANIMATIONS.register("netzach_eternity_spirit_button_show", ()->{
        return new Animation(FDBosses.location("netzach_eternity_spirit_button"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ETERNITY_SPIRIT_BUTTON_HIDE = ANIMATIONS.register("netzach_eternity_spirit_button_hide", ()->{
        return new Animation(FDBosses.location("netzach_eternity_spirit_button"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_QTE = ANIMATIONS.register("netzach_qte", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_IDLE = ANIMATIONS.register("netzach_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_ATTACK_SERIES_1 = ANIMATIONS.register("netzach_attack_series_1", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_FALL = ANIMATIONS.register("netzach_fall", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_FALL_END = ANIMATIONS.register("netzach_fall_end", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_THROW_GEAR_LEFT = ANIMATIONS.register("netzach_throw_gear_left", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_THROW_GEAR_RIGHT = ANIMATIONS.register("netzach_throw_gear_right", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_ROLLING_GEAR_LEFT = ANIMATIONS.register("netzach_rolling_gear_left", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_ROLLING_GEAR_RIGHT = ANIMATIONS.register("netzach_rolling_gear_right", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_PUSH_AWAY = ANIMATIONS.register("netzach_push_away", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_CRUSH = ANIMATIONS.register("netzach_crush", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static DeferredHolder<Animation,Animation> NETZACH_CAST_SOMETHING = ANIMATIONS.register("netzach_cast_something", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ULTIMATE_CHARGE_UP = ANIMATIONS.register("netzach_ultimate_charge_up", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_BAZOOKA_SHOOT = ANIMATIONS.register("netzach_bazooka_shoot", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_CLOCK_O_BALLS_SHOOT = ANIMATIONS.register("netzach_clock_o_balls_shoot", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_START_STUNRUSH = ANIMATIONS.register("netzach_start_stunrush", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ULTRAMEGASMACK = ANIMATIONS.register("netzach_ultramegasmack", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_STUNNED = ANIMATIONS.register("netzach_stunned", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_STUN_TRANSITION = ANIMATIONS.register("netzach_stun_transition", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_RIDE_DRAGON = ANIMATIONS.register("netzach_ride_dragon", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_RIDE_DRAGON_STUNNED = ANIMATIONS.register("netzach_ride_dragon_stunned", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_RIDE_DRAGON_OFFSET_UP = ANIMATIONS.register("netzach_ride_dragon_offset_up", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_RIDE_DRAGON_OFFSET_DOWN = ANIMATIONS.register("netzach_ride_dragon_offset_down", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_STUN_FLY_AWAY = ANIMATIONS.register("netzach_stun_fly_away", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_REVOLVER_SHOOT = ANIMATIONS.register("netzach_revolver_shoot", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static final DeferredHolder<Animation,Animation> NETZACH_ULTIMATE_END = ANIMATIONS.register("netzach_ultimate_end", ()->{
        return new Animation(FDBosses.location("netzach"));
    });

    public static DeferredHolder<Animation,Animation> TIME_STABILIZER_GEARS = ANIMATIONS.register("time_stabilizer_gears_rotate", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"time_stabilizer"));
    });

    public static DeferredHolder<Animation,Animation> TIME_STABILIZER_GEARS_BROKEN = ANIMATIONS.register("time_stabilizer_gears_broken", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"time_stabilizer"));
    });

    public static DeferredHolder<Animation,Animation> TIME_STABILIZER_CLOCK = ANIMATIONS.register("time_stabilizer_clock_rotate", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"time_stabilizer"));
    });

    public static DeferredHolder<Animation,Animation> TIME_STABILIZER_CLOCK_BROKEN = ANIMATIONS.register("time_stabilizer_clock_broken", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"time_stabilizer"));
    });

    public static final DeferredHolder<Animation,Animation> CLOCK_WYVERN_FLY_IN = ANIMATIONS.register("clock_wyvern_fly_in",
            () -> new Animation(FDBosses.location("clock_wyvern")));

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_IDLE = ANIMATIONS.register("clock_wyvern_idle", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_SPINNING_GEARS = ANIMATIONS.register("clock_wyvern_spinning_gears", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_FLYING = ANIMATIONS.register("clock_wyvern_flying", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_START_FLYING = ANIMATIONS.register("clock_wyvern_start_flying", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_FLYING_STATIONARY = ANIMATIONS.register("clock_wyvern_flying_stationary", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_WALK = ANIMATIONS.register("clock_wyvern_walk", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_BITE_EARTH = ANIMATIONS.register("clock_wyvern_bite_earth", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_SLAM_EARTH = ANIMATIONS.register("clock_wyvern_slam_earth", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static final DeferredHolder<Animation,Animation> CLOCK_WYVERN_SMACK_EARTH_LEFT = ANIMATIONS.register("clock_wyvern_smack_earth_left", ()->{
        return new Animation(FDBosses.location("clock_wyvern"));
    });

    public static final DeferredHolder<Animation,Animation> CLOCK_WYVERN_SMACK_EARTH_RIGHT = ANIMATIONS.register("clock_wyvern_smack_earth_right", ()->{
        return new Animation(FDBosses.location("clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_FLY_AND_SLAM = ANIMATIONS.register("clock_wyvern_fly_and_slam", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_TURN_RIGHT = ANIMATIONS.register("clock_wyvern_turn_right", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_TURN_LEFT = ANIMATIONS.register("clock_wyvern_turn_left", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_TIMED_RAY_ATTACK = ANIMATIONS.register("clock_wyvern_timed_ray_attack", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_STUNNED = ANIMATIONS.register("clock_wyvern_stun", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_CHARGING_BODY_WROOM_WROOM = ANIMATIONS.register("clock_wyvern_charging_body_car_wroom_wroom", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern_charging_body"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_CHARGING_BODY_START = ANIMATIONS.register("clock_wyvern_charging_body_start", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern_charging_body"));
    });

    public static DeferredHolder<Animation,Animation> CLOCK_WYVERN_CLOCK_O_BALL = ANIMATIONS.register("clock_wyvern_clockoball", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"clock_wyvern"));
    });

    public static DeferredHolder<Animation,Animation> DOOM_TRAIN_TUNNEL_APPEAR = ANIMATIONS.register("doom_train_tunnel_appear", ()->{
        return new Animation(ResourceLocation.tryBuild(FDBosses.MOD_ID,"doom_train_tunnel"));
    });

    public static final DeferredHolder<Animation,Animation> DOOM_TRAIN_RIDE = ANIMATIONS.register("doom_train_ride", ()->{
        return new Animation(FDBosses.location("doom_train"));
    });

}
