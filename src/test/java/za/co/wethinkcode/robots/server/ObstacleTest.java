package za.co.wethinkcode.robots.server;

import org.junit.jupiter.api.Test;
import za.co.wethinkcode.robots.world.Obstacle;

import static org.junit.jupiter.api.Assertions.*;
/**
 * Unit tests for the Obstacle class.
 * These tests validate the obstacle's ability to block positions within a 5x5 area,
 * its correct edge behavior, and its string representation.
 */

class ObstacleTest {

    @Test
    void testBlocksPositionInsideBounds() {
        Obstacle obstacle = new Obstacle(Obstacle.Type.LAKE, 2, 2, 4, 4);

        assertTrue(obstacle.blocksPosition(new Position(2, 2)));
        assertTrue(obstacle.blocksPosition(new Position(3, 3)));
        assertTrue(obstacle.blocksPosition(new Position(4, 4)));
    }

    @Test
    void testBlocksPositionOutsideBounds() {
        Obstacle obstacle = new Obstacle(Obstacle.Type.LAKE, 2, 2, 4, 4);

        assertFalse(obstacle.blocksPosition(new Position(1, 2)));
        assertFalse(obstacle.blocksPosition(new Position(5, 5)));
        assertFalse(obstacle.blocksPosition(new Position(4, 5)));
    }

    @Test
    void testBlocksVisionOnlyForMountains() {
        Obstacle mountain = new Obstacle(Obstacle.Type.MOUNTAIN, 0, 0, 2, 2);
        Obstacle lake = new Obstacle(Obstacle.Type.LAKE, 0, 0, 2, 2);
        Obstacle pit = new Obstacle(Obstacle.Type.PIT, 0, 0, 2, 2);

        assertTrue(mountain.blocksVision());
        assertFalse(lake.blocksVision());
        assertFalse(pit.blocksVision());
    }

    @Test
    void testIsDeadlyOnlyForPit() {
        Obstacle mountain = new Obstacle(Obstacle.Type.MOUNTAIN, 0, 0, 2, 2);
        Obstacle lake = new Obstacle(Obstacle.Type.LAKE, 0, 0, 2, 2);
        Obstacle pit = new Obstacle(Obstacle.Type.PIT, 0, 0, 2, 2);

        assertFalse(mountain.isDeadly());
        assertFalse(lake.isDeadly());
        assertTrue(pit.isDeadly());
    }

    @Test
    void testConstructorAutoSortsCoordinates() {
        //x1 > x2 and y1 > y2
        Obstacle obstacle = new Obstacle(Obstacle.Type.LAKE, 5, 5, 2, 2);
        assertTrue(obstacle.blocksPosition(new Position(3, 3)));
        assertFalse(obstacle.blocksPosition(new Position(6, 6)));
    }
}

