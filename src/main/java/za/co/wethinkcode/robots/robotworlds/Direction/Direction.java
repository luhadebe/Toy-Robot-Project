package za.co.wethinkcode.robots.robotworlds.Direction;

public enum Direction {
    NORTH, EAST,SOUTH, WEST;


    public Direction left() {
        switch (this) {
            case NORTH: return WEST;
            case WEST: return SOUTH;
            case SOUTH: return EAST;
            case EAST: return NORTH;
            default: return NORTH; // fallback
        }
    }
    public Direction right() {
        switch (this) {
            case NORTH: return EAST;
            case EAST: return SOUTH;
            case SOUTH: return WEST;
            case WEST: return NORTH;
            default: return NORTH;
        }
    }
    public int getDeltaX() {
        switch (this) {
            case EAST: return 1;
            case WEST: return -1;
            default: return 0;
        }
    }

    public int getDeltaY() {
        switch (this) {
            case NORTH: return 1;
            case SOUTH: return -1;
            default: return 0;
        }
    }
    @Override
    public String toString() {
        return this.name().toLowerCase();
    }
}

