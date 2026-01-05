package testbed.junittests.geometry;

import library.dynamics.Body;
import library.geometry.Circle;
import library.math.Vectors2D;
import org.junit.Test;

import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.*;

/**
 * Comprehensive test suite for Circle geometry class.
 * Tests mass calculation, inertia calculation (including bug fix verification),
 * AABB generation, and edge cases.
 */
public class CircleTest {

    private static final double DELTA = 1e-10;

    // ===== MASS CALCULATION TESTS =====

    @Test
    public void testMass_UnitCircle() {
        Circle circle = new Circle(1.0);
        Body body = new Body(circle, 0, 0);
        body.setDensity(1.0);

        double expectedMass = StrictMath.PI;
        assertEquals(expectedMass, body.getMass(), DELTA);
    }

    @Test
    public void testMass_Radius5Density1() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0, 0);
        body.setDensity(1.0);

        double expectedMass = StrictMath.PI * 25.0;
        assertEquals(expectedMass, body.getMass(), DELTA);
    }

    @Test
    public void testMass_VariousDensities() {
        Circle circle = new Circle(2.0);
        Body body = new Body(circle, 0, 0);

        // Test density 0.5
        body.setDensity(0.5);
        assertEquals(StrictMath.PI * 4.0 * 0.5, body.getMass(), DELTA);

        // Test density 2.0
        body.setDensity(2.0);
        assertEquals(StrictMath.PI * 4.0 * 2.0, body.getMass(), DELTA);

        // Test density 10.0
        body.setDensity(10.0);
        assertEquals(StrictMath.PI * 4.0 * 10.0, body.getMass(), DELTA);
    }

    @Test
    public void testMass_VerySmallRadius() {
        Circle circle = new Circle(0.001);
        Body body = new Body(circle, 0, 0);
        body.setDensity(1.0);

        double expectedMass = StrictMath.PI * 0.001 * 0.001;
        assertEquals(expectedMass, body.getMass(), DELTA);
    }

    @Test
    public void testMass_VeryLargeRadius() {
        Circle circle = new Circle(1000.0);
        Body body = new Body(circle, 0, 0);
        body.setDensity(1.0);

        double expectedMass = StrictMath.PI * 1000000.0;
        assertEquals(expectedMass, body.getMass(), DELTA);
    }

    @Test
    public void testMass_ZeroDensity() {
        // Zero density should create static body
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0, 0);
        body.setDensity(0.0);

        assertEquals(0.0, body.getMass(), DELTA);
        assertEquals(0.0, body.getInvMass(), DELTA);
    }

    @Test
    public void testMass_RadiusFormula() {
        // Verify mass = π * r² * density for various radii
        double[] radii = {0.5, 1.0, 2.0, 3.14, 10.0, 50.0};
        double density = 2.5;

        for (double r : radii) {
            Circle circle = new Circle(r);
            Body body = new Body(circle, 0, 0);
            body.setDensity(density);

            double expected = StrictMath.PI * r * r * density;
            assertEquals("Failed for radius " + r, expected, body.getMass(), DELTA);
        }
    }

    // ===== INERTIA CALCULATION TESTS (BUG FIX VERIFICATION) =====

    @Test
    public void testInertia_UnitCircle_BugFixed() {
        // CRITICAL: Verify bug fix I = 0.5*m*r² (not m*r²)
        Circle circle = new Circle(1.0);
        Body body = new Body(circle, 0, 0);
        body.setDensity(1.0);

        double mass = StrictMath.PI;
        double expectedInertia = 0.5 * mass * 1.0 * 1.0;

        assertEquals(expectedInertia, body.getI(), DELTA);
    }

    @Test
    public void testInertia_Radius10_BugFixed() {
        // Verify inertia formula I = 0.5*m*r²
        Circle circle = new Circle(10.0);
        Body body = new Body(circle, 0, 0);
        body.setDensity(1.0);

        double mass = StrictMath.PI * 100.0;
        double expectedInertia = 0.5 * mass * 100.0;

        assertEquals(expectedInertia, body.getI(), DELTA);
    }

    @Test
    public void testInertia_CompareToFormula() {
        // Test various radii and densities
        double[][] testCases = {
            {1.0, 1.0},   // radius, density
            {2.0, 1.0},
            {5.0, 2.0},
            {3.0, 0.5},
            {10.0, 10.0},
            {0.5, 1.0}
        };

        for (double[] testCase : testCases) {
            double radius = testCase[0];
            double density = testCase[1];

            Circle circle = new Circle(radius);
            Body body = new Body(circle, 0, 0);
            body.setDensity(density);

            double mass = StrictMath.PI * radius * radius * density;
            double expectedInertia = 0.5 * mass * radius * radius;

            assertEquals("Failed for r=" + radius + ", density=" + density,
                expectedInertia, body.getI(), DELTA);
        }
    }

    @Test
    public void testInertia_InverseMass() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0, 0);
        body.setDensity(2.0);

        double expectedInvI = 1.0 / body.getI();
        assertEquals(expectedInvI, body.getInvI(), DELTA);
    }

    @Test
    public void testInertia_ZeroDensity() {
        // Zero density should give zero inertia and invI
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0, 0);
        body.setDensity(0.0);

        assertEquals(0.0, body.getI(), DELTA);
        assertEquals(0.0, body.getInvI(), DELTA);
    }

    @Test
    public void testInertia_RelativeToMass() {
        // For same density, larger radius should have much larger inertia
        // I = 0.5*m*r² so inertia scales with r⁴
        Circle small = new Circle(1.0);
        Circle large = new Circle(2.0);

        Body bodySmall = new Body(small, 0, 0);
        Body bodyLarge = new Body(large, 0, 0);

        bodySmall.setDensity(1.0);
        bodyLarge.setDensity(1.0);

        // Large circle has 2x radius, so 4x mass and 16x inertia
        double ratio = bodyLarge.getI() / bodySmall.getI();
        assertEquals(16.0, ratio, DELTA);
    }

    // ===== AABB GENERATION TESTS =====

    @Test
    public void testAABB_UnitCircle() {
        Circle circle = new Circle(1.0);
        Body body = new Body(circle, 0, 0);

        // AABB should be square centered at origin
        assertEquals(-1.0, body.getAabb().getMin().x, DELTA);
        assertEquals(-1.0, body.getAabb().getMin().y, DELTA);
        assertEquals(1.0, body.getAabb().getMax().x, DELTA);
        assertEquals(1.0, body.getAabb().getMax().y, DELTA);
    }

    @Test
    public void testAABB_OffsetPosition() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 10.0, 20.0);

        // AABB should be offset by body position
        // Note: AABB is in local space, not world space
        assertEquals(-5.0, body.getAabb().getMin().x, DELTA);
        assertEquals(-5.0, body.getAabb().getMin().y, DELTA);
        assertEquals(5.0, body.getAabb().getMax().x, DELTA);
        assertEquals(5.0, body.getAabb().getMax().y, DELTA);
    }

    @Test
    public void testAABB_LargeRadius() {
        Circle circle = new Circle(100.0);
        Body body = new Body(circle, 0, 0);

        assertEquals(-100.0, body.getAabb().getMin().x, DELTA);
        assertEquals(-100.0, body.getAabb().getMin().y, DELTA);
        assertEquals(100.0, body.getAabb().getMax().x, DELTA);
        assertEquals(100.0, body.getAabb().getMax().y, DELTA);
    }

    @Test
    public void testAABB_SmallRadius() {
        Circle circle = new Circle(0.01);
        Body body = new Body(circle, 0, 0);

        assertEquals(-0.01, body.getAabb().getMin().x, DELTA);
        assertEquals(-0.01, body.getAabb().getMin().y, DELTA);
        assertEquals(0.01, body.getAabb().getMax().x, DELTA);
        assertEquals(0.01, body.getAabb().getMax().y, DELTA);
    }

    @Test
    public void testAABB_IsSquare() {
        // AABB of circle should always be square
        double[] radii = {0.5, 1.0, 5.0, 10.0, 50.0};

        for (double r : radii) {
            Circle circle = new Circle(r);
            Body body = new Body(circle, 0, 0);

            double width = body.getAabb().getMax().x - body.getAabb().getMin().x;
            double height = body.getAabb().getMax().y - body.getAabb().getMin().y;

            assertEquals("AABB not square for radius " + r, width, height, DELTA);
            assertEquals("AABB width incorrect for radius " + r, 2 * r, width, DELTA);
        }
    }

    @Test
    public void testAABB_Valid() {
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0, 0);

        assertTrue(body.getAabb().isValid());
        assertTrue(body.getAabb().getMin().isValid());
        assertTrue(body.getAabb().getMax().isValid());
    }

    // ===== EDGE CASE TESTS =====

    @Test
    public void testCircle_MultipleRadii() {
        // Test a range of radii to ensure formula consistency
        double[] radii = {0.1, 0.5, 1.0, 2.0, 5.0, 10.0, 25.0, 50.0, 100.0};

        for (double r : radii) {
            Circle circle = new Circle(r);
            Body body = new Body(circle, 0, 0);
            body.setDensity(1.0);

            // Check mass
            double expectedMass = StrictMath.PI * r * r;
            assertEquals("Mass failed for r=" + r, expectedMass, body.getMass(), DELTA);

            // Check inertia
            double expectedI = 0.5 * expectedMass * r * r;
            assertEquals("Inertia failed for r=" + r, expectedI, body.getI(), DELTA);

            // Check AABB bounds
            assertEquals("AABB min failed for r=" + r, -r, body.getAabb().getMin().x, DELTA);
            assertEquals("AABB max failed for r=" + r, r, body.getAabb().getMax().x, DELTA);
        }
    }

    @Test
    public void testCircle_DensityChange() {
        // Changing density should recalculate mass and inertia
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0, 0);

        body.setDensity(1.0);
        double mass1 = body.getMass();
        double I1 = body.getI();

        body.setDensity(2.0);
        double mass2 = body.getMass();
        double I2 = body.getI();

        // Mass and inertia should double
        assertEquals(2.0 * mass1, mass2, DELTA);
        assertEquals(2.0 * I1, I2, DELTA);
    }

    @Test
    public void testCircle_InverseMassConsistency() {
        Circle circle = new Circle(3.0);
        Body body = new Body(circle, 0, 0);
        body.setDensity(1.5);

        // invMass should be exact inverse of mass
        assertEquals(1.0, body.getMass() * body.getInvMass(), DELTA);
        assertEquals(1.0, body.getI() * body.getInvI(), DELTA);
    }

    @Test
    public void testCircle_PhysicalProperties() {
        // Test that a realistic circle has reasonable properties
        Circle circle = new Circle(1.0); // 1 meter radius
        Body body = new Body(circle, 0, 0);
        body.setDensity(1000.0); // Water density (kg/m³)

        double mass = body.getMass();
        assertTrue("Mass should be positive", mass > 0);
        assertTrue("Mass should be reasonable", mass < 10000);

        double I = body.getI();
        assertTrue("Inertia should be positive", I > 0);
        assertTrue("Inertia should be less than m*r²", I < mass * 1.0);
    }

    @Test
    public void testCircle_ConstructorPosition() {
        // Verify circle creates body at specified position
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 100.0, 200.0);

        assertEquals(100.0, body.getPosition().x, DELTA);
        assertEquals(200.0, body.getPosition().y, DELTA);
    }

    @Test
    public void testCircle_ZeroAngularVelocity() {
        // New circles should have zero angular velocity
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0, 0);

        assertEquals(0.0, body.getAngularVelocity(), DELTA);
    }

    @Test
    public void testCircle_DefaultOrientation() {
        // New circles should have zero orientation
        Circle circle = new Circle(5.0);
        Body body = new Body(circle, 0, 0);

        assertEquals(0.0, body.getOrientation(), DELTA);
    }
}
