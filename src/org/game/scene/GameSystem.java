package org.game.scene;

import java.io.File;
import java.util.Hashtable;
import java.util.Vector;

import org.game.AABB;
import org.game.BasicRenderer;
import org.game.BlendState;
import org.game.CameraHelper;
import org.game.CullState;
import org.game.DepthState;
import org.game.GFX;
import org.game.Game;
import org.game.IOHelper;
import org.game.Intersection;
import org.game.Keys;
import org.game.Log;
import org.game.SpriteRenderer;
import org.game.Texture;
import org.game.UI;
import org.game.UIColors;
import org.game.Vec3;

public class GameSystem {

    public static interface ImagePostProcess {
    
        public Texture process(Texture texture);
    }

    private static final int ZOOM = 0;
    private static final int ROT = 1;
    private static final int PANXZ = 2;
    private static final int PANY = 3;
    private static final int SEL = 4;
    private static final int MOVXZ = 5;
    private static final int MOVY = 6;
    private static final int RX = 7;
    private static final int RY = 8;
    private static final int RZ = 9;
    
    private Scene scene;
    private Hashtable<String, GameComponent> factories = new Hashtable<>();
    private Vector<Object> components = new Vector<>();
    private Vector<GameComponent> nodeComponents = new Vector<>();
    private Vector<Object> scenes = new Vector<>();
    private int selectedScene = 0;
    private int sceneIndex = 0;
    private int selectedComponent = 0;
    private int componentIndex = 0;
    private SpriteRenderer spriteRenderer;
    private SceneRenderer renderer;
    private Game game;
    private boolean inDesign;
    private UI ui = null;
    private boolean quit = false;
    private boolean down = false;
    private boolean captured = false;
    private int snapX = 1;
    private int snapY = 1;
    private int snapZ = 1;
    private int mode = 0;
    private String[] modes = new String[] {
        "ZM", "RT", "PXZ", "PY", "SEL", "MXZ", "MY", "RX", "RY", "RZ"
    };
    private int sel = -1;
    private boolean editable;
    private AABB bounds = new AABB();
    private boolean hit = false;
    private boolean updateValue = true;
    private boolean updateSnap = true;
    private ImagePostProcess process = null;
    private int listColumns;

    public GameSystem(Game game, int listColumns, String playScene, GameComponent ... components) throws Exception {
        this.listColumns = listColumns;
        this.game = game;

        for(GameComponent component : components) {
            factories.put(component.toString(), component);
            this.components.add(component);
        }

        File[] files = game.getResources().getRoot().listFiles();

        if(files != null) {
            for(File file : files) {
                String extension = file.getName();
                int i = extension.lastIndexOf(".");

                if(i > 0) {
                    extension = extension.substring(i);

                    if(extension.equals(".scene")) {
                        scenes.add(file.getName());
                    }
                }
            }
        }
        scenes.sort((a, b) -> ((String)a).compareTo((String)b));

        inDesign = editable = playScene == null;

        if(playScene != null) {
            GameState.data.clear();
            load(new File(game.getResources().getRoot(), playScene));
        } else {
            load(new File(game.getResources().getRoot(), (String)scenes.get(0)));
        }
    }
    public BasicRenderer getRenderer() {
        return renderer.getRenderer();
    }

    public ImagePostProcess getPostProcess() {
        return process;
    }

    public void setPostProcess(ImagePostProcess process) {
        this.process = process;
    }

    public Scene getScene() {
        return scene;
    }

    public boolean inDesign() {
        return inDesign;
    }

    public void sendMessage(int i, SceneNode src) throws Exception {
        nodeComponents.get(i).handleMessage(this, scene.root.getChild(i), src);
    }

    public void run() throws Exception {
        game.resetTimer();

        while(game.beginFrame()) {
            update();
            game.endFrame();
            if(quit) {
                break;
            }
        }
    }

