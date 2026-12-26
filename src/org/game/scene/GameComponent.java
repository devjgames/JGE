package org.game.scene;

import org.game.SpriteRenderer;

public abstract class GameComponent {
    
    public abstract void init(GameSystem gs, SceneNode node) throws Exception;

    public void update(GameSystem gs, SceneNode node) throws Exception {
    }

    public void renderSprites(GameSystem gs, SceneNode node, int x, int y, SpriteRenderer renderer) throws Exception {
    }

    public void parseValue(GameSystem gs, SceneNode node) throws Exception {
    }

    public String loadFile(GameSystem gs, SceneNode node) throws Exception {
        return null;
    }

    public void handleMessage(GameSystem gs, SceneNode node, SceneNode src) throws Exception {
    }

    @Override
    public String toString() {
        return getClass().getSimpleName();
    }
}
