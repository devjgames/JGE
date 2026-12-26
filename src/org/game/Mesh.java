package org.game;

import java.util.Vector;

public class Mesh extends TaggedResource {
    
    public final AABB bounds = new AABB();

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