    private void update() throws Exception {
        int s = game.getScale();
        int x = ui.x() * s;
        int y = ui.y() * s;
        int w = game.getFrameWidth() - (x + s * 10);
        int h = game.getFrameHeight()  - (y + s * 10);

        if(!inDesign) {
            x = 0;
            y = 0;
            w = game.getFrameWidth();
            h = game.getFrameHeight();
        }

        for(int i = 0; i != nodeComponents.size(); i++) {
            SceneNode node = scene.root.getChild(i);
            GameComponent component = nodeComponents.get(i);

            component.update(this, node);
        }
        renderer.render(scene, w, h);

        Texture texture = renderer.getRenderer().getRenderTarget().getTexture(0);

        if(process != null) {
            texture = process.process(texture);
        }

        boolean play = false;
        String text = "";
        boolean skip = false;
        String loadScene = null;

        GFX.clear(UIColors.BACKGROUND);
        GFX.setDepthState(DepthState.NONE);
        GFX.setBlendState(BlendState.ALPHA);
        GFX.setCullState(CullState.NONE);
        spriteRenderer.setProjection(game.getFrameWidth(), game.getFrameHeight());
        spriteRenderer.begin(texture);
        spriteRenderer.push(
            0, 0, texture.width, texture.height,
            x, y, w, h, 1, 1, 1, 1, 1, 1, 1, 1, true
        );
        spriteRenderer.end();
        if(inDesign) {
            ui.begin();
            ui.moveTo(10, 10);
            if(ui.button("quit.button", "Quit", false, 0)) {
                quit = true;
            }
            if(ui.button("save.button", "Save", false, 5)) {
                save(new File(game.getResources().getRoot(), scene.name));
            }
            if(ui.button("play.button", "Play", false, 5)) {
                GameState.data.clear();
                play = true;
            }
            for(int i = 0; i != modes.length; i++) {
                if(ui.button(modes[i] + ".mode.button", modes[i], i == mode, (i == 0) ? 20 : 5)) {
                    mode = i;
                }
            }
            if(ui.button("swap.one.button", "Swap1", game.isSwapOne(), 20)) {
                game.toggleSwapInterval();
            }
            if(sel != -1) {
                ui.label("sel.label", nodeComponents.get(sel).toString(), 50, 20);
            }
            ui.addRow(10);
            int index = ui.list("scene.list", scenes, 4, listColumns, selectedScene, 0);
            if(index != sceneIndex) {
                sceneIndex = index;
                if(index != -1) {
                    loadScene = (String)scenes.get(sceneIndex);
                }
            }
            ui.addRow(5);
            componentIndex = ui.list("component.list", components, 5, listColumns, selectedComponent, 0);
            ui.addRow(5);
            if(ui.button("init.camera.button", "IC",false, 0)) {
                scene.eye.set(100, 100, 100);
                scene.target.zero();
                scene.up.set(0, 1, 0);
            }
            if(sel != -1) {
                SceneNode node = scene.root.getChild(sel);
                Vec3 d = (Vec3)scene.eye.sub(scene.target, new Vec3());

                if(ui.button("target.to.button", "T2", false,5)) {
                    scene.target.set(node.position).add(d, scene.eye);
                }
                if(ui.button("to.target.button", "2T", false, 5)) {
                    node.position.set(scene.target);
                }
                if(ui.button("zero.position.button", "ZP", false, 5)) {
                    node.position.zero();
                }
                skip = addDelUI();
                ui.addRow(5);
                if(ui.button("zero.rot.button", "ZR", false, 0)) {
                    node.r.set(1, 0, 0);
                    node.u.set(0, 1, 0);
                    node.f.set(0, 0, 1);
                }
                if(ui.button("rx.button", "RX", false, 5)) {
                    node.rotate(0, 45);
                }
                if(ui.button("ry.button", "RY", false, 5)) {
                    node.rotate(1, 45);
                }
                if(ui.button("rz.button", "RZ", false, 5)) {
                    node.rotate(2, 45);
                }
                ui.addRow(5);
                ui.label("value.label", "Value", 20, 0);
                ui.addRow(5);
                text = ui.text("value.text", node.value, 20, updateValue, 0);
                if(text != null) {
                    node.value = text.trim();
                    nodeComponents.get(sel).parseValue(this, node);
                }
            } else {
                skip = addDelUI();
            }
            ui.addRow(5);
            ui.label("snap.label", "Snap", 20, 0);
            ui.addRow(5);
            text = ui.text("snap.text", snapX + " " + snapY + " " + snapZ, 20, updateSnap, 0);
            if(text != null) {
                try {
                    String[] tokens = text.trim().split("\\s+");

                    if(tokens.length >= 3) {
                        int s1 = Integer.parseInt(tokens[0]);
                        int s2 = Integer.parseInt(tokens[1]);
                        int s3 = Integer.parseInt(tokens[2]);
                        
                        s1 = Math.max(1, s1);
                        s2 = Math.max(1, s2);
                        s3 = Math.max(1, s3);

                        snapX = s1;
                        snapY = s2;
                        snapZ = s3;
                    }
                } catch(NumberFormatException ex) {
                }
            }
            ui.moveRightOf("scene.list", 10);
            ui.end(game);

            selectedComponent = -2;
            selectedScene = -2;
            updateSnap = false;
            if(!skip) {
                updateValue = false;
            }
        }

        if(play) {
            inDesign = false;
            load(new File(game.getResources().getRoot(), (String)scenes.get(sceneIndex)));
        } else if(loadScene != null) {
            load(new File(game.getResources().getRoot(), loadScene));
        }

        String load = null;

        for(int i = 0; i != nodeComponents.size(); i++) {
            SceneNode node = scene.root.getChild(i);
            GameComponent component = nodeComponents.get(i);

            component.renderSprites(this, node, x, y, spriteRenderer);

            if(!inDesign) {
                if((load = component.loadFile(this, node)) != null) {
                    break;
                }
            }
        }

        if(!inDesign) {
            if(load != null) {
                load(new File(game.getResources().getRoot(), load));
            } else if(game.isKeyDown(Keys.KEY_ESCAPE)) {
                if(editable) {
                    game.setMouseGrabbed(false);

                    inDesign = true;

                    String name = (String)scenes.get(sceneIndex);

                    load(new File(game.getResources().getRoot(), name));
                } else {
                    quit = true;
                }
            }
            return;
        }

        if(game.isMouseButtonDown(0)) {
            int mx = game.getMouseX() * s - x;
            int my = game.getMouseY() * s - y;

            if(!down) {
                captured = mx >= 0 && mx < w && my >= 0 && my < h;
            }
            if(captured) {
                if(mode == ZOOM) {
                    CameraHelper.zoom(scene.eye, scene.target, -game.getDeltaY());
                } else if(mode == ROT) {
                    CameraHelper.rotateAroundTarget(scene.eye, scene.target, scene.up, game.getDeltaX() * 0.025f, -game.getDeltaY() * 0.025f);
                } else if(mode == PANXZ) {
                    CameraHelper.move(scene.target, scene.eye, scene.target, game.getDeltaX(), -game.getDeltaY());
                } else if(mode == PANY) {
                    CameraHelper.move(scene.target, scene.eye, scene.target, -game.getDeltaY());
                } else if(mode == SEL) {
                    if(!down) {
                        int px = mx;
                        int py = h - my - 1;
                        Vec3 o = CameraHelper.unproject(px, py, 0, 0, 0, w, h, scene.projection, scene.view, new Vec3());
                        Vec3 d = CameraHelper.unproject(px, py, 1, 0, 0, w, h, scene.projection, scene.view, new Vec3());
                        float[] time = new float[] { Float.MAX_VALUE };

                        d.sub(o).normalize();
                        bounds.clear();

                        sel = -1;
                        for(int i = 0; i != scene.root.getChildCount(); i++) {
                            hit = false;
                            select(scene.root.getChild(i), o, d, time);
                            if(hit) {
                                sel = i;
                            }
                        }
                        if(sel != -1) {
                            updateValue = true;
                        }
                    }
                } else if(sel != -1) {
                    SceneNode node = scene.root.getChild(sel);

                    if(mode == MOVXZ) {
                        CameraHelper.move(node.position, scene.eye, scene.target, -game.getDeltaX(), game.getDeltaY());
                    } else if(mode == MOVY) {
                        CameraHelper.move(node.position, scene.eye, scene.target, game.getDeltaY());
                    } else if(mode == RX) {
                        node.rotate(0, game.getDeltaX());
                    } else if(mode == RY) {
                        node.rotate(1, game.getDeltaX());
                    } else if(mode == RZ) {
                        node.rotate(2, game.getDeltaX());
                    }
                }
            }
            down = true;
        } else {
            if(down) {
                if((mode == MOVXZ || mode == MOVY) && sel != -1) {
                    SceneNode node = scene.root.getChild(sel);

                    node.position.x = Math.round(node.position.x / snapX) * snapX;
                    node.position.y = Math.round(node.position.y / snapY) * snapY;
                    node.position.z = Math.round(node.position.z / snapZ) * snapZ;
                } else if(mode == PANXZ || mode == PANY) {
                    Vec3 d = (Vec3)scene.eye.sub(scene.target, new Vec3());

                    scene.target.x = Math.round(scene.target.x / snapX) * snapX;
                    scene.target.y = Math.round(scene.target.y / snapY) * snapY;
                    scene.target.z = Math.round(scene.target.z / snapZ) * snapZ;
                    scene.target.add(d, scene.eye);
                }
            }
            down = false;
            captured = false;
        }
    }

