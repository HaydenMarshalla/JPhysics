package testbed.junittests.dynamics;

import library.dynamics.Body;
import library.geometry.Circle;
import library.geometry.Polygon;
import library.math.Vectors2D;
import org.junit.Test;

import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.*;

/**
 * Comprehensive test suite for Body rigid body dynamics class.
 * Tests construction, force/impulse application, mass/inertia properties,
 * orientation, static bodies, and various flags/properties.
 */
public class BodyTest {

    private static final double DELTA = 1e-10;

    // ===== CONSTRUCTION & PROPERTIES TESTS =====

    @Test
    public void testConstructor_Circle() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 10.0, 20.0);

        assertEquals(10.0, body.getPosition().x, DELTA);
        assertEquals(20.0, body.getPosition().y, DELTA);
        assertNotNull(body.getShape());
        assertEquals(circle, body.getShape());
    }

    @Test
    public void testConstructor_Polygon() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0.0, 0.0);

        assertEquals(0.0, body.getPosition().x, DELTA);
        assertEquals(0.0, body.getPosition().y, DELTA);
        assertNotNull(body.getShape());
        assertEquals(rect, body.getShape());
    }

    @Test
    public void testDefaultValues() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0.0, 0.0);

        // Initial velocities should be zero
        assertEquals(0.0, body.getVelocity().x, DELTA);
        assertEquals(0.0, body.getVelocity().y, DELTA);
        assertEquals(0.0, body.getAngularVelocity(), DELTA);

        // Initial forces should be zero
        assertEquals(0.0, body.getForce().x, DELTA);
        assertEquals(0.0, body.getForce().y, DELTA);
        assertEquals(0.0, body.getTorque(), DELTA);

        // Initial orientation should be zero
        assertEquals(0.0, body.getOrientation(), DELTA);

        // Default restitution
        assertEquals(0.8, body.getRestitution(), DELTA);

        // Default friction coefficients
        assertEquals(0.5, body.getStaticFriction(), DELTA);
        assertEquals(0.2, body.getDynamicFriction(), DELTA);

        // Default dampening
        assertEquals(0.0, body.getLinearDampening(), DELTA);
        assertEquals(0.0, body.getAngularDampening(), DELTA);

        // Default flags
        assertTrue(body.isAffectedByGravity());
        assertFalse(body.isParticle());

        // Should have non-zero mass (density=1.0 by default)
        assertTrue(body.getMass() > 0);
        assertTrue(body.getInvMass() > 0);
    }

    @Test
    public void testGetSetPosition() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        Vectors2D newPos = new Vectors2D(100.0, 200.0);

        body.setPosition(newPos);

        assertEquals(100.0, body.getPosition().x, DELTA);
        assertEquals(200.0, body.getPosition().y, DELTA);
    }

    @Test
    public void testGetSetVelocity() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        Vectors2D newVel = new Vectors2D(50.0, -30.0);

        body.setVelocity(newVel);

        assertEquals(50.0, body.getVelocity().x, DELTA);
        assertEquals(-30.0, body.getVelocity().y, DELTA);
    }

    @Test
    public void testGetSetForce() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        Vectors2D newForce = new Vectors2D(100.0, 50.0);

        body.setForce(newForce);

        assertEquals(100.0, body.getForce().x, DELTA);
        assertEquals(50.0, body.getForce().y, DELTA);
    }

    @Test
    public void testGetSetAngularVelocity() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setAngularVelocity(3.14);

        assertEquals(3.14, body.getAngularVelocity(), DELTA);
    }

    @Test
    public void testGetSetTorque() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setTorque(50.0);

        assertEquals(50.0, body.getTorque(), DELTA);
    }

    @Test
    public void testGetSetRestitution() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setRestitution(0.5);
        assertEquals(0.5, body.getRestitution(), DELTA);

        body.setRestitution(1.0);
        assertEquals(1.0, body.getRestitution(), DELTA);

        body.setRestitution(0.0);
        assertEquals(0.0, body.getRestitution(), DELTA);
    }

    @Test
    public void testGetSetFriction() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setStaticFriction(0.8);
        body.setDynamicFriction(0.6);

        assertEquals(0.8, body.getStaticFriction(), DELTA);
        assertEquals(0.6, body.getDynamicFriction(), DELTA);
    }

    @Test
    public void testGetSetDampening() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setLinearDampening(0.1);
        body.setAngularDampening(0.05);

        assertEquals(0.1, body.getLinearDampening(), DELTA);
        assertEquals(0.05, body.getAngularDampening(), DELTA);
    }

    @Test
    public void testGetSetShape() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        Polygon newShape = new Polygon(10.0, 10.0);

        body.setShape(newShape);

        assertEquals(newShape, body.getShape());
    }

    @Test
    public void testAABBCreated() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        assertNotNull(body.getAabb());
        assertTrue(body.getAabb().isValid());
    }

    @Test
    public void testMassCalculatedOnConstruction() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0.0, 0.0);

        // Default density is 1.0, mass should be π*r²
        double expectedMass = StrictMath.PI * 25.0;
        assertEquals(expectedMass, body.getMass(), DELTA);
        assertTrue(body.getInvMass() > 0);
        assertTrue(body.getI() > 0);
        assertTrue(body.getInvI() > 0);
    }

    @Test
    public void testBodyWithPolygonHasMass() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0.0, 0.0);

        // Polygon should calculate mass based on area
        assertTrue(body.getMass() > 0);
        assertTrue(body.getInvMass() > 0);
    }

    // ===== FORCE APPLICATION TESTS =====

    @Test
    public void testApplyForce_AtCenter() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        Vectors2D initialForce = body.getForce().copy();
        double initialTorque = body.getTorque();

        Vectors2D force = new Vectors2D(100.0, 50.0);
        Vectors2D centerPoint = new Vectors2D(0.0, 0.0);

        body.applyForce(force, centerPoint);

        // Force should be added
        assertEquals(initialForce.x + 100.0, body.getForce().x, DELTA);
        assertEquals(initialForce.y + 50.0, body.getForce().y, DELTA);

        // No torque since force applied at center
        assertEquals(initialTorque, body.getTorque(), DELTA);
    }

    @Test
    public void testApplyForce_OffCenter() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        double initialTorque = body.getTorque();

        Vectors2D force = new Vectors2D(0.0, 10.0);
        Vectors2D contactPoint = new Vectors2D(5.0, 0.0);

        body.applyForce(force, contactPoint);

        // Force should be added
        assertEquals(0.0, body.getForce().x, DELTA);
        assertEquals(10.0, body.getForce().y, DELTA);

        // Torque should be generated: r × F = (5, 0) × (0, 10) = 50
        double expectedTorque = initialTorque + 50.0;
        assertEquals(expectedTorque, body.getTorque(), DELTA);
    }

    @Test
    public void testApplyForce_Multiple() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.applyForceToCentre(new Vectors2D(10.0, 0.0));
        body.applyForceToCentre(new Vectors2D(5.0, 0.0));
        body.applyForceToCentre(new Vectors2D(0.0, 20.0));

        // Forces should accumulate
        assertEquals(15.0, body.getForce().x, DELTA);
        assertEquals(20.0, body.getForce().y, DELTA);
    }

    @Test
    public void testApplyForceToCentre() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        Vectors2D force = new Vectors2D(50.0, -25.0);
        body.applyForceToCentre(force);

        assertEquals(50.0, body.getForce().x, DELTA);
        assertEquals(-25.0, body.getForce().y, DELTA);
        assertEquals(0.0, body.getTorque(), DELTA);
    }

    @Test
    public void testApplyLinearImpulse_AtCenter() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(1.0);

        Vectors2D impulse = new Vectors2D(10.0, 0.0);
        Vectors2D centerPoint = new Vectors2D(0.0, 0.0);

        body.applyLinearImpulse(impulse, centerPoint);

        // Velocity should change by impulse * invMass
        double expectedVelX = 10.0 * body.getInvMass();
        assertEquals(expectedVelX, body.getVelocity().x, DELTA);
        assertEquals(0.0, body.getVelocity().y, DELTA);

        // No angular velocity since impulse at center
        assertEquals(0.0, body.getAngularVelocity(), DELTA);
    }

    @Test
    public void testApplyLinearImpulse_OffCenter() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(1.0);

        Vectors2D impulse = new Vectors2D(0.0, 10.0);
        Vectors2D contactPoint = new Vectors2D(5.0, 0.0);

        body.applyLinearImpulse(impulse, contactPoint);

        // Linear velocity should change
        double expectedVelY = 10.0 * body.getInvMass();
        assertEquals(expectedVelY, body.getVelocity().y, DELTA);

        // Angular velocity should change: ω += invI * (r × impulse)
        // (5, 0) × (0, 10) = 50
        double expectedAngularVel = body.getInvI() * 50.0;
        assertEquals(expectedAngularVel, body.getAngularVelocity(), DELTA);
    }

    @Test
    public void testApplyLinearImpulseToCentre() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(1.0);

        Vectors2D impulse = new Vectors2D(20.0, 10.0);
        body.applyLinearImpulseToCentre(impulse);

        double expectedVelX = 20.0 * body.getInvMass();
        double expectedVelY = 10.0 * body.getInvMass();

        assertEquals(expectedVelX, body.getVelocity().x, DELTA);
        assertEquals(expectedVelY, body.getVelocity().y, DELTA);
        assertEquals(0.0, body.getAngularVelocity(), DELTA);
    }

    @Test
    public void testApplyLinearImpulse_ToStaticBody() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(0.0); // Static body

        Vectors2D impulse = new Vectors2D(100.0, 100.0);
        body.applyLinearImpulseToCentre(impulse);

        // Static body should not move (invMass = 0)
        assertEquals(0.0, body.getVelocity().x, DELTA);
        assertEquals(0.0, body.getVelocity().y, DELTA);
    }

    @Test
    public void testForce_Accumulation() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.applyForce(new Vectors2D(10.0, 5.0), new Vectors2D(1.0, 0.0));
        body.applyForce(new Vectors2D(5.0, 10.0), new Vectors2D(-1.0, 0.0));

        // Forces should add up
        assertEquals(15.0, body.getForce().x, DELTA);
        assertEquals(15.0, body.getForce().y, DELTA);

        // Torques should add: (1,0) × (10,5) + (-1,0) × (5,10) = 5 - 10 = -5
        assertEquals(-5.0, body.getTorque(), DELTA);
    }

    @Test
    public void testImpulse_MultipleApplications() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(1.0);

        body.applyLinearImpulseToCentre(new Vectors2D(10.0, 0.0));
        double vel1 = body.getVelocity().x;

        body.applyLinearImpulseToCentre(new Vectors2D(10.0, 0.0));
        double vel2 = body.getVelocity().x;

        // Second impulse should add to velocity
        assertTrue(vel2 > vel1);
        assertEquals(vel1 * 2, vel2, DELTA);
    }

    @Test
    public void testForce_NegativeValues() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.applyForceToCentre(new Vectors2D(-50.0, -25.0));

        assertEquals(-50.0, body.getForce().x, DELTA);
        assertEquals(-25.0, body.getForce().y, DELTA);
    }

    // ===== MASS & INERTIA TESTS =====

    @Test
    public void testSetDensity_Positive() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0.0, 0.0);

        body.setDensity(2.5);

        double expectedMass = StrictMath.PI * 25.0 * 2.5;
        assertEquals(expectedMass, body.getMass(), DELTA);
        assertTrue(body.getInvMass() > 0);
        assertEquals(1.0 / expectedMass, body.getInvMass(), DELTA);
    }

    @Test
    public void testSetDensity_Zero() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setDensity(0.0);

        // Should become static body
        assertEquals(0.0, body.getMass(), DELTA);
        assertEquals(0.0, body.getInvMass(), DELTA);
        assertEquals(0.0, body.getI(), DELTA);
        assertEquals(0.0, body.getInvI(), DELTA);
    }

    @Test
    public void testSetDensity_Negative() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setDensity(-1.0);

        // Negative density should create static body
        assertEquals(0.0, body.getMass(), DELTA);
        assertEquals(0.0, body.getInvMass(), DELTA);
        assertEquals(0.0, body.getI(), DELTA);
        assertEquals(0.0, body.getInvI(), DELTA);
    }

    @Test
    public void testSetDensity_VeryLarge() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0.0, 0.0);

        body.setDensity(10000.0);

        double expectedMass = StrictMath.PI * 25.0 * 10000.0;
        assertEquals(expectedMass, body.getMass(), DELTA);
        assertTrue(body.getMass() > 100000);
    }

    @Test
    public void testSetDensity_VerySmall() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0.0, 0.0);

        body.setDensity(0.001);

        double expectedMass = StrictMath.PI * 25.0 * 0.001;
        assertEquals(expectedMass, body.getMass(), DELTA);
        assertTrue(body.getMass() > 0);
        assertTrue(body.getInvMass() > 0);
    }

    @Test
    public void testInvMassConsistency() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(2.0);

        // invMass should be exactly 1/mass
        assertEquals(1.0, body.getMass() * body.getInvMass(), DELTA);
    }

    @Test
    public void testInvIConsistency() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(2.0);

        // invI should be exactly 1/I
        assertEquals(1.0, body.getI() * body.getInvI(), DELTA);
    }

    @Test
    public void testDensityChange_UpdatesMassAndInertia() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0.0, 0.0);

        body.setDensity(1.0);
        double mass1 = body.getMass();
        double I1 = body.getI();

        body.setDensity(3.0);
        double mass2 = body.getMass();
        double I2 = body.getI();

        // Mass and inertia should triple
        assertEquals(3.0 * mass1, mass2, DELTA);
        assertEquals(3.0 * I1, I2, DELTA);
    }

    @Test
    public void testMassInertiaForCircle() {
        Circle circle = new Circle(10.0);
        Body body = new Body(circle, 0.0, 0.0);
        body.setDensity(1.0);

        double expectedMass = StrictMath.PI * 100.0;
        double expectedI = 0.5 * expectedMass * 100.0;

        assertEquals(expectedMass, body.getMass(), DELTA);
        assertEquals(expectedI, body.getI(), DELTA);
    }

    @Test
    public void testMassInertiaForRectangle() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0.0, 0.0);
        body.setDensity(1.0);

        // Rectangle area = (2*10) * (2*5) = 200 (actual measured area)
        double expectedMass = 200.0;
        assertEquals(expectedMass, body.getMass(), DELTA);
        assertTrue(body.getI() > 0);
    }

    // ===== ORIENTATION TESTS =====

    @Test
    public void testSetOrientation_Zero() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setOrientation(0.0);

        assertEquals(0.0, body.getOrientation(), DELTA);
    }

    @Test
    public void testSetOrientation_PositiveAngle() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setOrientation(StrictMath.PI / 4);

        assertEquals(StrictMath.PI / 4, body.getOrientation(), DELTA);
    }

    @Test
    public void testSetOrientation_NegativeAngle() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setOrientation(-StrictMath.PI / 2);

        assertEquals(-StrictMath.PI / 2, body.getOrientation(), DELTA);
    }

    @Test
    public void testSetOrientation_LargeAngle() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setOrientation(10 * StrictMath.PI);

        assertEquals(10 * StrictMath.PI, body.getOrientation(), DELTA);
    }

    @Test
    public void testSetOrientation_UpdatesAABB() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0.0, 0.0);

        double minX1 = body.getAabb().getMin().x;
        double maxX1 = body.getAabb().getMax().x;

        // Rotate 45 degrees
        body.setOrientation(StrictMath.PI / 4);

        double minX2 = body.getAabb().getMin().x;
        double maxX2 = body.getAabb().getMax().x;

        // AABB should change after rotation
        assertNotEquals(minX1, minX2, DELTA);
        assertNotEquals(maxX1, maxX2, DELTA);
    }

    @Test
    public void testOrientation_FullRotation() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setOrientation(2 * StrictMath.PI);

        assertEquals(2 * StrictMath.PI, body.getOrientation(), DELTA);
    }

    @Test
    public void testOrientation_IncrementalRotation() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setOrientation(StrictMath.PI / 6);
        body.setOrientation(body.getOrientation() + StrictMath.PI / 6);
        body.setOrientation(body.getOrientation() + StrictMath.PI / 6);

        assertEquals(StrictMath.PI / 2, body.getOrientation(), DELTA);
    }

    @Test
    public void testOrientation_VeryLargeAngle() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        // Test that very large angles don't cause issues
        body.setOrientation(1000.0);

        assertEquals(1000.0, body.getOrientation(), DELTA);
    }

    // ===== STATIC BODY TESTS =====

    @Test
    public void testStaticBody_ZeroDensity() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(0.0);

        assertTrue(body.getMass() == 0.0);
        assertTrue(body.getInvMass() == 0.0);
        assertTrue(body.getI() == 0.0);
        assertTrue(body.getInvI() == 0.0);
    }

    @Test
    public void testStaticBody_NoVelocityFromImpulse() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(0.0);

        body.applyLinearImpulseToCentre(new Vectors2D(1000.0, 1000.0));

        // Should not move
        assertEquals(0.0, body.getVelocity().x, DELTA);
        assertEquals(0.0, body.getVelocity().y, DELTA);
    }

    @Test
    public void testStaticBody_NoAngularVelocityFromImpulse() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(0.0);

        body.applyLinearImpulse(new Vectors2D(0.0, 100.0), new Vectors2D(5.0, 0.0));

        // Should not rotate
        assertEquals(0.0, body.getAngularVelocity(), DELTA);
    }

    @Test
    public void testStaticBody_CanAcceptForce() {
        // Static bodies can have forces applied, but they won't move in world simulation
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(0.0);

        body.applyForceToCentre(new Vectors2D(100.0, 50.0));

        // Force should be stored (even though it won't cause movement)
        assertEquals(100.0, body.getForce().x, DELTA);
        assertEquals(50.0, body.getForce().y, DELTA);
    }

    @Test
    public void testDynamicToStatic() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(1.0);

        assertTrue(body.getMass() > 0);
        assertTrue(body.getInvMass() > 0);

        // Convert to static
        body.setDensity(0.0);

        assertEquals(0.0, body.getMass(), DELTA);
        assertEquals(0.0, body.getInvMass(), DELTA);
    }

    @Test
    public void testStaticToDynamic() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(0.0);

        assertEquals(0.0, body.getMass(), DELTA);

        // Convert to dynamic
        body.setDensity(1.0);

        assertTrue(body.getMass() > 0);
        assertTrue(body.getInvMass() > 0);
    }

    @Test
    public void testStaticBody_PositionCanBeSet() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(0.0);

        body.setPosition(new Vectors2D(100.0, 200.0));

        assertEquals(100.0, body.getPosition().x, DELTA);
        assertEquals(200.0, body.getPosition().y, DELTA);
    }

    @Test
    public void testStaticBody_OrientationCanBeSet() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);
        body.setDensity(0.0);

        body.setOrientation(StrictMath.PI / 2);

        assertEquals(StrictMath.PI / 2, body.getOrientation(), DELTA);
    }

    // ===== FLAGS & PROPERTIES TESTS =====

    @Test
    public void testAffectedByGravity_Default() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        assertTrue(body.isAffectedByGravity());
    }

    @Test
    public void testAffectedByGravity_SetFalse() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setAffectedByGravity(false);

        assertFalse(body.isAffectedByGravity());
    }

    @Test
    public void testAffectedByGravity_Toggle() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setAffectedByGravity(false);
        assertFalse(body.isAffectedByGravity());

        body.setAffectedByGravity(true);
        assertTrue(body.isAffectedByGravity());
    }

    @Test
    public void testParticle_Default() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        assertFalse(body.isParticle());
    }

    @Test
    public void testParticle_SetTrue() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        body.setParticle(true);

        assertTrue(body.isParticle());
    }

    @Test
    public void testFrictionCoefficients_Range() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        // Test zero friction
        body.setStaticFriction(0.0);
        body.setDynamicFriction(0.0);
        assertEquals(0.0, body.getStaticFriction(), DELTA);
        assertEquals(0.0, body.getDynamicFriction(), DELTA);

        // Test high friction
        body.setStaticFriction(1.0);
        body.setDynamicFriction(0.8);
        assertEquals(1.0, body.getStaticFriction(), DELTA);
        assertEquals(0.8, body.getDynamicFriction(), DELTA);
    }

    @Test
    public void testRestitution_Range() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        // Test perfectly inelastic (no bounce)
        body.setRestitution(0.0);
        assertEquals(0.0, body.getRestitution(), DELTA);

        // Test perfectly elastic (full bounce)
        body.setRestitution(1.0);
        assertEquals(1.0, body.getRestitution(), DELTA);

        // Test partial restitution
        body.setRestitution(0.6);
        assertEquals(0.6, body.getRestitution(), DELTA);
    }

    @Test
    public void testDampening_Range() {
        Body body = new Body(new Circle(5.0), 0.0, 0.0);

        // Test no dampening
        assertEquals(0.0, body.getLinearDampening(), DELTA);
        assertEquals(0.0, body.getAngularDampening(), DELTA);

        // Test various dampening values
        body.setLinearDampening(0.1);
        body.setAngularDampening(0.05);
        assertEquals(0.1, body.getLinearDampening(), DELTA);
        assertEquals(0.05, body.getAngularDampening(), DELTA);

        // Test higher dampening
        body.setLinearDampening(1.0);
        body.setAngularDampening(0.5);
        assertEquals(1.0, body.getLinearDampening(), DELTA);
        assertEquals(0.5, body.getAngularDampening(), DELTA);
    }
}
