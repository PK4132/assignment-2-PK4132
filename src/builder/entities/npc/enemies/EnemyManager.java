package builder.entities.npc.enemies;

import builder.GameState;
import builder.Tickable;
import builder.entities.Interactable;
import builder.entities.npc.spawners.Spawner;
import builder.player.Player;
import builder.ui.RenderableGroup;

import engine.EngineState;
import engine.game.HasPosition;
import engine.renderer.Dimensions;
import engine.renderer.Renderable;

import java.util.ArrayList;
import java.util.List;

public class EnemyManager implements Tickable, Interactable, RenderableGroup {

    private final ArrayList<Spawner> spawners = new ArrayList<>();
    private final ArrayList<Enemy> enemyBirds = new ArrayList<>();
    private int spawnX;
    private int spawnY;

    public EnemyManager(Dimensions dimensions) {}

    public ArrayList<Spawner> getSpawners() {
        return spawners;
    }

    public ArrayList<Enemy> getEnemyBirds() {
        return enemyBirds;
    }


    public int getSpawnX() {
        return spawnX;
    }

    public int getSpawnY() {
        return spawnY;
    }

    public void setSpawnX(int spawnX) {
        this.spawnX = spawnX;
    }

    public void setSpawnY(int spawnY) {
        this.spawnY = spawnY;
    }

    public void cleanup() {
        for (int i = this.enemyBirds.size() - 1; i >= 0; i -= 1) {
            if (this.enemyBirds.get(i).isMarkedForRemoval()) {
                this.enemyBirds.remove(i);
            }
        }
    }

    /**
     * @param spawner
     */
    public void add(Spawner spawner) {
        this.spawners.add(spawner);
    }

    public Magpie mkM(Player player) {
        final Magpie magpie = new Magpie(this.spawnX, this.spawnY, player);
        this.enemyBirds.add(magpie);
        return magpie;
    }

    public Pigeon mkP(HasPosition hasPosition) {
        final Pigeon pigeon = new Pigeon(this.spawnX, this.spawnX, hasPosition);
        this.enemyBirds.add(pigeon);
        return pigeon;
    }

    public Eagle mkE(Player player) {
        final Eagle eagle = new Eagle(this.spawnX, this.spawnY, player);
        return eagle;
    }

    @Override
    public void tick(EngineState state, GameState game) {
        this.cleanup();
        for (Spawner spawner : this.spawners) {
            spawner.tick(state, game);
        }
        for (Enemy bird : enemyBirds) {
            if (bird instanceof Magpie temp) {
                temp.tick(state, game);
            }
            if (bird instanceof Eagle temp) {
                temp.tick(state, game);
            }
            if (bird instanceof Pigeon temp) {
                temp.tick(state, game);
            }
        }
    }

    /**
     * Get all {@link Magpie}s positions from the enemy manager.
     *
     * @return all {@link Magpie}s positions from the enemy manager.
     */
    public ArrayList<Magpie> getMagpies() {
        final ArrayList<Magpie> magpies = new ArrayList<Magpie>();
        for (Enemy bird : enemyBirds) {
            if (bird instanceof Magpie temp) {
                magpies.add(temp);
            }
        }
        return magpies;
    }

    public ArrayList<Enemy> getALl() {
        return this.enemyBirds;
    }

    /**
     * @param state The state of the engine, including the mouse, keyboard information and
     *     dimension. Useful for processing keyboard presses or mouse movement.
     * @param game The state of the game, including the player and world. Can be used to query or
     *     update the game state.
     */
    @Override
    public void interact(EngineState state, GameState game) {
        /* @todo cleanup */
    }

    @Override
    public List<Renderable> render() {
        return new ArrayList<>(this.enemyBirds);
    }
}