    private boolean addDelUI() throws Exception {
        boolean skip = false;

        if(componentIndex != -1) {
            if(ui.button("add.component.button", "+", false, 5)) {
                SceneNode node = new SceneNode();
                GameComponent component = (GameComponent)components.get(componentIndex);

                sel = scene.root.getChildCount();
                node.position.set(scene.target);
                nodeComponents.add(component);
                component.init(this, node);
                scene.root.addChild(node);

                updateValue = true;
                skip = true;
            }
            if(sel != -1) {
                if(ui.button("del.component.button", "-", false, 5)) {
                    nodeComponents.remove(sel);
                    scene.root.getChild(sel).detachFromParent();
                    sel = -1;
                }
            }
        }
        return skip;
    }

    private void save(File sceneFile) throws Exception {
        String text = 
            "camera " + 
            scene.eye.x + " " + scene.eye.y + " " + scene.eye.z + " " +
            scene.target.x + " " + scene.target.y + " " + scene.target.z + " " +
            scene.up.x + " " + scene.up.y + " " + scene.up.z + "\n";

        for(int i = 0; i != scene.root.getChildCount(); i++) {
            SceneNode node = scene.root.getChild(i);
            GameComponent component = nodeComponents.get(i);

            text += component.toString() + " ";
            text += node.position.x + " " + node.position.y + " " + node.position.z + " ";
            text += node.r.x + " " + node.r.y + " " + node.r.z + " ";
            text += node.u.x + " " + node.u.y + " " + node.u.z + " ";
            text += node.f.x + " " + node.f.y + " " + node.f.z + " ";
            text += node.value + "\n";
        }
        IOHelper.writeAllBytes(text.getBytes(), sceneFile);
    }

