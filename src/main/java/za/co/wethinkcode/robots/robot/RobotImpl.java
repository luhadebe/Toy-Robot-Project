package za.co.wethinkcode.robots.robot;
import za.co.wethinkcode.robots.robotworlds.Direction.Direction;
import za.co.wethinkcode.robots.server.Position;
import za.co.wethinkcode.robots.world.World;

import java.nio.file.FileStore;

public class RobotImpl {
    private final String name;
    private Position position;
    private Direction direction;
    private int shields;
    private int shots;
    private final int maxShields;
    private final int maxShots;
    private final int reloadTime;
    private final int repairTime;
    private long operationStartTime;
    private String operation;

    public RobotImpl(String name, Position startPosition,
                     int maxShields, int maxShots,
                     int reloadTime, int repairTime) {
        this.name = name;
        this.position = startPosition;
        this.direction = Direction.NORTH;
        this.maxShields = maxShields;
        this.shields = maxShields;
        this.maxShots = maxShots;
        this.shots = maxShots;
        this.reloadTime = reloadTime;
        this.repairTime = repairTime;
        this.operation = "NORMAL";
    }

    // Status management
    public String getStatus() {
        if (shields <= 0) return "DEAD";
        if (operation.equals("RELOAD") && isOperationComplete()) return "NORMAL";
        if (operation.equals("REPAIR") && isOperationComplete()) return "NORMAL";
        return operation;
    }

    private boolean isOperationComplete() {
        long elapsed = System.currentTimeMillis() - operationStartTime;
        return elapsed >= getOperationDuration() * 1000L;
    }

    private int getOperationDuration() {
        return operation.equals("RELOAD") ? reloadTime :
                operation.equals("REPAIR") ? repairTime : 0;
    }

    // Operation control
    public void startRepair() {
        if (!operation.equals("NORMAL")) return;
        operation = "REPAIR";
        operationStartTime = System.currentTimeMillis();
        new Thread(() -> {
            try {
                Thread.sleep(repairTime * 1000L);
                shields = maxShields;
                operation = "NORMAL";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    public void startReload() {
        if (!operation.equals("NORMAL")) return;
        operation = "RELOAD";
        operationStartTime = System.currentTimeMillis();
        new Thread(() -> {
            try {
                Thread.sleep(reloadTime * 1000L);
                shots = maxShots;
                operation = "NORMAL";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    // Getters and basic operations
    public String getName() { return name; }
    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }
    public Direction getDirection() { return direction; }
    public void setDirection(Direction direction) { this.direction = direction; }
    public int getShields() { return shields; }
    public int getShots() { return shots; }
    public int getReloadTime() { return reloadTime; }
    public int getRepairTime() { return repairTime; }

    public void turnLeft() { direction = direction.left(); }
    public void turnRight() { direction = direction.right(); }

    public void reduceShield(int damage) {
        shields = Math.max(0, shields - damage);
    }

    public void fireShot() {
        if (shots > 0 && operation.equals("NORMAL")) {
            shots--;
        }
    }

    public boolean isDead() {
        return shields <= 0;
    }

    public Direction getCurrentDirection() {
        return this.direction;
    }
}
