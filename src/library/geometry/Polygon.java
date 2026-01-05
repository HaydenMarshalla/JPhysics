package library.geometry;

import library.rendering.ICamera;
import library.collision.AABB;
import library.math.Vectors2D;
import library.rendering.IRenderSettings;

import java.awt.*;
import java.awt.geom.Path2D;
import java.util.*;

/**
 * Class for representing polygon shape.
 */
public class Polygon extends Shapes {
    public Vectors2D[] vertices;
    public Vectors2D[] normals;

    /**
     * Constructor takes a supplied list of vertices and generates a convex hull around them.
     *
     * @param vertList Vertices of polygon to create.
     */
    public Polygon(Vectors2D[] vertList) {
        this.vertices = generateHull(vertList, vertList.length);
        calcNormals();
    }

    /**
     * Constructor to generate a rectangle.
     *
     * @param width  Desired width of rectangle
     * @param height Desired height of rectangle
     */
    public Polygon(double width, double height) {
        vertices = new Vectors2D[4];
        vertices[0] = new Vectors2D(-width, -height);
        vertices[1] = new Vectors2D(width, -height);
        vertices[2] = new Vectors2D(width, height);
        vertices[3] = new Vectors2D(-width, height);
        normals = new Vectors2D[4];
        normals[0] = new Vectors2D(0.0, -1.0);
        normals[1] = new Vectors2D(1.0, 0.0);
        normals[2] = new Vectors2D(0.0, 1.0);
        normals[3] = new Vectors2D(-1.0, 0.0);
    }

    /**
     * Generate a regular polygon with a specified number of sides and size.
     *
     * @param radius    The maximum distance any vertex is away from the center of mass.
     * @param noOfSides The desired number of face the polygon has.
     */
    public Polygon(int radius, int noOfSides) {
        vertices = new Vectors2D[noOfSides];
        for (int i = 0; i < noOfSides; i++) {
            double angle = 2 * Math.PI / noOfSides * (i + 0.75);
            double pointX = radius * StrictMath.cos(angle);
            double pointY = radius * StrictMath.sin(angle);
            vertices[i] = new Vectors2D(pointX, pointY);
        }
        calcNormals();
    }

    /**
     * Generates normals for each face of the polygon. Positive normals of polygon faces face outward.
     */
    public void calcNormals() {
        normals = new Vectors2D[vertices.length];
        for (int i = 0; i < vertices.length; i++) {
            Vectors2D face = vertices[i + 1 == vertices.length ? 0 : i + 1].subtract(vertices[i]);
            normals[i] = face.normal().normalize().negative();
        }
    }

    /**
     * Implementation of calculating the mass of a polygon.
     *
     * @param density The desired density to factor into the calculation.
     */
    @Override
    public void calcMass(double density) {
        Vectors2D centroidDistVec = new Vectors2D(0.0, 0.0);
        double area = 0.0;
        double I = 0.0;
        double k = 1.0 / 3.0;

        for (int i = 0; i < vertices.length; ++i) {
            Vectors2D point1 = vertices[i];
            Vectors2D point2 = vertices[(i + 1) % vertices.length];
            double areaOfParallelogram = point1.crossProduct(point2);
            double triangleArea = 0.5 * areaOfParallelogram;
            area += triangleArea;

            double weight = triangleArea * k;
            centroidDistVec.add(point1.scalar(weight));
            centroidDistVec.add(point2.scalar(weight));

            double intx2 = point1.x * point1.x + point2.x * point1.x + point2.x * point2.x;
            double inty2 = point1.y * point1.y + point2.y * point1.y + point2.y * point2.y;
            I += (0.25 * k * areaOfParallelogram) * (intx2 + inty2);
        }
        centroidDistVec = centroidDistVec.scalar(1.0 / area);

        for (int i = 0; i < vertices.length; i++) {
            vertices[i] = vertices[i].subtract(centroidDistVec);
        }

        body.setMass(density * area);
        body.setInvMass((body.getMass() != 0.0) ? 1.0 / body.getMass() : 0.0);
        body.setI(I * density);
        body.setInvI((body.getI() != 0.0) ? 1.0 / body.getI() : 0.0);
    }

