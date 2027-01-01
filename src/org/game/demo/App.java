package org.game.demo;

import org.game.Game;
import org.game.KeyFrameMesh;
import org.game.UIHelper;

import org.game.Game.VidMode;
import org.game.scene.GameSystem;

import org.game.ThreadHelper;

public class App {

    public static void main(String[] args) throws Exception {
        ThreadHelper.startOnFirstThread(args, "JGE.jar");

        VidMode mode = UIHelper.menu();

        if(UIHelper.quit()) {
            return ;
        }

        Game game = null;

        try {
            game = new Game(1000, 550, "JGE", true);

            game.getResources().setLoader((file, extension) -> {
                if(file.isDirectory()) {
                    return KeyFrameMesh.load(file);
                }
                return null;
            });
            
            if(mode != null) {
                game.setWindowMonitor(mode);
            }
            
            GameSystem gs = new GameSystem(game, 23, null,
                new Tile("coins.obj"),
                new Tile("corner.obj"),
                new Tile("door-way.obj"),
                new Tile("door-way-icon.obj"),
                new Tile("flats.obj"),
                new Tile("hall-corner.obj"),
                new Tile("hall-end.obj"),
                new Tile("hall-ramp.obj"),
                new Tile("hall-short.obj"),
                new Tile("hall-side.obj"),
                new Tile("side.obj"),
                new Torch(),
                new Axis(),
                new Orb(),
                new Player(),
                new Door(),
                new Portal(),
                new Start(),
                new Monster()
            );
            gs.run();
        } finally {
            if(game != null) {
                game.destroy();
            }
        }
    }
}