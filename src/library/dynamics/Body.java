package library.dynamics;

import library.collision.AABB;
import library.geometry.Shapes;
import library.math.Vectors2D;

/**
 * Class to create a body to add to a world.
 */
public class Body {
    private double dynamicFriction;
    private double staticFriction;
    private Vectors2D position;
    private Vectors2D velocity;
    private Vectors2D force;

    private double angularVelocity;
    private double torque;

    private double restitution;
    private double mass;
    private double invMass;
    private double I;
    private double invI;

    private double orientation;

    private Shapes shape;
    private AABB aabb;

    private double linearDampening;
    private double angularDampening;
    private boolean affectedByGravity;
    private boolean particle;

    /**
     * Constructor for body.
     *
     * @param shape Shape to bind to body.
     * @param x     Position x in world space.
     * @param y     Position y in world space.
     */
    public Body(Shapes shape, double x, double y) {
        this.shape = shape;
        this.shape.body = this;

        position = new Vectors2D(x, y);
        velocity = new Vectors2D(0, 0);
        force = new Vectors2D(0, 0);

        angularVelocity = 0;
        torque = 0;

        restitution = 0.8;

        staticFriction = 0.5;
        dynamicFriction = 0.2;

        linearDampening = 0;
        angularDampening = 0;

        orientation = 0;
        shape.orient.set(orientation);

        this.shape.calcMass(1.0);
        this.shape.createAABB();

        particle = false;
        affectedByGravity = true;
    }

    /**
     * Applies force ot body.
     *
     * @param force        Force vector to apply.
     * @param contactPoint The point to apply the force to relative to the body in object space.
     */
    public void applyForce(Vectors2D force, Vectors2D contactPoint) {
        this.force.add(force);
        torque += contactPoint.crossProduct(force);
    }

    /**
     * Apply force to the center of mass.
     *
     * @param force Force vector to apply.
     */
    public void applyForceToCentre(Vectors2D force) {
        this.force.add(force);
    }

    /**
     * Applies impulse to a point relative to the body's center of mass.
     *
     * @param impulse      Magnitude of impulse vector.
     * @param contactPoint The point to apply the force to relative to the body in object space.
     */
    public void applyLinearImpulse(Vectors2D impulse, Vectors2D contactPoint) {
        velocity.add(impulse.scalar(invMass));
        angularVelocity += invI * contactPoint.crossProduct(impulse);
    }

    /**
     * Applies impulse to body's center of mass.
     *
     * @param impulse Magnitude of impulse vector.
     */
    public void applyLinearImpulseToCentre(Vectors2D impulse) {
        velocity.add(impulse.scalar(invMass));
    }

    /**
     * Sets the orientation of the body's shape associated with it and recalculates AABB.
     *
     * @param delta Angle of orientation.
     */
    public void setOrientation(double delta) {
        orientation = delta;
        shape.orient.set(orientation);
        shape.createAABB();
    }

    /**
     * Sets the density of the body's mass.
     *
     * @param density double value of desired density.
     */
    public void setDensity(double density) {
        if (density > 0.0) {
            shape.calcMass(density);
        } else {
            setStatic();
        }
    }

    /**
     * Sets all mass and inertia variables to zero. Object cannot be moved.
     */
    private void setStatic() {
        mass = 0.0;
        invMass = 0.0;
        I = 0.0;
        invI = 0.0;
    }

    // Getters and Setters

    /**
     * Gets the dynamic friction coefficient.
     *
     * @return The dynamic friction value.
     */
    public double getDynamicFriction() {
        return dynamicFriction;
    }

    /**
     * Sets the dynamic friction coefficient.
     *
     * @param dynamicFriction The dynamic friction value.
     */
    public void setDynamicFriction(double dynamicFriction) {
        this.dynamicFriction = dynamicFriction;
    }

    /**
     * Gets the static friction coefficient.
     *
     * @return The static friction value.
     */
    public double getStaticFriction() {
        return staticFriction;
    }

    /**
     * Sets the static friction coefficient.
     *
     * @param staticFriction The static friction value.
     */
    public void setStaticFriction(double staticFriction) {
        this.staticFriction = staticFriction;
    }

    /**
     * Gets the position vector.
     *
     * @return The position vector.
     */
    public Vectors2D getPosition() {
        return position;
    }

    /**
     * Sets the position vector.
     *
     * @param position The position vector.
     */
    public void setPosition(Vectors2D position) {
        this.position = position;
    }

    /**
     * Gets the velocity vector.
     *
     * @return The velocity vector.
     */
    public Vectors2D getVelocity() {
        return velocity;
    }

    /**
     * Sets the velocity vector.
     *
     * @param velocity The velocity vector.
     */
    public void setVelocity(Vectors2D velocity) {
        this.velocity = velocity;
    }

    /**
     * Gets the force vector.
     *
     * @return The force vector.
     */
    public Vectors2D getForce() {
        return force;
    }