    /**
     * Generates an AABB encompassing the polygon and binds it to the body.
     */
    @Override
    public void createAABB() {
        Vectors2D firstPoint = orient.mul(vertices[0], new Vectors2D());
        double minX = firstPoint.x;
        double maxX = firstPoint.x;
        double minY = firstPoint.y;
        double maxY = firstPoint.y;

        for (int i = 1; i < vertices.length; i++) {
            Vectors2D point = orient.mul(vertices[i], new Vectors2D());
            double px = point.x;
            double py = point.y;

            if (px < minX) {
                minX = px;
            } else if (px > maxX) {
                maxX = px;
            }

            if (py < minY) {
                minY = py;
            } else if (py > maxY) {
                maxY = py;
            }
        }
        body.setAabb(new AABB(new Vectors2D(minX, minY), new Vectors2D(maxX, maxY)));
    }

    /**
     * Debug draw method for a polygon.
     *
     * @param g             Graphics2D object to draw to
     * @param paintSettings Colour settings to draw the objects to screen with
     * @param camera        Camera class used to convert points from world space to view space
     */
    @Override
    public void draw(Graphics2D g, IRenderSettings paintSettings, ICamera camera) {
        Path2D.Double s = new Path2D.Double();
        for (int i = 0; i < vertices.length; i++) {
            Vectors2D v = new Vectors2D(this.vertices[i]);
            orient.mul(v);
            v.add(body.getPosition());
            v = camera.convertToScreen(v);
            if (i == 0) {
                s.moveTo(v.x, v.y);
            } else {
                s.lineTo(v.x, v.y);
            }
        }
        s.closePath();
        if (body.getMass() == 0.0) {
            g.setColor(paintSettings.getStaticFill());
            g.fill(s);
            g.setColor(paintSettings.getStaticOutLine());
        } else {
            g.setColor(paintSettings.getShapeFill());
            g.fill(s);
            g.setColor(paintSettings.getShapeOutLine());
        }
        g.draw(s);
    }

    /**
     * Generates a convex hull around the vertices supplied.
     *
     * @param vertices List of vertices.
     * @param n        Number of vertices supplied.
     * @return Returns a convex hull array.
     */
    private Vectors2D[] generateHull(Vectors2D[] vertices, int n) {
        ArrayList<Vectors2D> hull = new ArrayList<>();

        int firstPointIndex = 0;
        double minX = Double.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            double x = vertices[i].x;
            if (x < minX) {
                firstPointIndex = i;
                minX = x;
            }
        }

        int point = firstPointIndex, currentEvalPoint;
        boolean first = true;
        while (point != firstPointIndex || first) {
            first = false;
            hull.add(vertices[point]);
            currentEvalPoint = (point + 1) % n;
            for (int i = 0; i < n; i++) {
                if (sideOfLine(vertices[point], vertices[i], vertices[currentEvalPoint]) == -1)
                    currentEvalPoint = i;
            }
            point = currentEvalPoint;
        }

        Vectors2D[] hulls = new Vectors2D[hull.size()];
        for (int i = 0; i < hull.size(); i++) {
            hulls[i] = hull.get(i);
        }

        return hulls;
    }

    /**
     * Checks which side of a line a point is on using the cross-product orientation test.
     * <p>
     * This method computes the 2D cross product (also called the "signed area") of vectors
     * (p2 - p1) and (point - p2). The sign of this value determines the point's orientation:
     * <ul>
     *   <li>Positive: point is to the right of the directed line from p1 to p2</li>
     *   <li>Negative: point is to the left of the directed line from p1 to p2</li>
     *   <li>Zero: point is collinear with p1 and p2</li>
     * </ul>
     * <p>
     * To handle floating-point precision issues, this method uses epsilon tolerance
     * (Settings.EPSILON) when checking for collinearity. If the absolute value of the
     * cross product is less than epsilon, the points are considered collinear. This prevents
     * numerical instability when points are very nearly (but not exactly) collinear due to
     * floating-point rounding errors.
     * <p>
     * This is a fundamental computational geometry primitive used in algorithms like convex
     * hull generation (Graham's scan) and polygon triangulation.
     *
     * @param p1    First vertex defining the line segment
     * @param p2    Second vertex defining the line segment
     * @param point Point to test for orientation relative to the line
     * @return 1 if point is to the right, -1 if to the left, 0 if collinear (within epsilon)
     */
    private int sideOfLine(Vectors2D p1, Vectors2D p2, Vectors2D point) {
        double val = (p2.y - p1.y) * (point.x - p2.x) - (p2.x - p1.x) * (point.y - p2.y);
        // Use epsilon tolerance for floating point comparison
        if (Math.abs(val) < library.dynamics.Settings.EPSILON)
            return 0;
        else if (val > 0)
            return 1;
        else
            return -1;
    }
}