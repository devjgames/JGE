package org.game.scene;

import org.game.AABB;
import org.game.BasicRenderer;
import org.game.TriangleSelector.Visitor;

public interface Renderable {

    public void calcBounds(AABB bounds) throws Exception;

    public void update(Scene scene, SceneNode node) throws Exception;

    public void render(Scene scene, SceneNode node, BasicRenderer renderer) throws Exception;

    public void select(AABB bounds, SceneNode node, Visitor visitor) throws Exception;
}
