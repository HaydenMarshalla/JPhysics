package library.dynamics;

import library.collision.AABB;
import library.collision.Arbiter;
import library.joints.Joint;
import library.math.Vectors2D;
import library.rendering.IRenderSettings;
import library.rendering.ICamera;

import java.awt.*;
import java.awt.geom.Line2D;
import java.util.ArrayList;

/**
 * Class for creating a world with iterative solver structure.
 */
public class World {
    private Vectors2D gravity;

    /**
     * Constructor
     *
     * @param gravity The strength of gravity in the world.
     */
    public World(Vectors2D gravity) {
        this.gravity = gravity;
    }

    /**
     * Default constructor
     */
    public World() {
        gravity = new Vectors2D(0, 0);
    }

    /**
     * Sets gravity.
     *
     * @param gravity The strength of gravity in the world.
     */
    public void setGravity(Vectors2D gravity) {
        this.gravity = gravity;
    }

    private ArrayList<Body> bodies = new ArrayList<>();
    private ArrayList<Joint> joints = new ArrayList<>();
    private ArrayList<Arbiter> contacts = new ArrayList<>();

    /**
     * Gets an unmodifiable list of bodies in the world.
     *
     * @return Unmodifiable list of bodies.
     */
    public java.util.List<Body> getBodies() {
        return java.util.Collections.unmodifiableList(bodies);
    }

    /**
     * Gets an unmodifiable list of joints in the world.
     *
     * @return Unmodifiable list of joints.
     */
    public java.util.List<Joint> getJoints() {
        return java.util.Collections.unmodifiableList(joints);
    }

    /**
     * Gets an unmodifiable list of contacts in the world.
     *
     * @return Unmodifiable list of contacts.
     */
    public java.util.List<Arbiter> getContacts() {
        return java.util.Collections.unmodifiableList(contacts);
    }

    /**
     * Adds a body to the world
     *
     * @param b Body to add.
     * @return Returns the newly added body.
     */
    public Body addBody(Body b) {
        bodies.add(b);
        return b;
    }

    /**
     * Removes a body from the world.
     *
     * @param b The body to remove from the world.
     */
    public void removeBody(Body b) {
        bodies.remove(b);
    }

    /**
     * Adds a joint to the world.
     *
     * @param j The joint to add.
     * @return Returns the joint added to the world.
     */
    public Joint addJoint(Joint j) {
        joints.add(j);
        return j;
    }

    /**
     * Removes a joint from the world.
     *
     * @param j The joint to remove from the world.
     */
    public void removeJoint(Joint j) {
        joints.remove(j);
    }

    /**
     * The main time step method for the world to conduct an iteration of the current world call this method with a desired time step value.
     *
     * @param dt Timestep
     */
    public void step(double dt) {
        contacts.clear();

        broadPhaseCheck();

        semiImplicit(dt);

        //Correct positional errors from the discrete collisions
        for (Arbiter contact : contacts) {
            contact.penetrationResolution();
        }
    }

    /**
     * Semi-implicit Euler integration method for the world bodies and forces.
     * <p>
     * This method performs physics integration in three stages:
     * <ol>
     *   <li>Apply forces to update velocities (applyForces)</li>
     *   <li>Solve constraints and collisions (solve)</li>
     *   <li>Integrate positions using the updated velocities</li>
     * </ol>
     * <p>
     * During position integration, body orientations are wrapped to the range [0, 2π) using
     * modulo arithmetic. This prevents floating-point overflow that could occur in long-running
     * simulations where angular velocity causes orientation to grow without bounds. Wrapping
     * ensures numerical stability while maintaining the same physical orientation, as angles
     * are periodic with period 2π.
     * <p>
     * After integration, all accumulated forces and torques are reset to zero in preparation
     * for the next timestep.
     *
     * @param dt Timestep duration (typically 1/60 second for 60 FPS simulation)
     */
    private void semiImplicit(double dt) {
        //Applies tentative velocities
        applyForces(dt);

        solve(dt);

        //Integrate positions
        for (Body b : bodies) {
            if (b.getInvMass() == 0) {
                continue;
            }

            b.getPosition().add(b.getVelocity().scalar(dt));
            b.setOrientation(b.getOrientation() + (dt * b.getAngularVelocity()));
            // Wrap orientation to [0, 2π) to prevent floating point overflow
            b.setOrientation(b.getOrientation() % (2 * Math.PI));

            b.getForce().set(0, 0);
            b.setTorque(0);
        }
    }

