package com.finderfeed.fdbosses.content.entities.netzach.train_attack;

import java.util.HashMap;
import java.util.List;

public class FullTrainAttackPatterns {

    public static final String DIRECT_ROWS_A = "direct_rows_a";
    public static final String DIRECT_ROWS_B = "direct_rows_b";
    public static final String TRACK_MANIA_1 = "track_mania_1";
    public static final String TRACK_MANIA_2 = "track_mania_2";
    public static final String STABILIZER_BLOCKING_TRAINS = "stabilizer_blocking_trains";
    public static final String TRACK_MANIA_3 = "track_mania_3";
    public static final String TRACK_MANIA_1_ROTATED_90 = "track_mania_1_rotated_90";
    public static final String TRACK_MANIA_2_ROTATED_90 = "track_mania_2_rotated_90";
    public static final String TRACK_MANIA_3_ROTATED_90 = "track_mania_3_rotated_90";

    public static final String STUN_DEFENCE = "stun_defence";
    public static final String STUN_DEFENCE_ROTATED_90 = "stun_defence_r90";

    public static final HashMap<String, List<TrainAttackPattern>> AUXILIARY_PATTERNS = new HashMap<>();
    public static final HashMap<String, List<TrainAttackPattern>> NORMAL_PATTERNS = new HashMap<>();

    public static final List<TrainAttackPattern> DIRECT_ROWS_A_FULL_ATTACK_PATTERN = register(DIRECT_ROWS_A, false,
            TrainAttackPatterns.DIRECT_ROWS_A_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_A_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_A_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_A_PATH_4_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_A_PATH_5_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_A_PATH_6_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> DIRECT_ROWS_B_FULL_ATTACK_PATTERN = register(DIRECT_ROWS_B, false,
            TrainAttackPatterns.DIRECT_ROWS_B_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_B_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_B_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_B_PATH_4_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_B_PATH_5_ATTACK_PATTERN,
            TrainAttackPatterns.DIRECT_ROWS_B_PATH_6_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> TRACK_MANIA_1_FULL_ATTACK_PATTERN = register(TRACK_MANIA_1, false,
            TrainAttackPatterns.TRACK_MANIA_1_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_1_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_1_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_1_PATH_4_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> TRACK_MANIA_2_FULL_ATTACK_PATTERN = register(TRACK_MANIA_2, false,
            TrainAttackPatterns.TRACK_MANIA_2_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_2_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_2_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_2_PATH_4_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> STABILIZER_BLOCKING_TRAINS_FULL_ATTACK_PATTERN = register(STABILIZER_BLOCKING_TRAINS, true,
            TrainAttackPatterns.STABILIZER_BLOCKING_TRAINS_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.STABILIZER_BLOCKING_TRAINS_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.STABILIZER_BLOCKING_TRAINS_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.STABILIZER_BLOCKING_TRAINS_PATH_4_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> TRACK_MANIA_3_FULL_ATTACK_PATTERN = register(TRACK_MANIA_3, false,
            TrainAttackPatterns.TRACK_MANIA_3_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_3_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_3_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_3_PATH_4_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> TRACK_MANIA_1_ROTATED_90_FULL_ATTACK_PATTERN = register(TRACK_MANIA_1_ROTATED_90, false,
            TrainAttackPatterns.TRACK_MANIA_1_ROTATED_90_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_1_ROTATED_90_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_1_ROTATED_90_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_1_ROTATED_90_PATH_4_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> TRACK_MANIA_2_ROTATED_90_FULL_ATTACK_PATTERN = register(TRACK_MANIA_2_ROTATED_90,false,
            TrainAttackPatterns.TRACK_MANIA_2_ROTATED_90_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_2_ROTATED_90_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_2_ROTATED_90_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_2_ROTATED_90_PATH_4_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> TRACK_MANIA_3_ROTATED_90_FULL_ATTACK_PATTERN = register(TRACK_MANIA_3_ROTATED_90,false,
            TrainAttackPatterns.TRACK_MANIA_3_ROTATED_90_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_3_ROTATED_90_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_3_ROTATED_90_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.TRACK_MANIA_3_ROTATED_90_PATH_4_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> STUN_DEFENCE_FULL_ATTACK_PATTERN = register(STUN_DEFENCE, true,
            TrainAttackPatterns.STUN_DEFENCE_PATH_1_ATTACK_PATTERN,
            TrainAttackPatterns.STUN_DEFENCE_PATH_2_ATTACK_PATTERN,
            TrainAttackPatterns.STUN_DEFENCE_PATH_3_ATTACK_PATTERN,
            TrainAttackPatterns.STUN_DEFENCE_PATH_4_ATTACK_PATTERN,
            TrainAttackPatterns.STUN_DEFENCE_PATH_5_ATTACK_PATTERN);

    public static final List<TrainAttackPattern> STUN_DEFENCE_ROTATED_FULL_ATTACK_PATTERN = register(STUN_DEFENCE_ROTATED_90, true,
            TrainAttackPatterns.STUN_DEFENCE_PATH_1_ATTACK_PATTERN_ROTATED,
            TrainAttackPatterns.STUN_DEFENCE_PATH_2_ATTACK_PATTERN_ROTATED,
            TrainAttackPatterns.STUN_DEFENCE_PATH_3_ATTACK_PATTERN_ROTATED,
            TrainAttackPatterns.STUN_DEFENCE_PATH_4_ATTACK_PATTERN_ROTATED,
            TrainAttackPatterns.STUN_DEFENCE_PATH_5_ATTACK_PATTERN_ROTATED);

    public static List<TrainAttackPattern> register(String id, boolean auxiliary, TrainAttackPattern... patterns){
        List<TrainAttackPattern> result = List.of(patterns);

        if (auxiliary){
            AUXILIARY_PATTERNS.put(id, result);
        }else{
            NORMAL_PATTERNS.put(id, result);
        }

        return result;
    }
}
