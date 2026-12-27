package org.game;

import java.io.File;

public class SpriteFont extends Resource {
    
    private Texture texture = null;
    private int columns = 0;
    private int charW = 0;
    private int charH = 0;
    private int whiteX = 0;
    private int whiteY = 0;

    public SpriteFont(File file) throws Exception {
        String[] lines = new String(IOHelper.readAllBytes(file)).split("\\n+");

        for(String line : lines) {
            String tLine = line.trim();

            if(tLine.startsWith("texture ")) {
                texture = Game.getInstance().getResources().load(new File(tLine.substring(7).trim()));
            } else if(tLine.startsWith("columns ")) {
                columns = Integer.parseInt(tLine.substring(7).trim());
            } else if(tLine.startsWith("charW ")) {
                charW = Integer.parseInt(tLine.substring(5).trim());
            } else if(tLine.startsWith("charH ")) {
                charH = Integer.parseInt(tLine.substring(5).trim());
            } else if(tLine.startsWith("whiteX ")) {
                whiteX = Integer.parseInt(tLine.substring(6).trim());
            } else if(tLine.startsWith("whiteY ")) {
                whiteY = Integer.parseInt(tLine.substring(6).trim());
            }
        }
    }

    public Texture getTexture() {
        return texture;
    }

    public int getColumns() {
        return columns;
    }

    public int getCharW() {
        return charW;
    }

    public int getCharH() {
        return charH;
    }

    public int getWhiteX() {
        return whiteX;
    }

    public int getWhiteY() {
        return whiteY;
    }

    @Override
    public void destroy() {
        super.destroy();
    }
}
