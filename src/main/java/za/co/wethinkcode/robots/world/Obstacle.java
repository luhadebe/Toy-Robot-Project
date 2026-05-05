package za.co.wethinkcode.robots.world;

import za.co.wethinkcode.robots.server.Position;
import za.co.wethinkcode.robots.world.World;

public class Obstacle {
    public enum Type { MOUNTAIN, LAKE, PIT }

    private final Type type;
    private final int x1; // Top-left X
    private final int y1; // Top-left Y
    private final int x2; // Bottom-right X
    private final int y2; // Bottom-right Y

    public Obstacle(Type type, int x1, int y1, int x2, int y2) {
        this.type = type;
        this.x1 = Math.min(x1, x2);
        this.y1 = Math.min(y1, y2);
        this.x2 = Math.max(x1, x2);
        this.y2 = Math.max(y1, y2);
    }

    public boolean blocksPosition(Position pos) {
        int x = pos.getX();
        int y = pos.getY();
        return x >= x1 && x <= x2 && y >= y1 && y <= y2;
    }

    public boolean blocksVision() {
        return type == Type.MOUNTAIN;
    }

    public boolean isDeadly() {
        return type == Type.PIT;
    }



    public Type getType() {
        return type;
    }

    public int getX1() { return x1; }
    public int getY1() { return y1; }
    public int getX2() { return x2; }
    public int getY2() { return y2; }

    @Override
    public String toString() {
        return String.format("%s[%d,%d]-[%d,%d]", type, x1, y1, x2, y2);
    }
}