    private void load(File sceneFile) throws Exception {
        game.getResources().clear();

        setPostProcess(null);

        scene = new Scene(sceneFile.getName());
        nodeComponents.clear();
        spriteRenderer = game.getResources().manage(new SpriteRenderer());
        renderer = game.getResources().manage(new SceneRenderer());
        if(ui == null) {
            ui = new UI(spriteRenderer);
        } else {
            ui.setSpriteRenderer(spriteRenderer);
        }
        sel = -1;

        selectedComponent = 0;
        selectedScene = sceneIndex;
        updateSnap = true;

        if(factories.isEmpty()) {
            selectedComponent = -1;
        }
        if(scenes.isEmpty()) {
            selectedScene = -1;
        }

        String[] lines = new String(IOHelper.readAllBytes(sceneFile)).split("\\n+");

        for(String line : lines) {
            String tLine = line.trim();

            if(!tLine.startsWith("#") && !tLine.isBlank()) {
                String[] tokens = tLine.split("\\s+");

                try {
                    if(tLine.startsWith("camera ")) {
                        if(tokens.length == 10) {
                            scene.eye.x = Float.parseFloat(tokens[1]);
                            scene.eye.y = Float.parseFloat(tokens[2]);
                            scene.eye.z = Float.parseFloat(tokens[3]);
                            scene.target.x = Float.parseFloat(tokens[4]);
                            scene.target.y = Float.parseFloat(tokens[5]);
                            scene.target.z = Float.parseFloat(tokens[6]);
                            scene.up.x = Float.parseFloat(tokens[7]);
                            scene.up.y = Float.parseFloat(tokens[8]);
                            scene.up.z = Float.parseFloat(tokens[9]);
                        }
                    } else if(tokens.length >= 13) {
                        SceneNode node = new SceneNode();
                        GameComponent component = factories.get(tokens[0]);

                        node.name = component.toString();
                        node.position.x = Float.parseFloat(tokens[1]);
                        node.position.y = Float.parseFloat(tokens[2]);
                        node.position.z = Float.parseFloat(tokens[3]);
                        node.r.x = Float.parseFloat(tokens[4]);
                        node.r.y = Float.parseFloat(tokens[5]);
                        node.r.z = Float.parseFloat(tokens[6]);
                        node.u.x = Float.parseFloat(tokens[7]);
                        node.u.y = Float.parseFloat(tokens[8]);
                        node.u.z = Float.parseFloat(tokens[9]);
                        node.f.x = Float.parseFloat(tokens[10]);
                        node.f.y = Float.parseFloat(tokens[11]);
                        node.f.z = Float.parseFloat(tokens[12]);
                        if(tokens.length > 13) {
                            node.value = tokens[13];
                            component.parseValue(this, node);
                        }
                        nodeComponents.add(component);
                        scene.root.addChild(node);
                        component.init(this, node);
                    }
                } catch(Exception ex) {
                    Log.getInstance().put(0, ex);
                }
            }
        }
    }

    private void select(SceneNode node, Vec3 o, Vec3 d, float[] time) throws Exception {
        if(node.renderable != null) {
            node.renderable.select(bounds, node, (t) -> {
                if(t.n.dot(d) < 0.1) {
                    float x = Intersection.intersectRayTriangle(o, d, t.p1, t.p2, t.p3, 0.0000001f);

                    if(x > 0.0000001f && x < time[0]) {
                        time[0] = x;
                        hit = true;
                    }
                }
            });
        }
        for(SceneNode child : node) {
            select(child, o, d, time);
        }
    }
}
