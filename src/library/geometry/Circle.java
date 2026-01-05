package library.geometry;

import library.rendering.ICamera;
import library.collision.AABB;
import library.math.Vectors2D;
import library.rendering.IRenderSettings;

import java.awt.*;
import java.awt.geom.Ellipse2D;

/**
 * Circle class to create a circle object.
 */
public class Circle extends Shapes {
    public double radius;

    /**
     * Constructor for a circle.
     *
     * @param radius Desired radius of the circle.
     */
    public Circle(double radius) {
        this.radius = radius;
    }

    /**
     * Calculates the mass and moment of inertia for a circle.
     * <p>
     * Mass is computed using the standard formula: m = π * r² * density
     * <p>
     * Moment of inertia is calculated using the formula for a solid disk rotating about its center:
     * I = 0.5 * m * r²
     * <p>
     * This formula represents the rotational inertia of a uniformly dense circular disk. The factor
     * of 0.5 arises from integrating the mass distribution over the disk's area. This is physically
     * accurate for 2D rigid body simulation where circles are treated as solid disks rather than
     * hollow rings (which would use I = m * r²).
     * <p>
     * Both mass and inertia have their inverses calculated for use in physics calculations. If mass
     * or inertia is zero (static body), the inverse is set to zero to prevent division by zero.
     *
     * @param density The desired density (mass per unit area) to factor into the calculation.
     */
    @Override
    public void calcMass(double density) {
        body.setMass(StrictMath.PI * radius * radius * density);
        body.setInvMass((body.getMass() != 0.0f) ? 1.0f / body.getMass() : 0.0f);
        body.setI(body.getMass() * radius * radius * 0.5); // Moment of inertia for solid disk: I = 0.5*m*r²
        body.setInvI((body.getI() != 0.0f) ? 1.0f / body.getI() : 0.0f);
    }

    /**
     * Generates an AABB and binds it to the body.
     */
    @Override
    public void createAABB() {
        body.setAabb(new AABB(new Vectors2D(-radius, -radius), new Vectors2D(radius, radius)));
    }

    /**
     * Debug draw method for a circle.
     *
     * @param g             Graphics2D object to draw to
     * @param paintSettings Colour settings to draw the objects to screen with
     * @param camera        Camera class used to convert points from world space to view space
     */
    @Override
    public void draw(Graphics2D g, IRenderSettings paintSettings, ICamera camera) {
        if (body.getMass() == 0.0) {
            g.setColor(paintSettings.getStaticFill());
        } else {
            g.setColor(paintSettings.getShapeFill());
        }
        Vectors2D circlePotion = camera.convertToScreen(body.getPosition());
        double drawnRadius = camera.scaleToScreenXValue(radius);
        g.fill(new Ellipse2D.Double(circlePotion.x - drawnRadius, circlePotion.y - drawnRadius, 2 * drawnRadius, 2 * drawnRadius));
        if (body.getMass() == 0.0) {
            g.setColor(paintSettings.getStaticOutLine());
        } else {
            g.setColor(paintSettings.getShapeOutLine());
        }
        g.draw(new Ellipse2D.Double(circlePotion.x - drawnRadius, circlePotion.y - drawnRadius, 2 * drawnRadius, 2 * drawnRadius));
    }
}
