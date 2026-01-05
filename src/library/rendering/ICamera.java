package library.rendering;

import library.math.Vectors2D;

/**
 * Interface for camera/viewport transformations.
 * Decouples the physics library from specific rendering implementations.
 */
public interface ICamera {
    /**
     * Converts a point from world space to screen space.
     *
     * @param worldPoint The point in world coordinates.
     * @return The point in screen coordinates.
     */
    Vectors2D convertToScreen(Vectors2D worldPoint);

    /**
     * Scales a world-space value to screen-space pixels.
     *
     * @param worldValue The value in world coordinates.
     * @return The scaled value in screen coordinates.
     */
    double scaleToScreenXValue(double worldValue);
}
