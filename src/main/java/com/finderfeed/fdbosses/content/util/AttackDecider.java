package com.finderfeed.fdbosses.content.util;

import com.finderfeed.fdlib.data_structures.Pair;
import com.finderfeed.fdlib.nbt.AutoSerializable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weight;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandomList;

import java.util.ArrayList;
import java.util.List;

public class AttackDecider implements AutoSerializable {

    private final RandomSource random;
    private final WeightedRandomList<AttackDeciderUnit> attacks;
    private final List<Pair<Integer, Integer>> attacksOnCooldown = new ArrayList<>();

    public AttackDecider(RandomSource random, AttackDeciderUnit... attacks){
        this.random = random;
        this.attacks = WeightedRandomList.create(attacks);
    }

    public static Builder builder(RandomSource random){
        return new Builder(random);
    }

    public int getRandomAttack(){
        AttackDeciderUnit attack;
        do {
            attack = this.attacks.getRandom(this.random).get();
        } while (this.isOnCooldown(attack.attackId));

        var iterator = this.attacksOnCooldown.iterator();
        while (iterator.hasNext()){
            var cooldown = iterator.next();
            cooldown.second--;
            if (cooldown.second <= 0){
                iterator.remove();
            }
        }

        if (attack.cooldown != 0){
            this.attacksOnCooldown.add(new Pair<>(attack.attackId, attack.cooldown));
        }

        return attack.attackId;
    }

    private boolean isOnCooldown(int attackId){
        for (var cooldown : this.attacksOnCooldown){
            if (cooldown.first == attackId){
                return true;
            }
        }
        return false;
    }

    public void removeCooldowns(){
        this.attacksOnCooldown.clear();
    }

    @Override
    public void autoSave(CompoundTag tag) {
        int size = attacksOnCooldown.size();
        tag.putInt("cooldownsList", size);

        int i = 0;
        for (var attack : attacksOnCooldown){
            tag.putInt("attack" + i, attack.first);
            tag.putInt("attackCooldown" + i, attack.second);
            i++;
        }
    }

    @Override
    public void autoLoad(CompoundTag tag) {
        this.attacksOnCooldown.clear();
        int size = tag.getInt("cooldownsList");

        for (int i = 0; i < size; i++){
            int attack = tag.getInt("attack" + i);
            int attackCooldown = tag.getInt("attackCooldown" + i);
            this.attacksOnCooldown.add(new Pair<>(attack, attackCooldown));
        }

    }

    public static class Builder {

        private final RandomSource random;
        private final List<AttackDeciderUnit> attacks = new ArrayList<>();

        public Builder(RandomSource random){
            this.random = random;
        }

        public Builder addAttack(int attackId, int weight, int cooldown){
            this.attacks.add(new AttackDeciderUnit(attackId, weight, cooldown));
            return this;
        }

        public AttackDecider build(){
            return new AttackDecider(this.random, this.attacks.toArray(AttackDeciderUnit[]::new));
        }

    }

    public static class AttackDeciderUnit implements WeightedEntry {

        private final int attackId;
        private final int weight;
        private final int cooldown;

        public AttackDeciderUnit(int attackId, int weight, int cooldown){
            this.attackId = attackId;
            this.weight = weight;
            this.cooldown = cooldown;
        }

        @Override
        public Weight getWeight() {
            return Weight.of(this.weight);
        }

    }

}
