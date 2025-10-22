package builder.entities.npc;

import builder.GameState;
import builder.Tickable;
import builder.entities.Interactable;
import builder.ui.RenderableGroup;

import engine.EngineState;
import engine.renderer.Renderable;

import java.util.ArrayList;
import java.util.List;

/**
 * This is the manager of all NPCs
 */
public class NpcManager implements Interactable, Tickable, RenderableGroup {
    private final ArrayList<Npc> npcs = new ArrayList<>();

    /**
     * This is the constructor of the NpcManager.
     */
    public NpcManager() {}

    //Same as enemy Manager
    /**
     * Checks through the list of NPCs to see if any are marked for removal. If they are
     * then the NPC is removed.
     */
    public void cleanup() {
        for (int i = this.npcs.size() - 1; i >= 0; i -= 1) {
            if (this.npcs.get(i).isMarkedForRemoval()) {
                this.npcs.remove(i);
            }
        }
    }

    /**
     * This adds an npc to the existing list held by the NPC manager.
     * @param npc npc to add to the manager for it to well manage/track.
     */
    public void addNpc(Npc npc) {
        this.npcs.add(npc);
    }


    /**
     * Getter method for the list of NPCs
     * @return a list of NPCs
     */
    public ArrayList<Npc> getNpcList() {
        return npcs;
    }

    @Override
    public void tick(EngineState state, GameState game) {
        this.cleanup();
        for (Npc npc : npcs) {
            npc.tick(state, game);
        }
    }

    @Override
    public void interact(EngineState state, GameState game) {
        for (Interactable interactable : this.getInteractables()) {
            interactable.interact(state, game);
        }
    }

    /**
     * Returns an ArrayList<Interactable> of interactable
     *
     * @return an ArrayList<Interactable> of interactable
     */
    private ArrayList<Interactable> getInteractables() {
        final ArrayList<Interactable> interactables = new ArrayList<>();
        for (Npc npc : npcs) {
            if (npc instanceof Interactable) {
                interactables.add(npc);
            }
        }
        return interactables;
    }

    @Override
    public List<Renderable> render() {
        return new ArrayList<>(this.npcs);
    }
}
