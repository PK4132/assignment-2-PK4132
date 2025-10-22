package builder.entities.npc;

/**
 * This is an interface for the NPCs that are able to change direction.
 */
public interface Directable {

    /**
     * Getter method for direction.
     * @return a direction integer
     */
    public int getDirection();

    /**
     * Setter method for direction
     * @param direction - integer for the new direction
     */
    public void setDirection(int direction);

    /**
     * Moves the NPC based on its speed and direction.
     */
    public void move();
}
