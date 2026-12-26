package org.game;

import java.io.File;
import java.util.Vector;

import org.game.Game.VidMode;

public class UIHelper {
    
    public static VidMode menu() throws Exception {
        Game game = null;
        boolean quit = true;
        VidMode mode = null;

        try {
            game = new Game(248, 250, "Menu", false);

            SpriteRenderer renderer = game.getResources().manage(new SpriteRenderer());
            Texture font = game.getResources().load(new File("sprites.png"));
            UI ui = new UI(renderer, font, 16, 10, 12, 14, 5);
            Vector<Object> modes = game.getPrimaryMonitorVideoModes();
            int selectedIndex = -1;
            int index = -1;

            while (game.beginFrame()) {
                GFX.clear(UIColors.BACKGROUND);
                GFX.setBlendState(BlendState.ALPHA);
                GFX.setDepthState(DepthState.NONE);
                GFX.setCullState(CullState.NONE);
                ui.begin();
                ui.moveTo(10, 10);
                index = ui.list("mode.list", modes, 6, 20, selectedIndex, 0);
                ui.addRow(5);
                if(ui.button("play.button", "Play", false, 0)) {
                    quit = false;
                    break;
                }
                ui.addRow(5);
                if(index != -1) {
                    ui.label("mode.label", modes.get(index).toString(), 20, 0);
                }
                ui.end(game);
                game.endFrame();

                selectedIndex = -2;
            }

            if(index != -1) {
                mode = (VidMode)modes.get(index);
            }

        } finally {
            if(game != null) {
                game.destroy();
            }
        }
        if(quit) {
            System.exit(0);
        }
        return mode;
    }
}