    /**
     * Sets the force vector.
     *
     * @param force The force vector.
     */
    public void setForce(Vectors2D force) {
        this.force = force;
    }

    /**
     * Gets the angular velocity.
     *
     * @return The angular velocity value.
     */
    public double getAngularVelocity() {
        return angularVelocity;
    }

    /**
     * Sets the angular velocity.
     *
     * @param angularVelocity The angular velocity value.
     */
    public void setAngularVelocity(double angularVelocity) {
        this.angularVelocity = angularVelocity;
    }

    /**
     * Gets the torque.
     *
     * @return The torque value.
     */
    public double getTorque() {
        return torque;
    }

    /**
     * Sets the torque.
     *
     * @param torque The torque value.
     */
    public void setTorque(double torque) {
        this.torque = torque;
    }

    /**
     * Gets the restitution coefficient.
     *
     * @return The restitution value.
     */
    public double getRestitution() {
        return restitution;
    }

    /**
     * Sets the restitution coefficient.
     *
     * @param restitution The restitution value.
     */
    public void setRestitution(double restitution) {
        this.restitution = restitution;
    }

    /**
     * Gets the mass.
     *
     * @return The mass value.
     */
    public double getMass() {
        return mass;
    }

    /**
     * Sets the mass and calculates inverse mass.
     * Package-private to allow Shapes to set mass values.
     *
     * @param mass The mass value.
     */
    public void setMass(double mass) {
        this.mass = mass;
    }

    /**
     * Gets the inverse mass.
     *
     * @return The inverse mass value.
     */
    public double getInvMass() {
        return invMass;
    }

    /**
     * Sets the inverse mass.
     * Package-private as this is derived from mass.
     *
     * @param invMass The inverse mass value.
     */
    public void setInvMass(double invMass) {
        this.invMass = invMass;
    }

    /**
     * Gets the moment of inertia.
     *
     * @return The moment of inertia value.
     */
    public double getI() {
        return I;
    }

    /**
     * Sets the moment of inertia.
     * Package-private to allow Shapes to set inertia values.
     *
     * @param I The moment of inertia value.
     */
    public void setI(double I) {
        this.I = I;
    }

    /**
     * Gets the inverse moment of inertia.
     *
     * @return The inverse moment of inertia value.
     */
    public double getInvI() {
        return invI;
    }

    /**
     * Sets the inverse moment of inertia.
     * Package-private as this is derived from moment of inertia.
     *
     * @param invI The inverse moment of inertia value.
     */
    public void setInvI(double invI) {
        this.invI = invI;
    }

    /**
     * Gets the orientation angle.
     *
     * @return The orientation value in radians.
     */
    public double getOrientation() {
        return orientation;
    }

    /**
     * Gets the shape associated with this body.
     *
     * @return The shape object.
     */
    public Shapes getShape() {
        return shape;
    }

    /**
     * Sets the shape associated with this body.
     *
     * @param shape The shape object.
     */
    public void setShape(Shapes shape) {
        this.shape = shape;
    }

    /**
     * Gets the axis-aligned bounding box.
     *
     * @return The AABB object.
     */
    public AABB getAabb() {
        return aabb;
    }

    /**
     * Sets the axis-aligned bounding box.
     *
     * @param aabb The AABB object.
     */
    public void setAabb(AABB aabb) {
        this.aabb = aabb;
    }

    /**
     * Gets the linear dampening coefficient.
     *
     * @return The linear dampening value.
     */
    public double getLinearDampening() {
        return linearDampening;
    }

    /**
     * Sets the linear dampening coefficient.
     *
     * @param linearDampening The linear dampening value.
     */
    public void setLinearDampening(double linearDampening) {
        this.linearDampening = linearDampening;
    }

    /**
     * Gets the angular dampening coefficient.
     *
     * @return The angular dampening value.
     */
    public double getAngularDampening() {
        return angularDampening;
    }

    /**
     * Sets the angular dampening coefficient.
     *
     * @param angularDampening The angular dampening value.
     */
    public void setAngularDampening(double angularDampening) {
        this.angularDampening = angularDampening;
    }

    /**
     * Checks if the body is affected by gravity.
     *
     * @return True if affected by gravity, false otherwise.
     */
    public boolean isAffectedByGravity() {
        return affectedByGravity;
    }

    /**
     * Sets whether the body is affected by gravity.
     *
     * @param affectedByGravity True to enable gravity, false to disable.
     */
    public void setAffectedByGravity(boolean affectedByGravity) {
        this.affectedByGravity = affectedByGravity;
    }

    /**
     * Checks if the body is a particle.
     *
     * @return True if particle, false otherwise.
     */
    public boolean isParticle() {
        return particle;
    }

    /**
     * Sets whether the body is a particle.
     *
     * @param particle True to mark as particle, false otherwise.
     */
    public void setParticle(boolean particle) {
        this.particle = particle;
    }
}
