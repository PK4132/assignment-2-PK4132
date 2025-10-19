package builder.entities.npc.enemies;

import builder.GameState;
import builder.entities.npc.Npc;

import engine.EngineState;
import engine.art.sprites.SpriteGroup;
import engine.game.HasPosition;

public class Enemy extends Npc {
    public int spawnX;
    public int spawnY;
//    public Enemy(int x, int y) {
//        super(x, y);
//    }

    public Enemy(int x, int y) {
        super(x,y);
        this.spawnX = 0;
        this.spawnY = 0;
    }

    @Override
    public void tick(EngineState state, GameState game) {
        super.tick(state, game);
    }

    @Override
    public void interact(EngineState state, GameState game) {}

    public void attack(HasPosition trackedTarget, SpriteGroup art) {
        changeDirection(trackedTarget.getX(), trackedTarget.getY());
        changeSprite(trackedTarget.getY(),art);
    }
}
