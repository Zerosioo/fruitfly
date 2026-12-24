package net.fruitflymc.server.entity;

import org.jetbrains.annotations.NotNull;

/**
 * Experience orb entity.
 */
public class ExperienceOrb extends Entity {

    private int experience;
    private int pickupDelayTicks = 10;

    public ExperienceOrb(int experience) {
        super(EntityType.XP_ORB);
        this.experience = Math.max(1, experience);
        this.onGround = false;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = Math.max(1, experience);
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (removed || instance == null) return;
        if (pickupDelayTicks > 0) {
            pickupDelayTicks--;
            return;
        }
        if (aliveTicks >= 6000) {
            remove();
            return;
        }
        for (Player player : instance.getPlayers()) {
            if (player.isDead() || player.getGameMode() == GameMode.SPECTATOR) continue;
            if (player.getPosition().distanceSquared(position) <= 2.25) {
                player.addExperience(experience);
                remove();
                return;
            }
        }
    }
}
