package library.rendering;

import java.awt.*;

/**
 * Interface for rendering settings and colors.
 * Decouples the physics library from specific color/rendering implementations.
 */
public interface IRenderSettings {
    // Shape colors
    Color getShapeFill();
    Color getShapeOutLine();
    Color getStaticFill();
    Color getStaticOutLine();

    // Debug visualization colors
    Color getAABB();
    Color getJoints();
    Color getContactPoint();
    Color getCentreOfMass();
    Color getTrail();

    // Explosion/ray colors
    Color getProximity();
    Color getLinesToObjects();
    Color getRayToBody();
    Color getProjectedRay();
    Color getScatterRays();
    Color getShadow();

    // Constants
    double getNormalLineScalar();
    double getTangentLineScalar();
    int getCOMRadius();
    int getCircleRadius();
    double getRayDot();
}
