package za.co.wethinkcode.robots.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.robot.RobotImpl;
import za.co.wethinkcode.robots.robotworlds.Direction.Direction;
import za.co.wethinkcode.robots.world.Obstacle;
import za.co.wethinkcode.robots.world.World;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Represents the virtual robot world where robots move, interact, and compete.
 *
 * This class maintains the state of all robots, obstacles, world boundaries, and
 * provides core logic for movement, visibility, pathfinding, firing, and collisions.
 *   Main features include:
 *
 * Robot registration and removal
 * Obstacle placement and collision detection
 * World boundary enforcement
 * Visibility and sensor calculations
 * Firing and damage mechanics
 *
 * This is the central class used by the server to coordinate game logic.
 */


public class WorldTest {

    private World world;
    private RobotImpl robot1;
    private RobotImpl robot2;

    @BeforeEach
    void setup() {
        world = new World(100, 100, 10, new ArrayList<>(), 5, 5);


        robot1 = new RobotImpl("Robot1", new Position(0, 0), 5, 5, 5, 5);
        robot2 = new RobotImpl("Robot2", new Position(1, 1), 5, 5, 5, 5);
    }

    @Test
    void testAddRobot() {
        assertTrue(world.addRobot(robot1));
        assertNotNull(world.getRobot("Robot1"));
    }

    @Test
    void testAddMultipleRobots() {
        assertTrue(world.addRobot(robot1));
        assertTrue(world.addRobot(robot2));
        var allRobots = world.getAllRobots();
        assertTrue(allRobots.stream().anyMatch(r -> r.getName().equals("Robot1")));
        assertTrue(allRobots.stream().anyMatch(r -> r.getName().equals("Robot2")));
    }

    @Test
    void testRemoveRobot() {
        world.addRobot(robot1);

        world.removeRobot("Robot1");

        assertNull(world.getRobot("Robot1"));
        assertFalse(world.getAllRobots().contains("Robot1"));
    }
    @Test
    void testListRobotsEmpty() {
        assertTrue(world.getAllRobots().isEmpty());
    }

    @Test
    void testRobotStatusIsDeadWhenShieldsDepleted() {
        world.addRobot(robot1);

        robot1.reduceShield(robot1.getShields());

        assertTrue(robot1.isDead());

        assertEquals("DEAD", robot1.getStatus());
    }


    @Test
    void testWorldDimensionsStoredCorrectly() {
        assertEquals(100, world.getWidth());
        assertEquals(100, world.getHeight());
    }

    @Test
    void testIsInsideWorld() {
        assertTrue(world.isInsideWorld(new Position(0, 0)));
        assertFalse(world.isInsideWorld(new Position(1000, 1000)));
    }

    @Test
    void testMoveRobotBlockedByEdgeOfWorld() {
        robot1.setPosition(new Position(49, 0));
        robot1.setDirection(Direction.EAST);
        world.addRobot(robot1);

        Position target = robot1.getPosition().move(Direction.EAST, 5);
        Position finalPos = world.moveRobot(robot1, target);

        assertEquals(new Position(49, 0), finalPos);
    }

    @Test
    void testMoveRobotNotBlocked() {
        robot1.setDirection(Direction.NORTH);
        world.addRobot(robot1);

        Position target = robot1.getPosition().move(Direction.NORTH, 2);
        Position finalPos = world.moveRobot(robot1, target);

        assertEquals(new Position(0, 2), finalPos);
        assertEquals(finalPos, robot1.getPosition());
    }

    @Test
    void testIsPositionBlockedBySingleObstacle() {
        Obstacle obstacle = new Obstacle(Obstacle.Type.MOUNTAIN, 2, 2, 4, 4);
        world.addObstacle(obstacle);

        assertTrue(world.isPositionBlocked(new Position(3, 3)));
        assertFalse(world.isPositionBlocked(new Position(7, 7)));
    }

    @Test
    void testIsPositionBlockedByMultipleObstacles() {
        world.addObstacle(new Obstacle(Obstacle.Type.MOUNTAIN, 1, 1, 2, 2));
        world.addObstacle(new Obstacle(Obstacle.Type.LAKE, 10, 10, 11, 11));

        assertTrue(world.isPositionBlocked(new Position(2, 2)));
        assertTrue(world.isPositionBlocked(new Position(11, 11)));
        assertFalse(world.isPositionBlocked(new Position(6, 6)));
        assertFalse(world.isPositionBlocked(new Position(0, 0)));
    }

