package org.game.scene;

import java.util.Hashtable;
import java.util.Iterator;
import java.util.Vector;

import org.game.AABB;
import org.game.BlendState;
import org.game.CullState;
import org.game.DepthState;
import org.game.Log;
import org.game.Mat4;
import org.game.TriangleSelector;
import org.game.Vec3;
import org.game.Vec4;

public class SceneNode implements TriangleSelector, Iterable<SceneNode> {
    
    public String name = "";
    public String value = "";
    public final Hashtable<String, Object> data = new Hashtable<>();
    public boolean visible = true;
    public boolean lightingEnabled = true;
    public boolean isLight = false;
    public float lightRadius = 200;
    public final Vec3 position = new Vec3();
    public final Vec3 r = new Vec3(1, 0, 0);
    public final Vec3 u = new Vec3(0, 1, 0);
    public final Vec3 f = new Vec3(0, 0, 1);
    public final Vec3 scale = new Vec3(1, 1, 1);
    public final Vec3 absolutePosition = new Vec3();
    public final Mat4 model = new Mat4();
    public final Mat4 modelIT = new Mat4();
    public final AABB bounds = new AABB();
    public final Vec4 lightColor = new Vec4(1, 1, 1, 1);
    public final Vec4 ambientColor = new Vec4(0.2f, 0.2f, 0.2f, 1);
    public final Vec4 diffuseColor = new Vec4(1, 1, 1, 1);
    public DepthState depthState = DepthState.READWRITE;
    public BlendState blendState = BlendState.OPAQUE;
    public CullState cullState = CullState.BACK;
    public boolean warpEnabled = false;
    public boolean warpY = true;
    public float warpSpeed = 1;
    public float warpAmplitude = 8;
    public float warpFrequency = 0.05f;
    public int zOrder = 0;
    public Renderable renderable = null;

    private SceneNode parent = null;
    private Vector<SceneNode> children = new Vector<>();
    private Mat4 m = new Mat4();
    private int index = -1;

    public int getIndex() {
        return index;
    }

    public SceneNode getParent() {
        return parent;
    }

    public SceneNode getRoot() {
        SceneNode root = this;

        while(root.parent != null) {
            root = root.parent;
        }
        return root; 
    }

    public int getChildCount() {
        return children.size();
    }

    public SceneNode getChild(int i) {
        return children.get(i);
    }

    public void addChild(SceneNode child) {
        child.detachFromParent();
        child.parent = this;
        child.index = children.size();
        children.add(child);
    }

    public void detachFromParent() {
        if(parent != null) {
            parent.children.remove(this);
            parent = null;
            index = -1;
        }
    }

    public void detachAllChildren() {
        while(getChildCount() != 0) {
            getChild(0).detachFromParent();
        }
    }

    public void update(Scene scene) throws Exception {
        if(renderable != null) {
            renderable.update(scene, this);
        }
        for(SceneNode child : this) {
            child.update(scene);
        }
    }

    public void rotate(int axis, float degrees) {
        if(axis == 0) { 
            m.identity().rotate((float)Math.toRadians(degrees), r.x, r.y, r.z);
            u.mulDirection(m).normalize();
            f.mulDirection(m).normalize();
        } else if(axis == 1) {
            m.identity().rotate((float)Math.toRadians(degrees), u.x, u.y, u.z);
            r.mulDirection(m).normalize();
            f.mulDirection(m).normalize();
        } else {
            m.identity().rotate((float)Math.toRadians(degrees), f.x, f.y, f.z);
            r.mulDirection(m).normalize();
            u.mulDirection(m).normalize();
        }
    }

    public void calcBoundsAndTransform() {
        try {
            model
                .identity()
                .translate(position)
                .mul(
                    r.x, r.y, r.z, 0,
                    u.x, u.y, u.z, 0,
                    f.x, f.y, f.z, 0,
                    0, 0, 0, 1
                )
                .scale(scale);            
            if(parent != null) {
                parent.model.mul(model, model);
            }
            model.invert(modelIT).transpose();
            absolutePosition.zero().mulPosition(model);
            bounds.clear();
            if(renderable != null) {
                renderable.calcBounds(bounds);
            }
            if(!bounds.isEmpty()) {
                bounds.transform(model);
            }
            if(isLight) {
                bounds.union(
                    absolutePosition.x - lightRadius, 
                    absolutePosition.y - lightRadius, 
                    absolutePosition.z - lightRadius
                );
                bounds.union(
                    absolutePosition.x + lightRadius, 
                    absolutePosition.y + lightRadius, 
                    absolutePosition.z + lightRadius
                );
            }
            for(SceneNode child : this) {
                child.calcBoundsAndTransform();

                bounds.union(child.bounds);
            }
        } catch(Exception ex) {
            Log.getInstance().put(0, ex);
        }
    }

    @Override
    public void select(AABB bounds, Visitor visitor) {
        try {
            if(renderable != null) {
                renderable.select(bounds, this, visitor);
            }
        } catch(Exception ex) {
            Log.getInstance().put(0, ex);
        }
    }

    @Override
    public Iterator<SceneNode> iterator() {
        return children.iterator();
    }
}
