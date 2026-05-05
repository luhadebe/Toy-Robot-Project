package za.co.wethinkcode.robots.world;

import za.co.wethinkcode.robots.robot.RobotImpl;
import za.co.wethinkcode.robots.robotworlds.Direction.Direction;
import za.co.wethinkcode.robots.server.Position;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class World {
    private final int width;
    private final int height;
    private final int maxShotDistance = 10;
    private final List<Obstacle> obstacles = new ArrayList<>();
    private final Map<String, RobotImpl> robots = new ConcurrentHashMap<>();
    private final int visibilityRange;
    private final int reloadTime;
    private final int repairTime;

    public World(int width, int height, int visibilityRange,
                 List<Obstacle> initialObstacles, int reloadTime, int repairTime) {
        this.width = width;
        this.height = height;
        this.visibilityRange = visibilityRange;
        this.reloadTime = reloadTime;
        this.repairTime = repairTime;
        initialObstacles.forEach(this::addObstacle);
    }

    public World() {
        this(100, 100, 10, new ArrayList<>(), 5, 5);
        generateRandomObstacles(10);
    }

    // Region: Position Validation
    public boolean isInsideWorld(Position position) {
        return position.getX() >= -width/2 && position.getX() <= width/2 &&
                position.getY() >= -height/2 && position.getY() <= height/2;
    }

    private void generateRandomObstacles(int count) {
        Random rand = new Random();
        int attempts = 0;
        int halfWidth = width / 2;
        int halfHeight = height / 2;

        while (obstacles.size() < count && attempts < count * 10) {
            Obstacle.Type type = Obstacle.Type.values()[rand.nextInt(Obstacle.Type.values().length)];

            int w = rand.nextInt(2) + 1;  // width: 1–2
            int h = rand.nextInt(2) + 1;  // height: 1–2

            int x1 = rand.nextInt(width - w) - halfWidth;
            int y1 = rand.nextInt(height - h) - halfHeight;
            int x2 = x1 + w;
            int y2 = y1 + h;

            Obstacle newObstacle = new Obstacle(type, x1, y1, x2, y2);

            if (isWithinBounds(newObstacle) && !overlapsExistingObstacle(newObstacle)) {
                obstacles.add(newObstacle);
            }

            attempts++;
        }
    }

    private boolean isWithinBounds(Obstacle obs) {
        return obs.getX1() >= -width / 2 && obs.getX2() <= width / 2 &&
                obs.getY1() >= -height / 2 && obs.getY2() <= height / 2;
    }

    private boolean overlapsExistingObstacle(Obstacle newObs) {
        for (Obstacle existing : obstacles) {
            if (intersects(newObs, existing)) {
                return true;
            }
        }
        return false;
    }

    private boolean intersects(Obstacle a, Obstacle b) {
        return a.getX1() <= b.getX2() && a.getX2() >= b.getX1() &&
                a.getY1() <= b.getY2() && a.getY2() >= b.getY1();
    }








    public boolean isPositionBlocked(Position pos) {
        boolean blockedByObstacle = obstacles.stream()
                .anyMatch(o -> (o.getType() == Obstacle.Type.MOUNTAIN ||
                        o.getType() == Obstacle.Type.LAKE) &&
                        o.blocksPosition(pos));

        return blockedByObstacle || isPositionOccupied(pos);
    }

    public boolean isPositionOccupied(Position position) {
        return robots.values().stream()
                .anyMatch(robot -> robot.getPosition().equals(position));
    }
    // End Region
    List<Obstacle> initialObstacles = List.of(
            new Obstacle(Obstacle.Type.MOUNTAIN, 5, 5, 10, 10),
            new Obstacle(Obstacle.Type.PIT, -8, -8, -5, -5)
    );
    // Region: Obstacle Management
    public boolean addObstacle(Obstacle newObstacle) {
        // Check if obstacle fits within world boundaries
        if (newObstacle.getX1() < -width/2 || newObstacle.getX2() > width/2 ||
                newObstacle.getY1() < -height/2 || newObstacle.getY2() > height/2) {
            return false;
        }

        // Check for overlaps with existing obstacles
        if (obstacles.stream().anyMatch(existing -> rectanglesOverlap(existing, newObstacle))) {
            return false;
        }

        obstacles.add(newObstacle);
        return true;
    }

    private boolean rectanglesOverlap(Obstacle a, Obstacle b) {
        return a.getX1() < b.getX2() && a.getX2() > b.getX1() &&
                a.getY1() < b.getY2() && a.getY2() > b.getY1();
    }
    // End Region

    // Region: Robot Management
    public boolean addRobot(RobotImpl robot) {
        Position pos = robot.getPosition();
        if (isPositionBlocked(pos)) return false;
        return robots.putIfAbsent(robot.getName(), robot) == null;
    }

    public void removeRobot(String name) {
        robots.remove(name);
    }

    public RobotImpl getRobot(String name) {
        return robots.get(name);
    }

    public Collection<RobotImpl> getAllRobots() {
        return Collections.unmodifiableCollection(robots.values());
    }
    // End Region

    // Region: Movement and Collision
    public synchronized Position moveRobot(RobotImpl robot, Position target) {
        Position finalPosition = calculateUnobstructedPosition(robot.getPosition(), target);
        if (finalPosition == null || !isInsideWorld(finalPosition)) {
            return robot.getPosition(); //Return current position when movement is blocked
        }

        boolean inPit = obstacles.stream()
                .filter(Obstacle::isDeadly)
                .anyMatch(o -> o.blocksPosition(finalPosition));

        if (inPit) {
            robot.reduceShield(robot.getShields()); //Mark robot as dead first
            removeRobot(robot.getName());          //Then remove from world
            return null;

        }

        robot.setPosition(finalPosition);
        return finalPosition;
    }

    public Position calculateUnobstructedPosition(Position current, Position target) {
        int deltaX = target.getX() - current.getX();
        int deltaY = target.getY() - current.getY();

        Position lastValidPos = current;

        if (deltaX != 0) {
            int step = deltaX > 0 ? 1 : -1;
            for (int x = current.getX() + step; x != target.getX() + step; x += step) {
                Position nextPos = new Position(x, current.getY());
                if (isPositionBlocked(nextPos)) break;
                lastValidPos = nextPos;
            }
        } else {
            int step = deltaY > 0 ? 1 : -1;
            for (int y = current.getY() + step; y != target.getY() + step; y += step) {
                Position nextPos = new Position(current.getX(), y);
                if (isPositionBlocked(nextPos)) break;
                lastValidPos = nextPos;
            }
        }
        return lastValidPos;
    }
    // End Region

    // Region: Visibility and Line of Sight
    public List<String> getVisibleObjects(RobotImpl robot) {
        Position origin = robot.getPosition();
        List<String> visible = new ArrayList<>();

        robots.values().stream()
                .filter(other -> !other.equals(robot))
                .filter(other -> isInRange(origin, other.getPosition()))
                .filter(other -> hasLineOfSight(origin, other.getPosition()))
                .forEach(other -> visible.add(formatRobotInfo(other)));

        obstacles.stream()
                .filter(obs -> isInRange(origin, obs))
                .filter(obs -> hasLineOfSight(origin, new Position(obs.getX1(), obs.getY1())))
                .forEach(obs -> visible.add(formatObstacleInfo(obs)));

        return visible.isEmpty() ? List.of("Nothing visible") : visible;
    }

    private boolean isInRange(Position a, Position b) {
        int dx = Math.abs(a.getX() - b.getX());
        int dy = Math.abs(a.getY() - b.getY());
        return dx <= visibilityRange && dy <= visibilityRange;
    }

    private boolean isInRange(Position origin, Obstacle obs) {
        return IntStream.rangeClosed(obs.getX1(), obs.getX2())
                .anyMatch(x -> IntStream.rangeClosed(obs.getY1(), obs.getY2())
                        .anyMatch(y -> isInRange(origin, new Position(x, y))));
    }

    private boolean hasLineOfSight(Position start, Position end) {
        int x0 = start.getX();
        int y0 = start.getY();
        int x1 = end.getX();
        int y1 = end.getY();

        int dx = Math.abs(x1 - x0);
        int dy = Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx - dy;

        while (true) {
            // Skip checking start and end positions
            if (!start.equals(new Position(x0, y0)) && !(x0 == x1 && y0 == y1)) {
                Position current = new Position(x0, y0);
                if (obstacles.stream()
                        .filter(Obstacle::blocksVision)
                        .anyMatch(o -> o.blocksPosition(current))) {
                    return false;
                }
            }

            if (x0 == x1 && y0 == y1) break;

            int e2 = 2 * err;
            if (e2 > -dy) {
                err -= dy;
                x0 += sx;
            }
            if (e2 < dx) {
                err += dx;
                y0 += sy;
            }
        }
        return true;
    }
    // End Region

    // Region: Shooting Mechanics
    public Map.Entry<RobotImpl, Integer> checkShotCollision(Position start, Direction direction) {
        Position current = start;
        int distance = 0;

        for (int i = 0; i < maxShotDistance; i++) {
            current = current.translate(direction.getDeltaX(), direction.getDeltaY());
            distance++;

            if (!isInsideWorld(current)) break;

            for (RobotImpl robot : getAllRobots()) {
                if (robot.getPosition().equals(current)) {
                    return new AbstractMap.SimpleEntry<>(robot, distance);
                }
            }

            if (hasObstacleAt(current)) break;
        }
        return null;
    }
    // End Region

    // Region: Getters
    public int getReloadTime() {
        return reloadTime;
    }

    public int getRepairTime() {
        return repairTime;
    }

    public Position getLaunchPosition() {
        int[] dx = {1, 0, -1, 0};
        int[] dy = {0, 1, 0, -1};
        int x = 0, y = 0;
        int step = 0;
        int direction = 0;
        int currentStep = 0;
        int stepSize = 1;

        for (int i = 0; i < (width * height) * 2; i++) {
            Position pos = new Position(x, y);
            if (Math.abs(x) <= width/2 && Math.abs(y) <= height/2 && !isPositionBlocked(pos)) {
                return pos;
            }

            x += dx[direction];
            y += dy[direction];
            currentStep++;

            if (currentStep == stepSize) {
                currentStep = 0;
                direction = (direction + 1) % 4;
                step++;
                if (step % 2 == 0) stepSize++;
            }
        }
        return null;
    }
    // End Region

    // Helper methods
    private String formatRobotInfo(RobotImpl robot) {
        return String.format("ROBOT %s at %s", robot.getName(), robot.getPosition());
    }

    private String formatObstacleInfo(Obstacle obs) {
        return String.format("%s at [%d,%d]-[%d,%d]",
                obs.getType(), obs.getX1(), obs.getY1(), obs.getX2(), obs.getY2());
    }

    private boolean hasObstacleAt(Position position) {
        return obstacles.stream().anyMatch(obs -> obs.blocksPosition(position));
    }

    public List<Obstacle> getObstacles() {
        return Collections.unmodifiableList(obstacles);
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public int getVisibilityRange() {
        return visibilityRange;
    }
}