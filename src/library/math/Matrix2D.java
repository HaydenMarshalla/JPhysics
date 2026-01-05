package library.math;

/**
 * Represents a 2x2 matrix, primarily used for 2D rotation transformations.
 * <p>
 * This class stores a 2x2 matrix in row-major order, where:
 * <pre>
 * [ row1.x  row1.y ]
 * [ row2.x  row2.y ]
 * </pre>
 * <p>
 * When used as a rotation matrix for angle θ, the matrix has the form:
 * <pre>
 * [ cos(θ)  -sin(θ) ]
 * [ sin(θ)   cos(θ) ]
 * </pre>
 * <p>
 * This representation allows efficient rotation of 2D vectors through matrix-vector
 * multiplication, which is fundamental for rigid body transformations in the physics engine.
 */
public class Matrix2D {
    public Vectors2D row1 = new Vectors2D();
    public Vectors2D row2 = new Vectors2D();

    /**
     * Default constructor matrix [(0,0),(0,0)] by default.
     */
    public Matrix2D() {
    }

    /**
     * Constructs and sets the matrix up to be a rotation matrix that stores the angle specified in the matrix.
     * @param radians The desired angle of the rotation matrix
     */
    public Matrix2D(double radians) {
        this.set(radians);
    }

    /**
     * Sets the matrix up to be a rotation matrix that stores the angle specified in the matrix.
     * @param radians The desired angle of the rotation matrix
     */
    public void set(double radians) {
        double c = StrictMath.cos(radians);
        double s = StrictMath.sin(radians);

        row1.x = c;
        row1.y = -s;
        row2.x = s;
        row2.y = c;
    }

    /**
     * Sets current object matrix to be the same as the supplied parameters matrix.
     * @param m Matrix to set current object to
     */
    public void set(Matrix2D m) {
        row1.x = m.row1.x;
        row1.y = m.row1.y;
        row2.x = m.row2.x;
        row2.y = m.row2.y;
    }

    /**
     * Returns the transpose of this matrix.
     * <p>
     * The transpose of a matrix swaps rows and columns. For a 2x2 matrix:
     * <pre>
     * [ a  b ]^T    [ a  c ]
     * [ c  d ]   =  [ b  d ]
     * </pre>
     * <p>
     * For rotation matrices, the transpose is equivalent to the inverse, representing
     * the opposite rotation. If this matrix rotates by angle θ, the transpose rotates
     * by -θ, which is useful for converting between local and world coordinate spaces.
     *
     * @return A new Matrix2D containing the transpose of this matrix
     */
    public Matrix2D transpose() {
        Matrix2D mat = new Matrix2D();
        mat.row1.x = row1.x;
        mat.row1.y = row2.x;
        mat.row2.x = row1.y;
        mat.row2.y = row2.y;
        return mat;
    }

    /**
     * Multiplies this matrix by a vector (in-place modification).
     * <p>
     * Performs matrix-vector multiplication: result = M * v, where M is this matrix.
     * The computation is:
     * <pre>
     * [ row1.x  row1.y ] [ v.x ]   [ row1.x*v.x + row1.y*v.y ]
     * [ row2.x  row2.y ] [ v.y ] = [ row2.x*v.x + row2.y*v.y ]
     * </pre>
     * <p>
     * This method modifies the input vector in place. When this matrix represents a rotation,
     * this operation rotates the vector by the matrix's rotation angle.
     * <p>
     * WARNING: This method modifies the input vector. Use {@link #mul(Vectors2D, Vectors2D)}
     * if you need to preserve the original vector.
     *
     * @param v The vector to multiply (modified in place)
     * @return The same vector reference after transformation
     */
    public Vectors2D mul(Vectors2D v) {
        double x = v.x;
        double y = v.y;
        v.x = row1.x * x + row1.y * y;
        v.y = row2.x * x + row2.y * y;
        return v;
    }

    /**
     * Multiplies this matrix by a vector (result stored in separate output vector).
     * <p>
     * Performs matrix-vector multiplication: out = M * v, where M is this matrix.
     * The computation is:
     * <pre>
     * [ row1.x  row1.y ] [ v.x ]   [ row1.x*v.x + row1.y*v.y ]
     * [ row2.x  row2.y ] [ v.y ] = [ row2.x*v.x + row2.y*v.y ]
     * </pre>
     * <p>
     * Unlike {@link #mul(Vectors2D)}, this method does not modify the input vector.
     * The result is stored in the output vector parameter.
     *
     * @param v   The input vector to multiply (not modified)
     * @param out The output vector to store the result (modified)
     * @return The output vector reference after storing the result
     */
    public Vectors2D mul(Vectors2D v, Vectors2D out) {
        out.x = row1.x * v.x + row1.y * v.y;
        out.y = row2.x * v.x + row2.y * v.y;
        return out;
    }

    public static void main(String[] args) {
        Vectors2D test = new Vectors2D(5, 0);
        Matrix2D m = new Matrix2D();
        m.set(0.5);
        m.mul(test);
        System.out.println(test);
    }

    @Override
    public String toString() {
        return row1.x + " : " + row1.y + "\n" + row2.x + " : " + row2.y;
    }
}
