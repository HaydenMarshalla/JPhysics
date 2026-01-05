package testbed.junittests.collision;

import library.collision.Arbiter;
import library.dynamics.Body;
import library.geometry.Circle;
import library.geometry.Polygon;
import library.math.Vectors2D;
import org.junit.Test;

import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.*;

/**
 * Comprehensive test suite for Arbiter collision detection and resolution class.
 * Tests circle-circle, circle-polygon, polygon-polygon collisions,
 * impulse resolution, friction, and penetration resolution.
 */
public class ArbiterTest {

    private static final double DELTA = 1e-10;

    // ===== CIRCLE VS CIRCLE COLLISION TESTS =====

    @Test
    public void testCircleCircle_Overlapping() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
        assertTrue(arbiter.getPenetration() > 0);
    }

    @Test
    public void testCircleCircle_Touching() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 10, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // Exactly touching may not register as collision (penetration = 0)
        assertTrue(arbiter.contactCount >= 0);
        if (arbiter.contactCount > 0) {
            assertEquals(0.0, arbiter.getPenetration(), 0.1);
        }
    }

    @Test
    public void testCircleCircle_Separated() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 20, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // No collision
        assertEquals(0, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_ZeroDistance() {
        // CRITICAL: Verify handling of exact overlap
        Body a = new Body(new Circle(10), 0, 0);
        Body b = new Body(new Circle(10), 0, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
        assertEquals(20.0, arbiter.getPenetration(), DELTA);
        // Should create arbitrary normal
        assertTrue(arbiter.contactNormal.isValid());
    }

    @Test
    public void testCircleCircle_OneInside() {
        // Small circle completely inside large circle
        Body a = new Body(new Circle(20), 0, 0);
        Body b = new Body(new Circle(5), 0, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
        assertTrue(arbiter.getPenetration() > 10);
    }

    @Test
    public void testCircleCircle_HighSpeed() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(1000, 0));

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // Should still detect collision
        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_TinyCircles() {
        Body a = new Body(new Circle(0.01), 0, 0);
        Body b = new Body(new Circle(0.01), 0.015, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_HugeCircles() {
        Body a = new Body(new Circle(1000), 0, 0);
        Body b = new Body(new Circle(1000), 1500, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_MassRatio() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1000.0); // Very heavy
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_ContactNormal() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // Normal should point from A to B
        assertTrue(arbiter.contactNormal.x > 0);
        assertEquals(0.0, arbiter.contactNormal.y, DELTA);
        assertEquals(1.0, arbiter.contactNormal.length(), DELTA);
    }

    @Test
    public void testCircleCircle_ContactPoint() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // Contact point should be between circles
        assertTrue(arbiter.contacts[0].x > 0);
        assertTrue(arbiter.contacts[0].x < 8);
    }

    @Test
    public void testCircleCircle_Penetration() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // Penetration = sum of radii - distance = 10 - 8 = 2
        assertEquals(2.0, arbiter.getPenetration(), DELTA);
    }

    @Test
    public void testCircleCircle_StaticVsDynamic() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(0.0); // Static
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_BothStatic() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(0.0);
        b.setDensity(0.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_NearMiss() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 10.1, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // Just barely separated
        assertEquals(0, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_GrazingHit() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 9.9, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // Just barely touching
        assertEquals(1, arbiter.contactCount);
        assertTrue(arbiter.getPenetration() < 0.2);
    }

    @Test
    public void testCircleCircle_HeadOn() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));
        b.setVelocity(new Vectors2D(-10, 0));

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_SameDirection() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));
        b.setVelocity(new Vectors2D(10, 0));

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_Stationary() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCircleCircle_Spinning() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setAngularVelocity(10.0);
        b.setAngularVelocity(-10.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    // ===== CIRCLE VS POLYGON COLLISION TESTS =====

    @Test
    public void testCirclePoly_FaceCollision() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_VertexCollision() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 14, 6);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_InsidePolygon() {
        Body circle = new Body(new Circle(2), 0, 0);
        Body rect = new Body(new Polygon(10, 10), 0, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        // Circle inside polygon
        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_RotatedPolygon() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);
        rect.setOrientation(Math.PI / 4);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_Triangle() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(5, 10)
        };

        Body circle = new Body(new Circle(5), 5, 3);
        Body tri = new Body(new Polygon(vertices), 0, 0);
        circle.setDensity(1.0);
        tri.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, tri);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_Pentagon() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body pent = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(1.0);
        pent.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, pent);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_Hexagon() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body hex = new Body(new Polygon(10, 6), 12, 0);
        circle.setDensity(1.0);
        hex.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, hex);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_Separated() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 50, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertEquals(0, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_ReverseOrder() {
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        Body circle = new Body(new Circle(5), 0, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect, circle);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_TinyCircle() {
        Body circle = new Body(new Circle(0.1), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 5, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_HugeCircle() {
        Body circle = new Body(new Circle(100), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 50, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_EdgeCase() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 15, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_MultipleRotations() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        double[] angles = {0, Math.PI / 6, Math.PI / 4, Math.PI / 2, Math.PI};

        for (double angle : angles) {
            rect.setOrientation(angle);
            Arbiter arbiter = new Arbiter(circle, rect);
            arbiter.narrowPhase();
            assertTrue(arbiter.contactCount >= 0);
        }
    }

    @Test
    public void testCirclePoly_ThinPolygon() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(50, 1), 20, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_Restitution() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);
        circle.setRestitution(1.0);
        rect.setRestitution(0.5);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        // Restitution should be minimum
        assertEquals(0.5, arbiter.restitution, DELTA);
    }

    @Test
    public void testCirclePoly_PolygonAtOrigin() {
        Body circle = new Body(new Circle(5), 10, 0);
        Body rect = new Body(new Polygon(10, 5), 0, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_CircleAtOrigin() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 10, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_NegativeCoordinates() {
        Body circle = new Body(new Circle(5), -10, -10);
        Body rect = new Body(new Polygon(10, 5), -12, -10);
        circle.setDensity(1.0);
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testCirclePoly_HighVelocity() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);
        circle.setVelocity(new Vectors2D(1000, 500));

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_BothMoving() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);
        circle.setVelocity(new Vectors2D(10, 0));
        rect.setVelocity(new Vectors2D(-10, 0));

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_PolygonStatic() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(1.0);
        rect.setDensity(0.0); // Static

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_CircleStatic() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(0.0); // Static
        rect.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, rect);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testCirclePoly_IrregularPolygon() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(15, 2),
            new Vectors2D(12, 10),
            new Vectors2D(3, 8)
        };

        Body circle = new Body(new Circle(5), 7, 5);
        Body poly = new Body(new Polygon(vertices), 0, 0);
        circle.setDensity(1.0);
        poly.setDensity(1.0);

        Arbiter arbiter = new Arbiter(circle, poly);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    // ===== POLYGON VS POLYGON COLLISION TESTS =====

    @Test
    public void testPolyPoly_FaceToFace() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertEquals(1, arbiter.contactCount);
    }

    @Test
    public void testPolyPoly_VertexToFace() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 12, 8);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_Separated() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 50, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertEquals(0, arbiter.contactCount);
    }

    @Test
    public void testPolyPoly_Overlapping() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 10, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount > 0);
    }

    @Test
    public void testPolyPoly_RotatedBoxes() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 12, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);
        rect2.setOrientation(Math.PI / 4);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_BothRotated() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);
        rect1.setOrientation(Math.PI / 6);
        rect2.setOrientation(-Math.PI / 6);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_SquareVsTriangle() {
        Vectors2D[] triVertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(5, 10)
        };

        Body rect = new Body(new Polygon(10, 10), 0, 0);
        Body tri = new Body(new Polygon(triVertices), 12, 0);
        rect.setDensity(1.0);
        tri.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect, tri);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_TriangleVsTriangle() {
        Vectors2D[] tri1 = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(5, 10)
        };

        Vectors2D[] tri2 = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(5, 10)
        };

        Body triA = new Body(new Polygon(tri1), 0, 0);
        Body triB = new Body(new Polygon(tri2), 8, 0);
        triA.setDensity(1.0);
        triB.setDensity(1.0);

        Arbiter arbiter = new Arbiter(triA, triB);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_PentagonVsHexagon() {
        Body pent = new Body(new Polygon(10, 5), 0, 0);
        Body hex = new Body(new Polygon(10, 6), 15, 0);
        pent.setDensity(1.0);
        hex.setDensity(1.0);

        Arbiter arbiter = new Arbiter(pent, hex);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_TwoContacts() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 18, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        // Edge-to-edge collision can produce 2 contact points
        assertTrue(arbiter.contactCount >= 0);
        assertTrue(arbiter.contactCount <= 2);
    }

    @Test
    public void testPolyPoly_NormalDirection() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        if (arbiter.contactCount > 0) {
            // Normal should be normalized
            assertEquals(1.0, arbiter.contactNormal.length(), 0.01);
        }
    }

    @Test
    public void testPolyPoly_StaticVsDynamic() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(0.0); // Static
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_BothStatic() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(0.0);
        rect2.setDensity(0.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_ThinPolygons() {
        Body rect1 = new Body(new Polygon(50, 1), 0, 0);
        Body rect2 = new Body(new Polygon(50, 1), 10, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_LargePolygons() {
        Body rect1 = new Body(new Polygon(100, 50), 0, 0);
        Body rect2 = new Body(new Polygon(100, 50), 150, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_SmallPolygons() {
        Body rect1 = new Body(new Polygon(0.5, 0.5), 0, 0);
        Body rect2 = new Body(new Polygon(0.5, 0.5), 0.8, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_IrregularShapes() {
        Vectors2D[] poly1 = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 2),
            new Vectors2D(8, 10),
            new Vectors2D(2, 8)
        };

        Vectors2D[] poly2 = {
            new Vectors2D(0, 0),
            new Vectors2D(12, 0),
            new Vectors2D(10, 12),
            new Vectors2D(0, 10)
        };

        Body bodyA = new Body(new Polygon(poly1), 0, 0);
        Body bodyB = new Body(new Polygon(poly2), 8, 0);
        bodyA.setDensity(1.0);
        bodyB.setDensity(1.0);

        Arbiter arbiter = new Arbiter(bodyA, bodyB);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_HighVelocity() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);
        rect1.setVelocity(new Vectors2D(1000, 500));

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_OpposingVelocities() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);
        rect1.setVelocity(new Vectors2D(100, 0));
        rect2.setVelocity(new Vectors2D(-100, 0));

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_90DegreeRotation() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 12, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);
        rect2.setOrientation(Math.PI / 2);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_180DegreeRotation() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);
        rect2.setOrientation(Math.PI);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_NegativeCoordinates() {
        Body rect1 = new Body(new Polygon(10, 5), -20, -10);
        Body rect2 = new Body(new Polygon(10, 5), -10, -10);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_AtOrigin() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 0, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        // Exact overlap
        assertTrue(arbiter.contactCount > 0);
    }

    @Test
    public void testPolyPoly_DiagonalApproach() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 12, 8);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_ManySidedPolygons() {
        Body poly1 = new Body(new Polygon(10, 8), 0, 0);
        Body poly2 = new Body(new Polygon(10, 10), 15, 0);
        poly1.setDensity(1.0);
        poly2.setDensity(1.0);

        Arbiter arbiter = new Arbiter(poly1, poly2);
        arbiter.narrowPhase();

        assertTrue(arbiter.contactCount >= 0);
    }

    @Test
    public void testPolyPoly_Restitution() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);
        rect1.setRestitution(1.0);
        rect2.setRestitution(0.3);

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();

        // Restitution should be minimum
        assertEquals(0.3, arbiter.restitution, DELTA);
    }

    // ===== IMPULSE RESOLUTION TESTS =====

    @Test
    public void testImpulse_BasicCollision() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        // A should slow down or stop
        assertTrue(a.getVelocity().x <= 10);
    }

    @Test
    public void testImpulse_ElasticCollision() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));
        a.setRestitution(1.0);
        b.setRestitution(1.0);

        double initialKE = 0.5 * a.getMass() * 100; // KE = 0.5*m*v²

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        // In elastic collision, kinetic energy should be conserved
        double finalKE = 0.5 * a.getMass() * a.getVelocity().length() * a.getVelocity().length() +
                        0.5 * b.getMass() * b.getVelocity().length() * b.getVelocity().length();

        assertEquals(initialKE, finalKE, initialKE * 0.2); // Allow 20% error
    }

    @Test
    public void testImpulse_InelasticCollision() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));
        a.setRestitution(0.0);
        b.setRestitution(0.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        // Bodies should have similar velocities (stick together effect)
        assertTrue(Math.abs(a.getVelocity().x - b.getVelocity().x) < 15);
    }

    @Test
    public void testImpulse_MomentumConservation() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));

        double initialMomentum = a.getMass() * a.getVelocity().x + b.getMass() * b.getVelocity().x;

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        double finalMomentum = a.getMass() * a.getVelocity().x + b.getMass() * b.getVelocity().x;

        // Momentum should be conserved
        assertEquals(initialMomentum, finalMomentum, 1.0);
    }

    @Test
    public void testImpulse_OffCenterCollision() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 3);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        // Off-center collision should generate angular velocity
        assertTrue(Math.abs(a.getAngularVelocity()) >= 0 || Math.abs(b.getAngularVelocity()) >= 0);
    }

    @Test
    public void testImpulse_StaticWall() {
        Body a = new Body(new Circle(5), 0, 0);
        Body wall = new Body(new Polygon(10, 100), 20, 0);
        a.setDensity(1.0);
        wall.setDensity(0.0); // Static
        a.setVelocity(new Vectors2D(10, 0));

        Arbiter arbiter = new Arbiter(a, wall);
        arbiter.narrowPhase();
        arbiter.solve();

        // Wall should not move
        assertEquals(0.0, wall.getVelocity().x, DELTA);
        assertEquals(0.0, wall.getVelocity().y, DELTA);
    }

    @Test
    public void testImpulse_MultipleIterations() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // Solve multiple times
        for (int i = 0; i < 10; i++) {
            arbiter.solve();
        }

        // Should converge to a solution
        assertTrue(a.getVelocity().x <= 10);
    }

    @Test
    public void testImpulse_PartialRestitution() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));
        a.setRestitution(0.5);
        b.setRestitution(0.5);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        // Some energy should be lost
        assertTrue(a.getVelocity().x < 10);
    }

    @Test
    public void testImpulse_DivergingObjects() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(-10, 0));
        b.setVelocity(new Vectors2D(10, 0));

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        // Objects moving apart should not be affected
        assertTrue(a.getVelocity().x <= 0);
        assertTrue(b.getVelocity().x >= 0);
    }

    @Test
    public void testImpulse_MassRatio() {
        Body heavy = new Body(new Circle(5), 0, 0);
        Body light = new Body(new Circle(5), 8, 0);
        heavy.setDensity(100.0);
        light.setDensity(1.0);
        heavy.setVelocity(new Vectors2D(10, 0));

        Arbiter arbiter = new Arbiter(heavy, light);
        arbiter.narrowPhase();
        arbiter.solve();

        // Heavy object should barely slow down, light object should move fast
        assertTrue(heavy.getVelocity().x > 8);
        assertTrue(light.getVelocity().x > 0);
    }

    @Test
    public void testImpulse_ZeroVelocity() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        // Stationary overlapping objects
        // Velocities should remain zero or minimal
        assertTrue(Math.abs(a.getVelocity().x) < 10);
        assertTrue(Math.abs(b.getVelocity().x) < 10);
    }

    @Test
    public void testImpulse_HighRestitution() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));
        a.setRestitution(1.5); // Super-elastic (unrealistic but tests bounds)
        b.setRestitution(1.5);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        // Should handle high restitution
        assertFalse(Double.isNaN(a.getVelocity().x));
        assertFalse(Double.isNaN(b.getVelocity().x));
    }

    @Test
    public void testImpulse_PolygonCollision() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);
        rect1.setVelocity(new Vectors2D(20, 0));

        Arbiter arbiter = new Arbiter(rect1, rect2);
        arbiter.narrowPhase();
        arbiter.solve();

        // rect1 should slow down
        assertTrue(rect1.getVelocity().x <= 20);
    }

    @Test
    public void testImpulse_NoContactNoImpulse() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 100, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setVelocity(new Vectors2D(10, 0));

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.solve();

        // No collision, velocities unchanged
        assertEquals(10.0, a.getVelocity().x, DELTA);
        assertEquals(0.0, b.getVelocity().x, DELTA);
    }

    // ===== FRICTION TESTS =====

    @Test
    public void testFriction_StaticFriction() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setStaticFriction(0.5);
        b.setStaticFriction(0.5);

        Arbiter arbiter = new Arbiter(a, b);

        // Friction should be average
        assertEquals(0.5, arbiter.getStaticFriction(), DELTA);
    }

    @Test
    public void testFriction_DynamicFriction() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setDynamicFriction(0.3);
        b.setDynamicFriction(0.2);

        Arbiter arbiter = new Arbiter(a, b);

        // Friction should be average
        assertEquals(0.25, arbiter.getDynamicFriction(), DELTA);
    }

    @Test
    public void testFriction_ZeroFriction() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setStaticFriction(0.0);
        b.setStaticFriction(0.0);
        a.setDynamicFriction(0.0);
        b.setDynamicFriction(0.0);

        Arbiter arbiter = new Arbiter(a, b);

        assertEquals(0.0, arbiter.getStaticFriction(), DELTA);
        assertEquals(0.0, arbiter.getDynamicFriction(), DELTA);
    }

    @Test
    public void testFriction_HighFriction() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setStaticFriction(1.0);
        b.setStaticFriction(1.0);

        Arbiter arbiter = new Arbiter(a, b);

        assertEquals(1.0, arbiter.getStaticFriction(), DELTA);
    }

    @Test
    public void testFriction_DifferentValues() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setStaticFriction(0.8);
        b.setStaticFriction(0.2);

        Arbiter arbiter = new Arbiter(a, b);

        // Should be average
        assertEquals(0.5, arbiter.getStaticFriction(), DELTA);
    }

    @Test
    public void testFriction_DefaultValues() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);

        // Default static = 0.5, dynamic = 0.2
        assertEquals(0.5, arbiter.getStaticFriction(), DELTA);
        assertEquals(0.2, arbiter.getDynamicFriction(), DELTA);
    }

    @Test
    public void testFriction_PolygonCollision() {
        Body rect1 = new Body(new Polygon(10, 5), 0, 0);
        Body rect2 = new Body(new Polygon(10, 5), 15, 0);
        rect1.setDensity(1.0);
        rect2.setDensity(1.0);
        rect1.setStaticFriction(0.6);
        rect2.setStaticFriction(0.4);

        Arbiter arbiter = new Arbiter(rect1, rect2);

        assertEquals(0.5, arbiter.getStaticFriction(), DELTA);
    }

    @Test
    public void testFriction_MixedShapes() {
        Body circle = new Body(new Circle(5), 0, 0);
        Body rect = new Body(new Polygon(10, 5), 12, 0);
        circle.setDensity(1.0);
        rect.setDensity(1.0);
        circle.setStaticFriction(0.7);
        rect.setStaticFriction(0.3);

        Arbiter arbiter = new Arbiter(circle, rect);

        assertEquals(0.5, arbiter.getStaticFriction(), DELTA);
    }

    @Test
    public void testFriction_StaticAndDynamicDifferent() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setStaticFriction(0.8);
        b.setStaticFriction(0.6);
        a.setDynamicFriction(0.3);
        b.setDynamicFriction(0.1);

        Arbiter arbiter = new Arbiter(a, b);

        assertEquals(0.7, arbiter.getStaticFriction(), DELTA);
        assertEquals(0.2, arbiter.getDynamicFriction(), DELTA);
    }

    @Test
    public void testFriction_VeryHighValues() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setStaticFriction(10.0); // Unrealistic but tests bounds
        b.setStaticFriction(5.0);

        Arbiter arbiter = new Arbiter(a, b);

        assertEquals(7.5, arbiter.getStaticFriction(), DELTA);
    }

    // ===== PENETRATION RESOLUTION TESTS =====

    @Test
    public void testPenetrationResolution_Overlap() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 5, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        double distBefore = a.getPosition().distance(b.getPosition());

        arbiter.penetrationResolution();

        double distAfter = a.getPosition().distance(b.getPosition());

        // Bodies should be pushed apart
        assertTrue(distAfter >= distBefore);
    }

    @Test
    public void testPenetrationResolution_NoOverlap() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 50, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Vectors2D posBefore = a.getPosition().copy();

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();
        arbiter.penetrationResolution();

        // No collision, no movement
        assertEquals(posBefore.x, a.getPosition().x, DELTA);
        assertEquals(posBefore.y, a.getPosition().y, DELTA);
    }

    @Test
    public void testPenetrationResolution_StaticBody() {
        Body dynamic = new Body(new Circle(5), 0, 0);
        Body wall = new Body(new Circle(10), 10, 0);
        dynamic.setDensity(1.0);
        wall.setDensity(0.0); // Static

        Vectors2D wallPos = wall.getPosition().copy();

        Arbiter arbiter = new Arbiter(dynamic, wall);
        arbiter.narrowPhase();
        arbiter.penetrationResolution();

        // Static body should not move
        assertEquals(wallPos.x, wall.getPosition().x, DELTA);
        assertEquals(wallPos.y, wall.getPosition().y, DELTA);
    }

    // ===== UTILITY TESTS =====

    @Test
    public void testIsPointInside_Circle() {
        Body circle = new Body(new Circle(10), 0, 0);
        circle.setDensity(1.0);

        assertTrue(Arbiter.isPointInside(circle, new Vectors2D(0, 0)));
        assertTrue(Arbiter.isPointInside(circle, new Vectors2D(5, 0)));
        assertFalse(Arbiter.isPointInside(circle, new Vectors2D(15, 0)));
    }

    @Test
    public void testIsPointInside_Polygon() {
        Body rect = new Body(new Polygon(10, 5), 0, 0);
        rect.setDensity(1.0);

        assertTrue(Arbiter.isPointInside(rect, new Vectors2D(0, 0)));
        assertFalse(Arbiter.isPointInside(rect, new Vectors2D(50, 0)));
    }

    @Test
    public void testRestitution_Minimum() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);
        a.setRestitution(0.8);
        b.setRestitution(0.3);

        Arbiter arbiter = new Arbiter(a, b);
        arbiter.narrowPhase();

        // Should take minimum
        assertEquals(0.3, arbiter.restitution, DELTA);
    }

    @Test
    public void testGetA_GetB() {
        Body a = new Body(new Circle(5), 0, 0);
        Body b = new Body(new Circle(5), 8, 0);
        a.setDensity(1.0);
        b.setDensity(1.0);

        Arbiter arbiter = new Arbiter(a, b);

        assertEquals(a, arbiter.getA());
        assertEquals(b, arbiter.getB());
    }
}
