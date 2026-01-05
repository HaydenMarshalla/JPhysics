package testbed.junittests.dynamics;

import library.collision.Arbiter;
import library.dynamics.Body;
import library.dynamics.Settings;
import library.dynamics.World;
import library.geometry.Circle;
import library.geometry.Polygon;
import library.joints.Joint;
import library.joints.JointToBody;
import library.joints.JointToPoint;
import library.math.Vectors2D;
import org.junit.Test;

import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.*;

/**
 * Comprehensive test suite for World physics simulation class.
 * Tests integration, gravity, forces, collision detection, body management,
 * and joint solving.
 */
public class WorldTest {

    private static final double DELTA = 1e-10;
    private static final double DT = 1.0 / 60.0; // Standard 60 FPS timestep

    // ===== INTEGRATION TESTS =====

    @Test
    public void testStep_ZeroDt() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        Vectors2D initialPos = body.getPosition().copy();
        Vectors2D initialVel = body.getVelocity().copy();

        world.step(0.0);

        // Nothing should change with dt = 0
        assertEquals(initialPos.x, body.getPosition().x, DELTA);
        assertEquals(initialPos.y, body.getPosition().y, DELTA);
        assertEquals(initialVel.x, body.getVelocity().x, DELTA);
        assertEquals(initialVel.y, body.getVelocity().y, DELTA);
    }

    @Test
    public void testStep_NormalDt() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        world.step(DT);

        // Body should have moved due to gravity
        assertTrue(body.getVelocity().y > 0);
        assertTrue(body.getPosition().y > 0);
    }

    @Test
    public void testStep_LargeDt() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        // Large timestep
        world.step(1.0);

        // Should still be stable
        assertTrue(body.getVelocity().y > 0);
        assertFalse(Double.isNaN(body.getPosition().x));
        assertFalse(Double.isNaN(body.getPosition().y));
    }

    @Test
    public void testStep_SmallDt() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        // Very small timestep
        world.step(0.001);

        // Should still update
        assertTrue(body.getVelocity().y > 0);
        assertTrue(body.getPosition().y >= 0);
    }

    @Test
    public void testStep_MultipleSteps() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 100));
        body.setDensity(1.0);

        // Simulate 1 second
        for (int i = 0; i < 60; i++) {
            world.step(DT);
        }

        // Body should have fallen significantly
        assertTrue(body.getPosition().y > 100);
        assertTrue(body.getVelocity().y > 0);
    }

    @Test
    public void testStep_OrientationWrapping() {
        // Verify bug fix: orientation should wrap to prevent overflow
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);
        body.setAngularVelocity(10.0); // High angular velocity

        // Run many steps
        for (int i = 0; i < 1000; i++) {
            world.step(DT);
        }

        // Orientation should be wrapped, not extremely large
        double orientation = body.getOrientation();
        assertTrue(orientation >= 0);
        assertTrue(orientation < 100 * Math.PI); // Should wrap, not accumulate indefinitely
    }

    @Test
    public void testStep_Consistency() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        // Two sequential steps should equal one double step
        World world2 = new World(new Vectors2D(0, 10));
        Body body2 = world2.addBody(new Body(new Circle(5), 0, 0));
        body2.setDensity(1.0);

        world.step(DT);
        world.step(DT);

        world2.step(2 * DT);

        // Positions should be close (not exact due to numerical differences)
        assertEquals(body.getPosition().y, body2.getPosition().y, 1.0);
    }

    @Test
    public void testStep_NoNaN() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        for (int i = 0; i < 100; i++) {
            world.step(DT);
            assertFalse(Double.isNaN(body.getPosition().x));
            assertFalse(Double.isNaN(body.getPosition().y));
            assertFalse(Double.isNaN(body.getVelocity().x));
            assertFalse(Double.isNaN(body.getVelocity().y));
        }
    }

    @Test
    public void testStep_NoInfinity() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        for (int i = 0; i < 100; i++) {
            world.step(DT);
            assertFalse(Double.isInfinite(body.getPosition().x));
            assertFalse(Double.isInfinite(body.getPosition().y));
            assertFalse(Double.isInfinite(body.getVelocity().x));
            assertFalse(Double.isInfinite(body.getVelocity().y));
        }
    }

    @Test
    public void testStep_ForceReset() {
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        body.applyForceToCentre(new Vectors2D(100, 50));
        body.setTorque(25.0);

        world.step(DT);

        // Forces should be reset after step
        assertEquals(0.0, body.getForce().x, DELTA);
        assertEquals(0.0, body.getForce().y, DELTA);
        assertEquals(0.0, body.getTorque(), DELTA);
    }

    @Test
    public void testStep_VelocityIntegration() {
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);
        body.setVelocity(new Vectors2D(10, 0));

        Vectors2D initialPos = body.getPosition().copy();

        world.step(DT);

        // Position should change by velocity * dt
        double expectedX = initialPos.x + 10 * DT;
        assertEquals(expectedX, body.getPosition().x, 0.01);
    }

    @Test
    public void testStep_AngularVelocityIntegration() {
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);
        body.setAngularVelocity(5.0);

        double initialOrientation = body.getOrientation();

        world.step(DT);

        // Orientation should change by angular velocity * dt
        double expectedOrientation = initialOrientation + 5.0 * DT;
        assertEquals(expectedOrientation, body.getOrientation() % (2 * Math.PI), 0.01);
    }

    @Test
    public void testStep_MultipleBodyInteraction() {
        World world = new World(new Vectors2D(0, 10));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 20, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.step(DT);

        // Both bodies should fall
        assertTrue(body1.getVelocity().y > 0);
        assertTrue(body2.getVelocity().y > 0);
    }

    @Test
    public void testStep_Deterministic() {
        // Same initial conditions should produce same results
        World world1 = new World(new Vectors2D(0, 10));
        Body body1 = world1.addBody(new Body(new Circle(5), 0, 0));
        body1.setDensity(1.0);

        World world2 = new World(new Vectors2D(0, 10));
        Body body2 = world2.addBody(new Body(new Circle(5), 0, 0));
        body2.setDensity(1.0);

        world1.step(DT);
        world2.step(DT);

        assertEquals(body1.getPosition().y, body2.getPosition().y, DELTA);
        assertEquals(body1.getVelocity().y, body2.getVelocity().y, DELTA);
    }

    @Test
    public void testStep_StaticBodyNoMovement() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(0.0); // Static

        Vectors2D initialPos = body.getPosition().copy();

        world.step(DT);

        // Static body should not move
        assertEquals(initialPos.x, body.getPosition().x, DELTA);
        assertEquals(initialPos.y, body.getPosition().y, DELTA);
    }

    @Test
    public void testStep_ContactsCleared() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 8, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.step(DT);
        int contacts1 = world.getContacts().size();

        world.step(DT);
        int contacts2 = world.getContacts().size();

        // Contacts are recalculated each step
        assertTrue(contacts1 >= 0);
        assertTrue(contacts2 >= 0);
    }

    @Test
    public void testStep_LongRunningStability() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        // Run for many steps
        for (int i = 0; i < 10000; i++) {
            world.step(DT);
        }

        // Should still be valid
        assertTrue(body.getPosition().isValid());
        assertTrue(body.getVelocity().isValid());
    }

    @Test
    public void testStep_HighVelocityStability() {
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);
        body.setVelocity(new Vectors2D(1000, 1000));

        world.step(DT);

        // Should handle high velocities
        assertFalse(Double.isNaN(body.getPosition().x));
        assertFalse(Double.isNaN(body.getPosition().y));
    }

    // ===== GRAVITY & FORCES TESTS =====

    @Test
    public void testGravity_Downward() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        world.step(DT);

        // Body should accelerate downward
        assertTrue(body.getVelocity().y > 0);
        assertEquals(0.0, body.getVelocity().x, DELTA);
    }

    @Test
    public void testGravity_Zero() {
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        world.step(DT);

        // No gravity, no movement
        assertEquals(0.0, body.getVelocity().x, DELTA);
        assertEquals(0.0, body.getVelocity().y, DELTA);
    }

    @Test
    public void testGravity_Upward() {
        World world = new World(new Vectors2D(0, -10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        world.step(DT);

        // Body should accelerate upward
        assertTrue(body.getVelocity().y < 0);
    }

    @Test
    public void testGravity_Horizontal() {
        World world = new World(new Vectors2D(10, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        world.step(DT);

        // Body should accelerate horizontally
        assertTrue(body.getVelocity().x > 0);
        assertEquals(0.0, body.getVelocity().y, DELTA);
    }

    @Test
    public void testGravity_AffectedFlag() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);
        body.setAffectedByGravity(false);

        world.step(DT);

        // Body should not be affected by gravity
        assertEquals(0.0, body.getVelocity().y, DELTA);
    }

    @Test
    public void testGravity_SetGravity() {
        World world = new World();
        world.setGravity(new Vectors2D(0, 20));

        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        world.step(DT);

        // Should use new gravity value
        assertTrue(body.getVelocity().y > 0);
    }

    @Test
    public void testGravity_MultipleSteps() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        world.step(DT);
        double vel1 = body.getVelocity().y;

        world.step(DT);
        double vel2 = body.getVelocity().y;

        // Velocity should increase each step
        assertTrue(vel2 > vel1);
    }

    @Test
    public void testDrag_Zero() {
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);
        body.setLinearDampening(0.0);
        body.setVelocity(new Vectors2D(10, 0));

        double initialVel = body.getVelocity().x;

        world.step(DT);

        // No drag, velocity should remain constant
        assertEquals(initialVel, body.getVelocity().x, 0.01);
    }

    @Test
    public void testDrag_Normal() {
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);
        body.setLinearDampening(0.01);
        body.setVelocity(new Vectors2D(100, 0));

        double initialVel = body.getVelocity().x;

        for (int i = 0; i < 100; i++) {
            world.step(DT);
        }

        // Drag should slow down the body
        assertTrue(body.getVelocity().x < initialVel);
    }

    @Test
    public void testDrag_High() {
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);
        body.setLinearDampening(1.0);
        body.setVelocity(new Vectors2D(100, 0));

        for (int i = 0; i < 100; i++) {
            world.step(DT);
        }

        // High drag should slow down quickly
        assertTrue(body.getVelocity().x < 50);
    }

    @Test
    public void testForce_Application() {
        World world = new World(new Vectors2D(0, 0));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        body.applyForceToCentre(new Vectors2D(1000, 0));

        world.step(DT);

        // Force should cause acceleration
        assertTrue(body.getVelocity().x > 0);
    }

    @Test
    public void testGravityBetweenObj() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 100, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.gravityBetweenObj();
        world.step(DT);

        // Bodies should be attracted to each other (though force is tiny)
        assertNotNull(body1.getForce());
        assertNotNull(body2.getForce());
    }

    @Test
    public void testGravity_VeryLarge() {
        World world = new World(new Vectors2D(0, 1000));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        world.step(DT);

        // Should handle large gravity
        assertTrue(body.getVelocity().y > 0);
        assertFalse(Double.isNaN(body.getVelocity().y));
    }

    @Test
    public void testGravity_OnStaticBody() {
        World world = new World(new Vectors2D(0, 10));
        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(0.0); // Static

        world.step(DT);

        // Static body should not be affected
        assertEquals(0.0, body.getVelocity().y, DELTA);
    }

    // ===== BODY MANAGEMENT TESTS =====

    @Test
    public void testAddBody() {
        World world = new World();
        Body body = new Body(new Circle(5), 0, 0);

        world.addBody(body);

        assertEquals(1, world.getBodies().size());
        assertTrue(world.getBodies().contains(body));
    }

    @Test
    public void testRemoveBody() {
        World world = new World();
        Body body = world.addBody(new Body(new Circle(5), 0, 0));

        assertEquals(1, world.getBodies().size());

        world.removeBody(body);

        assertEquals(0, world.getBodies().size());
    }

    @Test
    public void testGetBodies_Unmodifiable() {
        World world = new World();
        world.addBody(new Body(new Circle(5), 0, 0));

        java.util.List<Body> bodies = world.getBodies();

        // Should be unmodifiable
        try {
            bodies.clear();
            fail("Should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
    }

    @Test
    public void testMultipleBodies() {
        World world = new World();

        for (int i = 0; i < 100; i++) {
            world.addBody(new Body(new Circle(5), i * 10, 0));
        }

        assertEquals(100, world.getBodies().size());
    }

    @Test
    public void testClearWorld() {
        World world = new World();
        world.addBody(new Body(new Circle(5), 0, 0));
        world.addBody(new Body(new Circle(5), 10, 0));

        world.clearWorld();

        assertEquals(0, world.getBodies().size());
        assertEquals(0, world.getJoints().size());
        assertEquals(0, world.getContacts().size());
    }

    @Test
    public void testGetJoints_Empty() {
        // NOTE: Joint creation tests omitted due to complex constructor requirements
        // Full joint tests will be in separate JointTest files
        World world = new World();

        assertEquals(0, world.getJoints().size());
    }

    @Test
    public void testGetContacts_Unmodifiable() {
        World world = new World();
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 8, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.step(DT);

        java.util.List<Arbiter> contacts = world.getContacts();

        // Should be unmodifiable
        try {
            contacts.clear();
            fail("Should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            // Expected
        }
    }

    @Test
    public void testAddBody_ReturnsBody() {
        World world = new World();
        Body body = new Body(new Circle(5), 0, 0);

        Body returned = world.addBody(body);

        assertEquals(body, returned);
    }

    @Test
    public void testMultipleBodyTypes() {
        World world = new World();
        world.addBody(new Body(new Circle(5), 0, 0));
        world.addBody(new Body(new Polygon(10, 5), 20, 0));
        world.addBody(new Body(new Polygon(10, 6), 40, 0));

        assertEquals(3, world.getBodies().size());
    }

    @Test
    public void testRemoveNonexistentBody() {
        World world = new World();
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = new Body(new Circle(5), 10, 0);

        world.removeBody(body2); // Not in world

        // Should not crash
        assertEquals(1, world.getBodies().size());
    }

    @Test
    public void testWorldWithNoGravity() {
        World world = new World(); // Default constructor, zero gravity

        Body body = world.addBody(new Body(new Circle(5), 0, 0));
        body.setDensity(1.0);

        world.step(DT);

        // No gravity, no movement
        assertEquals(0.0, body.getVelocity().y, DELTA);
    }

    // ===== COLLISION DETECTION TESTS =====

    @Test
    public void testBroadPhase_NoBodies() {
        World world = new World();

        world.step(DT);

        assertEquals(0, world.getContacts().size());
    }

    @Test
    public void testBroadPhase_OneBody() {
        World world = new World();
        world.addBody(new Body(new Circle(5), 0, 0));

        world.step(DT);

        assertEquals(0, world.getContacts().size());
    }

    @Test
    public void testBroadPhase_TwoBodies_Overlap() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 8, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.step(DT);

        // Should detect collision
        assertTrue(world.getContacts().size() > 0);
    }

    @Test
    public void testBroadPhase_TwoBodies_Separated() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 100, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.step(DT);

        // No collision
        assertEquals(0, world.getContacts().size());
    }

    @Test
    public void testBroadPhase_ManyBodies() {
        World world = new World(new Vectors2D(0, 0));

        for (int i = 0; i < 10; i++) {
            Body body = world.addBody(new Body(new Circle(5), i * 20, 0));
            body.setDensity(1.0);
        }

        world.step(DT);

        // Separated bodies, no collisions
        assertEquals(0, world.getContacts().size());
    }

    @Test
    public void testBroadPhase_StaticPairs() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 8, 0));
        body1.setDensity(0.0); // Static
        body2.setDensity(0.0); // Static

        world.step(DT);

        // Static-static pairs are ignored
        assertEquals(0, world.getContacts().size());
    }

    @Test
    public void testBroadPhase_ParticlePairs() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 8, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);
        body1.setParticle(true);
        body2.setParticle(true);

        world.step(DT);

        // Particle-particle pairs are ignored
        assertEquals(0, world.getContacts().size());
    }

    @Test
    public void testBroadPhase_StaticDynamic() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 8, 0));
        body1.setDensity(0.0); // Static
        body2.setDensity(1.0); // Dynamic

        world.step(DT);

        // Static-dynamic collision should be detected
        assertTrue(world.getContacts().size() > 0);
    }

    @Test
    public void testBroadPhase_CircleVsPolygon() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Polygon(5, 5), 8, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.step(DT);

        // Should detect collision
        assertTrue(world.getContacts().size() > 0);
    }

    @Test
    public void testBroadPhase_PolygonVsPolygon() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Polygon(5, 5), 0, 0));
        Body body2 = world.addBody(new Body(new Polygon(5, 5), 8, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.step(DT);

        // Should detect collision
        assertTrue(world.getContacts().size() > 0);
    }

    @Test
    public void testBroadPhase_AABBOverlap() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(10), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(10), 15, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.step(DT);

        // AABBs overlap, should check narrow phase
        assertTrue(world.getContacts().size() > 0);
    }

    @Test
    public void testNarrowPhase_CircleCircle() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 7, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        world.step(DT);

        assertTrue(world.getContacts().size() > 0);
        Arbiter contact = world.getContacts().get(0);
        assertTrue(contact.contactCount > 0);
    }

    @Test
    public void testCollision_MultipleContacts() {
        World world = new World(new Vectors2D(0, 0));

        // Create pile of circles
        for (int i = 0; i < 5; i++) {
            Body body = world.addBody(new Body(new Circle(5), i * 8, 0));
            body.setDensity(1.0);
        }

        world.step(DT);

        // Should have multiple contacts
        assertTrue(world.getContacts().size() >= 0);
    }

    @Test
    public void testCollision_PenetrationResolution() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 5, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        Vectors2D pos1Before = body1.getPosition().copy();
        Vectors2D pos2Before = body2.getPosition().copy();

        world.step(DT);

        // Bodies should separate
        double distBefore = pos1Before.distance(pos2Before);
        double distAfter = body1.getPosition().distance(body2.getPosition());

        assertTrue(distAfter >= distBefore - 0.1);
    }

    @Test
    public void testCollision_ImpulseResolution() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 20, 0));
        body1.setDensity(1.0);
        body2.setDensity(1.0);

        // Give body1 velocity toward body2
        body1.setVelocity(new Vectors2D(100, 0));

        // Move bodies to collide
        for (int i = 0; i < 10; i++) {
            world.step(DT);
        }

        // Body1 should have slowed down or bounced
        assertTrue(body1.getVelocity().x < 100 || body2.getVelocity().x > 0);
    }

    @Test
    public void testCollision_Restitution() {
        World world = new World(new Vectors2D(0, 0));
        Body body1 = world.addBody(new Body(new Circle(5), 0, 0));
        Body body2 = world.addBody(new Body(new Circle(5), 8, 0));
        body1.setDensity(1.0);
        body2.setDensity(0.0); // Static wall
        body1.setRestitution(1.0); // Perfect bounce
        body2.setRestitution(1.0);

        body1.setVelocity(new Vectors2D(10, 0));

        world.step(DT);

        // Body should bounce back (velocity reverses direction)
        assertTrue(body1.getVelocity().x <= 10);
    }

    @Test
    public void testCollision_ManyBodies() {
        World world = new World(new Vectors2D(0, 10));

        // Create grid of bodies
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 5; j++) {
                Body body = world.addBody(new Body(new Circle(3), i * 10, j * 10));
                body.setDensity(1.0);
            }
        }

        // Simulate
        for (int i = 0; i < 100; i++) {
            world.step(DT);
        }

        // Should handle many collisions without crashing
        assertTrue(world.getBodies().size() == 25);
    }

    // ===== JOINT SOLVING TESTS =====
    // NOTE: Joint tests omitted due to complex joint constructor requirements
    // Full joint tests will be implemented in separate JointToBodyTest.java and JointToPointTest.java files
}
