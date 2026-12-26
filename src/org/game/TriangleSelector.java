package org.game;

public interface TriangleSelector {
    
    public static interface Visitor {
        public void visit(Triangle triangle);
    }

    public void select(AABB bounds, Visitor visitor);
}
