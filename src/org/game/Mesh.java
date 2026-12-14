package org.game;

import java.util.Vector;

public class Mesh extends TaggedResource implements TriangleSelector {
    
    public final AABB bounds = new AABB();
    public final Mat4 model = new Mat4();
    public final Mat4 modelIT = new Mat4();

    private final Vector<MeshPart> parts = new Vector<>();

    public Mesh() {
    }

    public int getPartCount() {
        return parts.size();
    }

    public MeshPart getPart(int i) {
        return parts.get(i);
    }

    public void addPart(MeshPart part) {
        parts.add(part);
    }

    public void calcBounds() throws Exception {
        bounds.clear();
        for(MeshPart part : parts) {
            part.calcBounds();
            bounds.union(part.bounds);
        }
        bounds.buffer(1, 1, 1);
    }

    @Override
    public void select(AABB bounds, Object userData, Visitor visitor) {
        if(this.bounds.touches(bounds)) {
            for(MeshPart part : parts) {
                part.select(bounds, userData, visitor);
            }
        }
    }

    @Override
    public void destroy() {
        for(MeshPart part : parts) {
            part.destroy();
        }
        parts.clear();

        super.destroy();
    }
}