    @Test
    void testMoveRobotBlockedByObstacle() {
        world.addObstacle(new Obstacle(Obstacle.Type.MOUNTAIN, 0, 1, 0, 1));
        robot1.setDirection(Direction.NORTH);
        world.addRobot(robot1);

        Position target = robot1.getPosition().move(Direction.NORTH, 1);
        Position finalPos = world.moveRobot(robot1, target);

        assertEquals(new Position(0, 0), finalPos);
        assertEquals(new Position(0, 0), robot1.getPosition());
    }

    @Test
    void testMoveRobotClearOfObstacles() {
        world.addObstacle(new Obstacle(Obstacle.Type.MOUNTAIN, 10, 10, 10, 10));
        robot1.setDirection(Direction.NORTH);
        world.addRobot(robot1);

        Position target = robot1.getPosition().move(Direction.NORTH, 1);
        Position finalPos = world.moveRobot(robot1, target);

        assertEquals(new Position(0, 1), finalPos);
        assertEquals(new Position(0, 1), robot1.getPosition());
    }

    @Test
    void testGetLaunchPositionReturnsValidPosition() {
        Position launch = world.getLaunchPosition();
        assertNotNull(launch);
        assertTrue(world.isInsideWorld(launch));
        assertFalse(world.isPositionBlocked(launch));
    }

    @Test
    void testVisibleObjectsWithObstacleInRange() {
        world.addObstacle(new Obstacle(Obstacle.Type.MOUNTAIN, 0, 1, 1, 2));
        System.out.println("OBSTACLES IN WORLD: " + world.getObstacles());
        world.addRobot(robot1);
        robot1.setDirection(Direction.NORTH);
        System.out.println("ROBOT POSITION: " + robot1.getPosition());
        System.out.println("ROBOT DIRECTION: " + robot1.getDirection());


        List<String> visible = world.getVisibleObjects(robot1);
        System.out.println("VISIBLE OBJECTS: " + visible);

        assertTrue(visible.stream().anyMatch(s -> s.equals("MOUNTAIN at [0,1]-[1,2]")));
    }

    @Test
    void testVisibleObjectsWithOtherRobotInRange() {
        world.addRobot(robot1);
        world.addRobot(robot2);

        List<String> visible = world.getVisibleObjects(robot1);
        System.out.println("VISIBLE OBJECTS: " + visible);
        assertTrue(visible.stream().anyMatch(s -> s.contains("ROBOT Robot2")));
    }

    @Test
    void testVisibleObjectsWithNothingVisible() {
        world.addRobot(robot1);

        List<String> visible = world.getVisibleObjects(robot1);
        System.out.println("VISIBLE OBJECTS: " + visible);
        assertEquals(1, visible.size());
        assertTrue(visible.get(0).contains("Nothing visible"));
    }

    @Test
    void testCalculateUnobstructedPositionStopsBeforeObstacle() {
        world.addObstacle(new Obstacle(Obstacle.Type.MOUNTAIN, 0, 2, 0, 2));
        Position from = new Position(0, 0);
        Position to = new Position(0, 4);

        Position result = world.calculateUnobstructedPosition(from, to);
        assertEquals(new Position(0, 1), result);
    }

    @Test
    void testRobotDirectionIsRespectedWhenMoving() {
        robot1.setDirection(Direction.EAST);
        world.addRobot(robot1);

        Position target = robot1.getPosition().move(Direction.EAST, 3);
        Position finalPos = world.moveRobot(robot1, target);

        assertEquals(new Position(3, 0), finalPos);
        assertEquals(finalPos, robot1.getPosition());
    }


    @Test
    void testRobotDiesOnDeadlyObstacle() {
        Obstacle pit = new Obstacle(Obstacle.Type.PIT, 0, 1, 0, 1);
        world.addObstacle(pit);

        robot1.setDirection(Direction.NORTH);
        world.addRobot(robot1);

        Position target = robot1.getPosition().move(Direction.NORTH, 1);
        world.moveRobot(robot1, target);

        assertTrue(robot1.isDead());
    }

}