    /**
     * Applies semi-implicit euler and drag forces.
     *
     * @param dt Timestep
     */
    private void applyForces(double dt) {
        for (Body b : bodies) {
            if (b.getInvMass() == 0) {
                continue;
            }

            applyLinearDrag(b);

            if (b.isAffectedByGravity()) {
                b.getVelocity().add(gravity.scalar(dt));
            }

            b.getVelocity().add(b.getForce().scalar(b.getInvMass()).scalar(dt));
            b.setAngularVelocity(b.getAngularVelocity() + dt * b.getInvI() * b.getTorque());
        }
    }

    /**
     * Method to apply all forces in the world.
     *
     * @param dt Timestep
     */
    private void solve(double dt) {
        /*
        Resolve joints
        Note: this is removed from the iterations at this stage as the application of forces is different.
        The extra iterations on joints make the forces of the joints multiple times larger equal to the number of iterations.
        Early out could be used like in the collision solver
        This may change in the future and will be revised at a later date.
        */
        for (
                Joint j : joints) {
            j.applyTension();
        }

        //Resolve collisions
        for (
                int i = 0;
                i < Settings.ITERATIONS; i++) {
            for (Arbiter contact : contacts) {
                contact.solve();
            }
        }
    }

    /**
     * Applies linear drag to a body.
     *
     * @param b Body to apply drag to.
     */
    private void applyLinearDrag(Body b) {
        double velocityMagnitude = b.getVelocity().length();
        double dragForceMagnitude = velocityMagnitude * velocityMagnitude * b.getLinearDampening();
        Vectors2D dragForceVector = b.getVelocity().getNormalized().scalar(-dragForceMagnitude);
        b.applyForceToCentre(dragForceVector);
    }

    /**
     * A discrete Broad phase check of collision detection.
     */
    private void broadPhaseCheck() {
        for (int i = 0; i < bodies.size(); i++) {
            Body a = bodies.get(i);

            for (int x = i + 1; x < bodies.size(); x++) {
                Body b = bodies.get(x);

                //Ignores static or particle objects
                if (a.getInvMass() == 0 && b.getInvMass() == 0 || a.isParticle() && b.isParticle()) {
                    continue;
                }

                if (AABB.AABBOverLap(a, b)) {
                    narrowPhaseCheck(a, b);
                }
            }
        }
    }

    /**
     * If broad phase detection check passes, a narrow phase check is conducted to determine for certain if two objects are intersecting.
     * If two objects are, arbiters of contacts found are generated
     *
     * @param a
     * @param b
     */
    private void narrowPhaseCheck(Body a, Body b) {
        Arbiter contactQuery = new Arbiter(a, b);
        contactQuery.narrowPhase();
        if (contactQuery.contactCount > 0) {
            contacts.add(contactQuery);
        }
    }


    /**
     * Clears all objects in the current world
     */
    public void clearWorld() {
        bodies.clear();
        contacts.clear();
        joints.clear();
    }

    /**
     * Applies gravitational forces between to objects (force applied to centre of body)
     */
    public void gravityBetweenObj() {
        for (int a = 0; a < bodies.size(); a++) {
            Body A = bodies.get(a);
            for (int b = a + 1; b < bodies.size(); b++) {
                Body B = bodies.get(b);
                double distance = A.getPosition().distance(B.getPosition());
                double force = Math.pow(6.67, -11) * A.getMass() * B.getMass() / (distance * distance);
                Vectors2D direction = new Vectors2D(B.getPosition().x - A.getPosition().x, B.getPosition().y - A.getPosition().y);
                direction = direction.scalar(force);
                Vectors2D oppositeDir = new Vectors2D(-direction.x, -direction.y);
                A.getForce().addi(direction);
                B.getForce().addi(oppositeDir);
            }
        }
    }

    /**
     * Debug draw method for world objects.
     *
     * @param g             Graphics2D object to draw to
     * @param paintSettings Colour settings to draw the objects to screen with
     * @param camera        Camera class used to convert points from world space to view space
     */
    public void drawContact(Graphics2D g, IRenderSettings paintSettings, ICamera camera) {
        for (Arbiter contact : contacts) {
            Vectors2D point = contact.contacts[0];
            Vectors2D line;
            Vectors2D beginningOfLine;
            Vectors2D endOfLine;

            g.setColor(paintSettings.getContactPoint());
            line = contact.contactNormal.normal().scalar(paintSettings.getTangentLineScalar());
            beginningOfLine = camera.convertToScreen(point.addi(line));
            endOfLine = camera.convertToScreen(point.subtract(line));
            g.draw(new Line2D.Double(beginningOfLine.x, beginningOfLine.y, endOfLine.x, endOfLine.y));

            line = contact.contactNormal.scalar(paintSettings.getNormalLineScalar());
            beginningOfLine = camera.convertToScreen(point.addi(line));
            endOfLine = camera.convertToScreen(point.subtract(line));
            g.draw(new Line2D.Double(beginningOfLine.x, beginningOfLine.y, endOfLine.x, endOfLine.y));
        }
    }
}