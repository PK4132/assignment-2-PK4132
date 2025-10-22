package builder.entities.npc;

import engine.timing.FixedTimer;

/**
 * Indicates the entity or other object that is implementing is set to expire over a specific set of
 * time.
 */
public interface Expirable {
    /**
     * Setter method for lifespan
     * @param lifespan - the new lifespan of the entity or object
     */
    public void setLifespan(FixedTimer lifespan);

    /**
     * Getter method for lifespan
     * @return a FixedTimer which is the lifespan of the entity or object
     */
    public FixedTimer getLifespan();
}
