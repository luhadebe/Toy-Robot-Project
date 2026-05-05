package za.co.wethinkcode.robots.server;

import za.co.wethinkcode.robots.robotworlds.Direction.Direction;

import java.util.Objects;

public class Position {
    private final int x, y;

    public Position(int x, int y) {
        this.x = x;
        this.y = y;
    }
    public Position move(Direction direction, int steps) {
        int newX = this.x + direction.getDeltaX() * steps;
        int newY = this.y + direction.getDeltaY() * steps;
        return new Position(newX, newY);
    }

    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }

    public Position translate(int deltaX, int deltaY) {
        return new Position(this.x + deltaX, this.y + deltaY);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Position position = (Position) o;
        return x == position.x && y == position.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

}

