package za.co.wethinkcode.robots.server;
/**
 * A test-specific subclass used to safely test server shutdown behavior
 * without terminating the JVM. Instead of calling System.exit(0), it sets a flag
 * to indicate that shutdown was requested.
 * This allows unit tests to verify that the shutdown logic was triggered without
 * actually exiting the test process.
 */

class TestableServer extends Server {
    boolean shutdownCalled = false;

    @Override
    void shutdown() {
        shutdownCalled = true;
        System.out.println("Shutting down the server...");
    }
}
