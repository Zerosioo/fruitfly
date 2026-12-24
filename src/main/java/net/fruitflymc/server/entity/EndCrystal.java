package net.fruitflymc.server.entity;

/**
 * End Crystal entity that explodes when damaged.
 */
public class EndCrystal extends LivingEntity {

    private boolean showBase = true;

    public EndCrystal() {
        super(EntityType.ENDER_CRYSTAL);
        this.noGravity = true;
        setMaxHealth(1.0f);
        setHealth(1.0f);
    }

    public boolean isShowBase() {
        return showBase;
    }

    public void setShowBase(boolean showBase) {
        this.showBase = showBase;
    }

    @Override
    protected void onDeath(@org.jetbrains.annotations.NotNull DamageType cause) {
        super.onDeath(cause);
        if (instance != null) {
            instance.explode(position, 6.0f, true, true);
        }
        remove();
    }
}
