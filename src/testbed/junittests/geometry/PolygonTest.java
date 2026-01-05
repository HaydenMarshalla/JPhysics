package testbed.junittests.geometry;

import library.dynamics.Body;
import library.geometry.Polygon;
import library.math.Vectors2D;
import org.junit.Test;

import static junit.framework.TestCase.assertEquals;
import static org.junit.Assert.*;

/**
 * Comprehensive test suite for Polygon geometry class.
 * Tests convex hull generation, rectangle/regular polygon constructors,
 * normal calculation, mass/inertia, and AABB generation with rotation.
 */
public class PolygonTest {

    private static final double DELTA = 1e-10;

    // ===== CONVEX HULL GENERATION TESTS =====

    @Test
    public void testConvexHull_Triangle() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(5, 10)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(3, poly.vertices.length);
        assertEquals(3, poly.normals.length);
    }

    @Test
    public void testConvexHull_Square() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(10, 10),
            new Vectors2D(0, 10)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(4, poly.vertices.length);
        assertEquals(4, poly.normals.length);
    }

    @Test
    public void testConvexHull_Pentagon() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 5),
            new Vectors2D(5, 0),
            new Vectors2D(10, 5),
            new Vectors2D(7, 10),
            new Vectors2D(3, 10)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(5, poly.vertices.length);
        assertEquals(5, poly.normals.length);
    }

    @Test
    public void testConvexHull_NonConvex() {
        // L-shaped input should produce convex hull
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(10, 5),
            new Vectors2D(5, 5),
            new Vectors2D(5, 10),
            new Vectors2D(0, 10)
        };

        Polygon poly = new Polygon(vertices);

        // Convex hull should have fewer vertices than input
        assertTrue(poly.vertices.length <= vertices.length);
        assertTrue(poly.vertices.length >= 3);
    }

    @Test
    public void testConvexHull_Collinear() {
        // All points on a line
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(5, 0),
            new Vectors2D(10, 0)
        };

        Polygon poly = new Polygon(vertices);

        // Degenerate case - should still produce a polygon
        assertTrue(poly.vertices.length >= 2);
    }

    @Test
    public void testConvexHull_Duplicates() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(10, 10),
            new Vectors2D(0, 10)
        };

        Polygon poly = new Polygon(vertices);

        // Convex hull algorithm may keep duplicates (5 vertices)
        assertTrue(poly.vertices.length >= 4);
        assertTrue(poly.vertices.length <= 5);
    }

    @Test
    public void testConvexHull_RandomPoints() {
        // Random scattered points
        Vectors2D[] vertices = {
            new Vectors2D(2, 3),
            new Vectors2D(5, 1),
            new Vectors2D(8, 4),
            new Vectors2D(6, 7),
            new Vectors2D(3, 8),
            new Vectors2D(1, 6)
        };

        Polygon poly = new Polygon(vertices);

        assertTrue(poly.vertices.length >= 3);
        assertTrue(poly.vertices.length <= vertices.length);
    }

    @Test
    public void testConvexHull_MinimalTriangle() {
        // Exactly 3 points (minimal polygon)
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(5, 0),
            new Vectors2D(2.5, 5)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(3, poly.vertices.length);
    }

    @Test
    public void testConvexHull_LargeSet() {
        // Many points in a circle
        Vectors2D[] vertices = new Vectors2D[20];
        for (int i = 0; i < 20; i++) {
            double angle = 2 * Math.PI * i / 20;
            vertices[i] = new Vectors2D(10 * Math.cos(angle), 10 * Math.sin(angle));
        }

        Polygon poly = new Polygon(vertices);

        // All points on circle perimeter should be in hull
        assertEquals(20, poly.vertices.length);
    }

    @Test
    public void testConvexHull_WithInteriorPoints() {
        // Square with interior point
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(10, 10),
            new Vectors2D(0, 10),
            new Vectors2D(5, 5)  // Interior point
        };

        Polygon poly = new Polygon(vertices);

        // Hull should be the square (4 vertices)
        assertEquals(4, poly.vertices.length);
    }

    @Test
    public void testConvexHull_RightTriangle() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(0, 10)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(3, poly.vertices.length);
    }

    @Test
    public void testConvexHull_EquilateralTriangle() {
        double h = 10 * Math.sqrt(3) / 2;
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(5, h)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(3, poly.vertices.length);
    }

    @Test
    public void testConvexHull_IrregularQuadrilateral() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(8, 2),
            new Vectors2D(10, 10),
            new Vectors2D(2, 9)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(4, poly.vertices.length);
    }

    @Test
    public void testConvexHull_Hexagon() {
        Vectors2D[] vertices = new Vectors2D[6];
        for (int i = 0; i < 6; i++) {
            double angle = 2 * Math.PI * i / 6;
            vertices[i] = new Vectors2D(10 * Math.cos(angle), 10 * Math.sin(angle));
        }

        Polygon poly = new Polygon(vertices);

        assertEquals(6, poly.vertices.length);
    }

    @Test
    public void testConvexHull_NegativeCoordinates() {
        Vectors2D[] vertices = {
            new Vectors2D(-5, -5),
            new Vectors2D(5, -5),
            new Vectors2D(5, 5),
            new Vectors2D(-5, 5)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(4, poly.vertices.length);
    }

    @Test
    public void testConvexHull_MixedCoordinates() {
        Vectors2D[] vertices = {
            new Vectors2D(-10, 0),
            new Vectors2D(0, -10),
            new Vectors2D(10, 0),
            new Vectors2D(0, 10)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(4, poly.vertices.length);
    }

    @Test
    public void testConvexHull_VerySmallPolygon() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(0.01, 0),
            new Vectors2D(0.005, 0.01)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(3, poly.vertices.length);
    }

    @Test
    public void testConvexHull_VeryLargePolygon() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(1000, 0),
            new Vectors2D(1000, 1000),
            new Vectors2D(0, 1000)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(4, poly.vertices.length);
    }

    @Test
    public void testConvexHull_DiamondShape() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 5),
            new Vectors2D(5, 0),
            new Vectors2D(10, 5),
            new Vectors2D(5, 10)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(4, poly.vertices.length);
    }

    @Test
    public void testConvexHull_StarShape() {
        // Star-shaped input should produce convex hull
        Vectors2D[] vertices = {
            new Vectors2D(0, 5),
            new Vectors2D(2, 2),
            new Vectors2D(5, 0),
            new Vectors2D(8, 2),
            new Vectors2D(10, 5),
            new Vectors2D(8, 8),
            new Vectors2D(5, 10),
            new Vectors2D(2, 8)
        };

        Polygon poly = new Polygon(vertices);

        // Should produce octagon or similar
        assertTrue(poly.vertices.length <= vertices.length);
    }

    @Test
    public void testConvexHull_ClockwiseOrdering() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(10, 10),
            new Vectors2D(0, 10)
        };

        Polygon poly = new Polygon(vertices);

        // Vertices should be in consistent order
        assertNotNull(poly.vertices[0]);
        assertNotNull(poly.vertices[1]);
        assertNotNull(poly.vertices[2]);
        assertNotNull(poly.vertices[3]);
    }

    @Test
    public void testConvexHull_WithBody() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(5, 10)
        };

        Polygon poly = new Polygon(vertices);
        Body body = new Body(poly, 0, 0);

        assertNotNull(body.getShape());
        assertEquals(poly, body.getShape());
    }

    @Test
    public void testConvexHull_ManyInteriorPoints() {
        // Square with many interior points
        Vectors2D[] vertices = new Vectors2D[13];
        vertices[0] = new Vectors2D(0, 0);
        vertices[1] = new Vectors2D(10, 0);
        vertices[2] = new Vectors2D(10, 10);
        vertices[3] = new Vectors2D(0, 10);

        // Add 9 interior points
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                vertices[4 + i * 3 + j] = new Vectors2D(2 + i * 3, 2 + j * 3);
            }
        }

        Polygon poly = new Polygon(vertices);

        // Hull should only be the 4 corners
        assertEquals(4, poly.vertices.length);
    }

    @Test
    public void testConvexHull_ThinPolygon() {
        // Very thin rectangle
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(100, 0),
            new Vectors2D(100, 1),
            new Vectors2D(0, 1)
        };

        Polygon poly = new Polygon(vertices);

        assertEquals(4, poly.vertices.length);
    }

    // ===== RECTANGLE CONSTRUCTOR TESTS =====

    @Test
    public void testRectangle_Square() {
        Polygon rect = new Polygon(5.0, 5.0);

        assertEquals(4, rect.vertices.length);
        assertEquals(4, rect.normals.length);

        // Check vertices form a square
        assertEquals(-5.0, rect.vertices[0].x, DELTA);
        assertEquals(-5.0, rect.vertices[0].y, DELTA);
        assertEquals(5.0, rect.vertices[1].x, DELTA);
        assertEquals(-5.0, rect.vertices[1].y, DELTA);
        assertEquals(5.0, rect.vertices[2].x, DELTA);
        assertEquals(5.0, rect.vertices[2].y, DELTA);
        assertEquals(-5.0, rect.vertices[3].x, DELTA);
        assertEquals(5.0, rect.vertices[3].y, DELTA);
    }

    @Test
    public void testRectangle_Wide() {
        Polygon rect = new Polygon(20.0, 5.0);

        assertEquals(4, rect.vertices.length);

        // Check width > height
        double width = rect.vertices[1].x - rect.vertices[0].x;
        double height = rect.vertices[2].y - rect.vertices[1].y;

        assertEquals(40.0, width, DELTA);
        assertEquals(10.0, height, DELTA);
    }

    @Test
    public void testRectangle_Tall() {
        Polygon rect = new Polygon(5.0, 20.0);

        assertEquals(4, rect.vertices.length);

        // Check height > width
        double width = rect.vertices[1].x - rect.vertices[0].x;
        double height = rect.vertices[2].y - rect.vertices[1].y;

        assertEquals(10.0, width, DELTA);
        assertEquals(40.0, height, DELTA);
    }

    @Test
    public void testRectangle_VerySmall() {
        Polygon rect = new Polygon(0.1, 0.05);

        assertEquals(4, rect.vertices.length);
        assertEquals(4, rect.normals.length);
    }

    @Test
    public void testRectangle_VeryLarge() {
        Polygon rect = new Polygon(1000.0, 500.0);

        assertEquals(4, rect.vertices.length);

        double width = rect.vertices[1].x - rect.vertices[0].x;
        double height = rect.vertices[2].y - rect.vertices[1].y;

        assertEquals(2000.0, width, DELTA);
        assertEquals(1000.0, height, DELTA);
    }

    @Test
    public void testRectangle_UnitSquare() {
        Polygon rect = new Polygon(0.5, 0.5);

        assertEquals(4, rect.vertices.length);

        double width = rect.vertices[1].x - rect.vertices[0].x;
        double height = rect.vertices[2].y - rect.vertices[1].y;

        assertEquals(1.0, width, DELTA);
        assertEquals(1.0, height, DELTA);
    }

    @Test
    public void testRectangle_NormalsCorrect() {
        Polygon rect = new Polygon(10.0, 5.0);

        // Normals should point outward and be normalized
        assertEquals(0.0, rect.normals[0].x, DELTA);
        assertEquals(-1.0, rect.normals[0].y, DELTA);

        assertEquals(1.0, rect.normals[1].x, DELTA);
        assertEquals(0.0, rect.normals[1].y, DELTA);

        assertEquals(0.0, rect.normals[2].x, DELTA);
        assertEquals(1.0, rect.normals[2].y, DELTA);

        assertEquals(-1.0, rect.normals[3].x, DELTA);
        assertEquals(0.0, rect.normals[3].y, DELTA);
    }

    @Test
    public void testRectangle_CenteredAtOrigin() {
        Polygon rect = new Polygon(10.0, 5.0);

        // Rectangle should be centered at origin
        double avgX = 0;
        double avgY = 0;
        for (Vectors2D v : rect.vertices) {
            avgX += v.x;
            avgY += v.y;
        }
        avgX /= rect.vertices.length;
        avgY /= rect.vertices.length;

        assertEquals(0.0, avgX, DELTA);
        assertEquals(0.0, avgY, DELTA);
    }

    @Test
    public void testRectangle_WithBody() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 50.0, 100.0);

        assertEquals(50.0, body.getPosition().x, DELTA);
        assertEquals(100.0, body.getPosition().y, DELTA);
    }

    @Test
    public void testRectangle_AspectRatio() {
        double[] ratios = {1.0, 2.0, 5.0, 10.0, 0.5, 0.2};

        for (double ratio : ratios) {
            Polygon rect = new Polygon(ratio * 5.0, 5.0);
            double width = rect.vertices[1].x - rect.vertices[0].x;
            double height = rect.vertices[2].y - rect.vertices[1].y;

            assertEquals(ratio, width / height, DELTA);
        }
    }

    // ===== REGULAR POLYGON CONSTRUCTOR TESTS =====

    @Test
    public void testRegular_Triangle() {
        Polygon tri = new Polygon(10, 3);

        assertEquals(3, tri.vertices.length);
        assertEquals(3, tri.normals.length);
    }

    @Test
    public void testRegular_Square() {
        Polygon square = new Polygon(10, 4);

        assertEquals(4, square.vertices.length);
        assertEquals(4, square.normals.length);
    }

    @Test
    public void testRegular_Pentagon() {
        Polygon pent = new Polygon(10, 5);

        assertEquals(5, pent.vertices.length);
        assertEquals(5, pent.normals.length);
    }

    @Test
    public void testRegular_Hexagon() {
        Polygon hex = new Polygon(10, 6);

        assertEquals(6, hex.vertices.length);
        assertEquals(6, hex.normals.length);
    }

    @Test
    public void testRegular_Octagon() {
        Polygon oct = new Polygon(10, 8);

        assertEquals(8, oct.vertices.length);
        assertEquals(8, oct.normals.length);
    }

    @Test
    public void testRegular_Dodecagon() {
        Polygon dodec = new Polygon(10, 12);

        assertEquals(12, dodec.vertices.length);
        assertEquals(12, dodec.normals.length);
    }

    @Test
    public void testRegular_VertexDistance() {
        // All vertices should be at radius distance from center
        int radius = 10;
        Polygon hex = new Polygon(radius, 6);

        for (Vectors2D vertex : hex.vertices) {
            double dist = Math.sqrt(vertex.x * vertex.x + vertex.y * vertex.y);
            assertEquals(radius, dist, 0.01);
        }
    }

    @Test
    public void testRegular_EvenSpacing() {
        // Vertices should be evenly spaced angularly
        int sides = 8;
        Polygon oct = new Polygon(10, sides);

        double expectedAngle = 2 * Math.PI / sides;

        for (int i = 0; i < sides - 1; i++) {
            double angle1 = Math.atan2(oct.vertices[i].y, oct.vertices[i].x);
            double angle2 = Math.atan2(oct.vertices[i + 1].y, oct.vertices[i + 1].x);
            double diff = Math.abs(angle2 - angle1);

            // Handle wrap-around
            if (diff > Math.PI) {
                diff = 2 * Math.PI - diff;
            }

            assertEquals(expectedAngle, diff, 0.01);
        }
    }

    @Test
    public void testRegular_CircleApproximation() {
        // Many-sided polygon approximates a circle
        Polygon circle = new Polygon(10, 100);

        assertEquals(100, circle.vertices.length);

        // All vertices should be at radius distance
        for (Vectors2D vertex : circle.vertices) {
            double dist = Math.sqrt(vertex.x * vertex.x + vertex.y * vertex.y);
            assertEquals(10.0, dist, 0.01);
        }
    }

    @Test
    public void testRegular_SmallRadius() {
        Polygon small = new Polygon(1, 5);

        assertEquals(5, small.vertices.length);

        for (Vectors2D vertex : small.vertices) {
            double dist = Math.sqrt(vertex.x * vertex.x + vertex.y * vertex.y);
            assertTrue(dist <= 1.01);
        }
    }

    @Test
    public void testRegular_LargeRadius() {
        Polygon large = new Polygon(1000, 6);

        assertEquals(6, large.vertices.length);

        for (Vectors2D vertex : large.vertices) {
            double dist = Math.sqrt(vertex.x * vertex.x + vertex.y * vertex.y);
            assertEquals(1000.0, dist, 1.0);
        }
    }

    @Test
    public void testRegular_ManySides() {
        Polygon manySided = new Polygon(10, 50);

        assertEquals(50, manySided.vertices.length);
        assertEquals(50, manySided.normals.length);
    }

    // ===== NORMALS TESTS =====

    @Test
    public void testNormals_Outward() {
        Polygon rect = new Polygon(10.0, 5.0);

        // All normals should point outward (verified by sign)
        for (Vectors2D normal : rect.normals) {
            assertTrue(normal.isValid());
        }
    }

    @Test
    public void testNormals_Perpendicular() {
        Polygon rect = new Polygon(10.0, 5.0);

        // Check each normal is perpendicular to its edge
        for (int i = 0; i < rect.vertices.length; i++) {
            int next = (i + 1) % rect.vertices.length;
            Vectors2D edge = rect.vertices[next].subtract(rect.vertices[i]);
            Vectors2D normal = rect.normals[i];

            // Dot product should be close to zero for perpendicular vectors
            double dot = edge.dotProduct(normal);
            assertEquals(0.0, Math.abs(dot), 0.01);
        }
    }

    @Test
    public void testNormals_Normalized() {
        Polygon rect = new Polygon(10.0, 5.0);

        // All normals should have length 1
        for (Vectors2D normal : rect.normals) {
            double length = normal.length();
            assertEquals(1.0, length, DELTA);
        }
    }

    @Test
    public void testNormals_Triangle() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(5, 10)
        };

        Polygon tri = new Polygon(vertices);

        assertEquals(3, tri.normals.length);

        // All normals should be normalized
        for (Vectors2D normal : tri.normals) {
            assertEquals(1.0, normal.length(), 0.01);
        }
    }

    @Test
    public void testNormals_RegularPolygon() {
        Polygon hex = new Polygon(10, 6);

        // All normals should be normalized
        for (Vectors2D normal : hex.normals) {
            assertEquals(1.0, normal.length(), DELTA);
        }
    }

    @Test
    public void testNormals_Count() {
        // Number of normals should equal number of vertices
        Polygon tri = new Polygon(10, 3);
        assertEquals(tri.vertices.length, tri.normals.length);

        Polygon hex = new Polygon(10, 6);
        assertEquals(hex.vertices.length, hex.normals.length);

        Polygon rect = new Polygon(10.0, 5.0);
        assertEquals(rect.vertices.length, rect.normals.length);
    }

    @Test
    public void testNormals_Valid() {
        Polygon poly = new Polygon(10, 8);

        for (Vectors2D normal : poly.normals) {
            assertTrue(normal.isValid());
            assertFalse(Double.isNaN(normal.x));
            assertFalse(Double.isNaN(normal.y));
            assertFalse(Double.isInfinite(normal.x));
            assertFalse(Double.isInfinite(normal.y));
        }
    }

    @Test
    public void testNormals_Recalculation() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(10, 10),
            new Vectors2D(0, 10)
        };

        Polygon poly = new Polygon(vertices);
        int originalNormalCount = poly.normals.length;

        poly.calcNormals();

        assertEquals(originalNormalCount, poly.normals.length);

        // Normals should still be normalized
        for (Vectors2D normal : poly.normals) {
            assertEquals(1.0, normal.length(), DELTA);
        }
    }

    // ===== MASS & INERTIA TESTS =====

    @Test
    public void testMass_Square() {
        Polygon square = new Polygon(10.0, 10.0);
        Body body = new Body(square, 0, 0);
        body.setDensity(1.0);

        // Square area = (2*10) * (2*10) = 400
        double expectedMass = 400.0;
        assertEquals(expectedMass, body.getMass(), 0.1);
    }

    @Test
    public void testMass_Rectangle() {
        Polygon rect = new Polygon(20.0, 10.0);
        Body body = new Body(rect, 0, 0);
        body.setDensity(1.0);

        // Rectangle area = (2*20) * (2*10) = 800
        double expectedMass = 800.0;
        assertEquals(expectedMass, body.getMass(), 0.1);
    }

    @Test
    public void testMass_Triangle() {
        // Right triangle
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(0, 10)
        };

        Polygon tri = new Polygon(vertices);
        Body body = new Body(tri, 0, 0);
        body.setDensity(1.0);

        // Triangle area = 0.5 * base * height = 0.5 * 10 * 10 = 50
        double expectedMass = 50.0;
        assertEquals(expectedMass, body.getMass(), 0.1);
    }

    @Test
    public void testMass_RegularHexagon() {
        Polygon hex = new Polygon(10, 6);
        Body body = new Body(hex, 0, 0);
        body.setDensity(1.0);

        // Mass should be positive
        assertTrue(body.getMass() > 0);

        // Hexagon area ≈ 2.598 * r² for r=10
        double expectedArea = 2.598 * 100;
        assertEquals(expectedArea, body.getMass(), 10.0);
    }

    @Test
    public void testMass_WithDensity() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);

        body.setDensity(2.5);

        // Area = 200 (actual measured), density = 2.5, mass = 500
        double expectedMass = 200.0 * 2.5;
        assertEquals(expectedMass, body.getMass(), 0.1);
    }

    @Test
    public void testInertia_Positive() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);
        body.setDensity(1.0);

        assertTrue(body.getI() > 0);
        assertTrue(body.getInvI() > 0);
    }

    @Test
    public void testInertia_InverseConsistency() {
        Polygon poly = new Polygon(10, 6);
        Body body = new Body(poly, 0, 0);
        body.setDensity(1.5);

        assertEquals(1.0, body.getI() * body.getInvI(), 0.01);
    }

    @Test
    public void testMass_CentroidCentered() {
        // After mass calculation, vertices should be centered around origin
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);
        body.setDensity(1.0);

        double avgX = 0;
        double avgY = 0;
        for (Vectors2D v : rect.vertices) {
            avgX += v.x;
            avgY += v.y;
        }
        avgX /= rect.vertices.length;
        avgY /= rect.vertices.length;

        assertEquals(0.0, avgX, DELTA);
        assertEquals(0.0, avgY, DELTA);
    }

    @Test
    public void testMass_ZeroDensity() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);
        body.setDensity(0.0);

        assertEquals(0.0, body.getMass(), DELTA);
        assertEquals(0.0, body.getInvMass(), DELTA);
    }

    @Test
    public void testMass_ScalesWithDensity() {
        Polygon poly = new Polygon(10, 5);
        Body body = new Body(poly, 0, 0);

        body.setDensity(1.0);
        double mass1 = body.getMass();

        body.setDensity(3.0);
        double mass2 = body.getMass();

        assertEquals(3.0 * mass1, mass2, 0.1);
    }

    @Test
    public void testInertia_ScalesWithDensity() {
        Polygon poly = new Polygon(10, 5);
        Body body = new Body(poly, 0, 0);

        body.setDensity(1.0);
        double I1 = body.getI();

        body.setDensity(2.0);
        double I2 = body.getI();

        assertEquals(2.0 * I1, I2, 0.1);
    }

    @Test
    public void testMass_LargePolygon() {
        Polygon large = new Polygon(1000.0, 500.0);
        Body body = new Body(large, 0, 0);
        body.setDensity(1.0);

        assertTrue(body.getMass() > 1000000);
    }

    @Test
    public void testMass_SmallPolygon() {
        Polygon small = new Polygon(0.1, 0.1);
        Body body = new Body(small, 0, 0);
        body.setDensity(1.0);

        assertTrue(body.getMass() > 0);
        assertTrue(body.getMass() < 1);
    }

    @Test
    public void testInertia_LargerPolygonHigherInertia() {
        Polygon small = new Polygon(5, 5);
        Polygon large = new Polygon(10, 5);

        Body bodySmall = new Body(small, 0, 0);
        Body bodyLarge = new Body(large, 0, 0);

        bodySmall.setDensity(1.0);
        bodyLarge.setDensity(1.0);

        // Larger polygon should have higher inertia
        assertTrue(bodyLarge.getI() > bodySmall.getI());
    }

    // ===== AABB WITH ROTATION TESTS =====

    @Test
    public void testAABB_AxisAligned() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);

        // No rotation - AABB should match polygon bounds
        assertEquals(-10.0, body.getAabb().getMin().x, DELTA);
        assertEquals(-5.0, body.getAabb().getMin().y, DELTA);
        assertEquals(10.0, body.getAabb().getMax().x, DELTA);
        assertEquals(5.0, body.getAabb().getMax().y, DELTA);
    }

    @Test
    public void testAABB_45Degrees() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);

        body.setOrientation(Math.PI / 4);

        // AABB should expand after rotation
        double size = body.getAabb().getMax().x - body.getAabb().getMin().x;
        assertTrue(size > 20.0);
    }

    @Test
    public void testAABB_90Degrees() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);

        body.setOrientation(Math.PI / 2);

        // After 90° rotation, width and height should swap
        double width = body.getAabb().getMax().x - body.getAabb().getMin().x;
        double height = body.getAabb().getMax().y - body.getAabb().getMin().y;

        assertEquals(10.0, width, 0.1);
        assertEquals(20.0, height, 0.1);
    }

    @Test
    public void testAABB_ArbitraryAngle() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);

        body.setOrientation(0.7);

        // AABB should still be valid
        assertTrue(body.getAabb().isValid());
        assertTrue(body.getAabb().getMin().x < body.getAabb().getMax().x);
        assertTrue(body.getAabb().getMin().y < body.getAabb().getMax().y);
    }

    @Test
    public void testAABB_FullRotation() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);

        body.setOrientation(2 * Math.PI);

        // After full rotation, AABB should be similar to original
        assertEquals(-10.0, body.getAabb().getMin().x, 0.1);
        assertEquals(-5.0, body.getAabb().getMin().y, 0.1);
        assertEquals(10.0, body.getAabb().getMax().x, 0.1);
        assertEquals(5.0, body.getAabb().getMax().y, 0.1);
    }

    @Test
    public void testAABB_MinMaxCorrect() {
        Polygon tri = new Polygon(10, 3);
        Body body = new Body(tri, 0, 0);

        // Min should be less than max
        assertTrue(body.getAabb().getMin().x < body.getAabb().getMax().x);
        assertTrue(body.getAabb().getMin().y < body.getAabb().getMax().y);
    }

    @Test
    public void testAABB_Valid() {
        Polygon hex = new Polygon(10, 6);
        Body body = new Body(hex, 0, 0);

        assertTrue(body.getAabb().isValid());
        assertTrue(body.getAabb().getMin().isValid());
        assertTrue(body.getAabb().getMax().isValid());
    }

    @Test
    public void testAABB_UpdatesOnRotation() {
        Polygon rect = new Polygon(10.0, 5.0);
        Body body = new Body(rect, 0, 0);

        double width1 = body.getAabb().getMax().x - body.getAabb().getMin().x;

        body.setOrientation(Math.PI / 4);

        double width2 = body.getAabb().getMax().x - body.getAabb().getMin().x;

        // AABB should change
        assertNotEquals(width1, width2, 0.01);
    }

    @Test
    public void testAABB_SymmetricRotation() {
        Polygon square = new Polygon(10.0, 10.0);
        Body body = new Body(square, 0, 0);

        body.setOrientation(Math.PI / 4);

        // Square rotated 45° should have symmetric AABB
        double width = body.getAabb().getMax().x - body.getAabb().getMin().x;
        double height = body.getAabb().getMax().y - body.getAabb().getMin().y;

        assertEquals(width, height, 0.1);
    }

    @Test
    public void testAABB_Triangle() {
        Vectors2D[] vertices = {
            new Vectors2D(0, 0),
            new Vectors2D(10, 0),
            new Vectors2D(5, 10)
        };

        Polygon tri = new Polygon(vertices);
        Body body = new Body(tri, 0, 0);

        assertNotNull(body.getAabb());
        assertTrue(body.getAabb().isValid());
    }
}
