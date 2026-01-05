package library.geometry;

import library.dynamics.Body;
import library.math.Matrix2D;
import library.math.Vectors2D;
import library.rendering.ICamera;
import library.rendering.IRenderSettings;

import java.awt.*;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

/**
 * Abstract class presenting a geometric shape.
 */
public abstract class Shapes {
    public Body body;
    public Matrix2D orient;

    /**
     * Default constructor
     */
    Shapes() {
        orient = new Matrix2D();
        body = null;
    }

    /**
     * Calculates the mass of a shape.
     *
     * @param density The desired density to factor into the calculation.
     */
    public abstract void calcMass(double density);

    /**
     * Generates an AABB for the shape.
     */
    public abstract void createAABB();

    /**
     * Debug draw method for shape.
     *
     * @param g             Graphics2D object to draw to
     * @param paintSettings Rendering settings to draw the objects to screen with
     * @param camera        Camera interface used to convert points from world space to view space
     */
    public abstract void draw(Graphics2D g, IRenderSettings paintSettings, ICamera camera);

    /**
     * Debug draw method for AABB.
     *
     * @param g             Graphics2D object to draw to
     * @param paintSettings Rendering settings to draw the objects to screen with
     * @param camera        Camera interface used to convert points from world space to view space
     */
    public void drawAABB(Graphics2D g, IRenderSettings paintSettings, ICamera camera) {
        g.setColor(paintSettings.getAABB());
        Path2D polyBB = new Path2D.Double();
        Vectors2D min = camera.convertToScreen(body.getAabb().getMin().addi(body.getPosition()));
        Vectors2D max = camera.convertToScreen(body.getAabb().getMax().addi(body.getPosition()));

        polyBB.moveTo(min.x, min.y);
        polyBB.lineTo(min.x, max.y);
        polyBB.lineTo(max.x, max.y);
        polyBB.lineTo(max.x, min.y);

        polyBB.closePath();
        g.draw(polyBB);
    }

    /**
     * Debug draw method for center of mass.
     *
     * @param g             Graphics2D object to draw to
     * @param paintSettings Rendering settings to draw the objects to screen with
     * @param camera        Camera interface used to convert points from world space to view space
     */
    public void drawCOMS(Graphics2D g, IRenderSettings paintSettings, ICamera camera) {
        g.setColor(paintSettings.getCentreOfMass());
        Vectors2D centre = body.getPosition();
        Vectors2D line = new Vectors2D(paintSettings.getCOMRadius(), 0);
        orient.mul(line);

        Vectors2D beginningOfLine = camera.convertToScreen(centre.addi(line));
        Vectors2D endOfLine = camera.convertToScreen(centre.subtract(line));
        Line2D lin1 = new Line2D.Double(beginningOfLine.x, beginningOfLine.y, endOfLine.x, endOfLine.y);
        g.draw(lin1);

        beginningOfLine = camera.convertToScreen(centre.addi(line.normal()));
        endOfLine = camera.convertToScreen(centre.subtract(line.normal()));
        Line2D lin2 = new Line2D.Double(beginningOfLine.x, beginningOfLine.y, endOfLine.x, endOfLine.y);
        g.draw(lin2);
    }
}
