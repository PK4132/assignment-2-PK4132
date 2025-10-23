package builder.world;

import engine.game.HasPosition;

/**
 * The SpawnerDetails interface represents the details of a spawner in the game.
 */
public interface SpawnerDetails extends HasPosition {

    /**
     * Getter method for the x coordinate of the spawner.
     * @return - the horizontal position of the spawner
     */
    public int getX();

    /**
     * Getter method for the y coordinate of the spawner.
     * @return - the vertical position of the spawner
     */
    public int getY();

    /**
     * Setter method for the x coordinate of the spawner.
     * @param x - the new horizontal position of the spawner
     */
    public void setX(int x);

    /**
     * Setter method for the y coordinate of the spawner.
     * @param y - the new vertical position of the spawner
     */
    public void setY(int y);

    /**
     * Getter method for the duration between spawns.
     * @return - the integer for the duration between spawns
     */
    public int getDuration();
}
