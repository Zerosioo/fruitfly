package net.fruitflymc.server.entity;

import java.time.Duration;

/**
 * Primed TNT entity with fuse countdown and explosion trigger
 *.
 */
public class PrimedTnt extends Entity {

    private int fuseTicks;
    private float power = 4.0f;

    public PrimedTnt() {
        this(Duration.ofSeconds(4));
    }

    public PrimedTnt(Duration fuse) {
        super(EntityType.TNT);
        this.fuseTicks = (int) Math.max(0, fuse.toMillis() / 50L);
        this.onGround = false;
    }

    public int getFuseTicks() {
        return fuseTicks;
    }

    public void setFuseTicks(int fuseTicks) {
        this.fuseTicks = Math.max(0, fuseTicks);
    }

    public float getPower() {
        return power;
    }

    public void setPower(float power) {
        this.power = power;
    }

    @Override
    public void tick(long time) {
        super.tick(time);
        if (removed || instance == null) return;
        fuseTicks--;
        if (fuseTicks <= 0) {
            remove();
            instance.explode(position, power);
        }
    }
}
