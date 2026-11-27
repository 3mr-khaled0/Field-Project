package com.example.fieldproject;

public class VectorLogic {

    // every vector / point must be an array of exactly 3 numbers
    private static void require3(double[] v) {
        if (v == null || v.length != 3) {
            throw new IllegalArgumentException("Expected an array of 3 numbers");
        }
    }

    // 1. Magnitude
    public static class Magnitude {

        public static double calculate(double[] A) {
            require3(A);
            return Math.sqrt(
                    A[0] * A[0] +
                            A[1] * A[1] +
                            A[2] * A[2]
            );
        }
    }

    // 2. Unit Vector
    public static class UnitVector {

        public static double[] calculate(double[] A) {
            require3(A);
            double mag = Magnitude.calculate(A);

            if (mag == 0) {
                throw new IllegalArgumentException("Zero vector");
            }

            return new double[]{
                    A[0] / mag,
                    A[1] / mag,
                    A[2] / mag
            };
        }
    }

    // 3. Position Vector
    public static class PositionVector {

        // position vector of a point (from the origin)
        public static double[] calculate(double[] A) {
            require3(A);
            return A.clone();
        }

        // position vector from point A to point B  (B - A)
        public static double[] calculate(double[] A, double[] B) {
            require3(A);
            require3(B);
            return new double[]{
                    B[0] - A[0],
                    B[1] - A[1],
                    B[2] - A[2]
            };
        }
    }

    // 4. Addition
    public static class Addition {

        public static double[] calculate(double[] A, double[] B) {
            require3(A);
            require3(B);
            return new double[]{
                    A[0] + B[0],
                    A[1] + B[1],
                    A[2] + B[2]
            };
        }
    }

    // 5. Subtraction
    public static class Subtraction {

        public static double[] calculate(double[] A, double[] B) {
            require3(A);
            require3(B);
            return new double[]{
                    A[0] - B[0],
                    A[1] - B[1],
                    A[2] - B[2]
            };
        }
    }

    // 6. Multiplication
    public static class Multiplication {

        public static double[] calculate(double[] A, double k) {
            require3(A);
            return new double[]{
                    A[0] * k,
                    A[1] * k,
                    A[2] * k
            };
        }
    }

    // 7. Dot Product
    public static class DotProduct {

        public static double calculate(double[] A, double[] B) {
            require3(A);
            require3(B);
            return A[0] * B[0] +
                    A[1] * B[1] +
                    A[2] * B[2];
        }
    }

    // 8. Cross Product
    public static class CrossProduct {

        public static double[] calculate(double[] A, double[] B) {
            require3(A);
            require3(B);
            return new double[]{
                    A[1] * B[2] - A[2] * B[1],
                    A[2] * B[0] - A[0] * B[2],
                    A[0] * B[1] - A[1] * B[0]
            };
        }
    }

    // 9. Angle
    public static class Angle {

        public static double calculate(double[] A, double[] B) {
            require3(A);
            require3(B);
            double denominator =
                    Magnitude.calculate(A) * Magnitude.calculate(B);

            if (denominator == 0) {
                throw new IllegalArgumentException("Angle undefined");
            }

            double value = DotProduct.calculate(A, B) / denominator;

            value = Math.max(-1, Math.min(1, value));

            return Math.toDegrees(Math.acos(value));
        }
    }

    // 10. Parallel
    public static class Parallel {

        public static boolean check(double[] A, double[] B) {
            require3(A);
            require3(B);
            return Magnitude.calculate(
                    CrossProduct.calculate(A, B)
            ) < 1e-10;
        }
    }

    // 11. Perpendicular
    public static class Perpendicular {

        public static boolean check(double[] A, double[] B) {
            require3(A);
            require3(B);
            return Math.abs(
                    DotProduct.calculate(A, B)
            ) < 1e-10;
        }
    }

    // =====================================================================
    //  Vector transformation between coordinate systems.
    //
    //  Vectors:   Cartesian   {Ax, Ay, Az}
    //             Cylindrical {A_rho, A_phi, A_z}
    //             Spherical   {A_r, A_theta, A_phi}
    //
    //  P is the Cartesian position {x, y, z} of the point where the vector
    //  is located (the unit vectors change from point to point).
    //  Angles are in radians.
    // =====================================================================

    private static double phiOf(double[] P) {
        return Math.atan2(P[1], P[0]);
    }

    private static double thetaOf(double[] P) {
        double r = Magnitude.calculate(P);
        if (r == 0) {
            throw new IllegalArgumentException("Point at the origin");
        }
        return Math.acos(P[2] / r);
    }

    // 12. Cartesian -> Cylindrical
    public static class CartesianToCylindrical {

        public static double[] calculate(double[] A, double[] P) {
            require3(A);
            require3(P);
            double phi = phiOf(P);
            return new double[]{
                    A[0] * Math.cos(phi) + A[1] * Math.sin(phi),
                    -A[0] * Math.sin(phi) + A[1] * Math.cos(phi),
                    A[2]
            };
        }
    }

    // 13. Cylindrical -> Cartesian
    public static class CylindricalToCartesian {

        // point given in CYLINDRICAL coordinates (rho, phi, z)
        public static double[] calculateAtPoint(double[] A, double rho, double phi, double z) {
            return calculate(A, new double[]{
                    rho * Math.cos(phi), rho * Math.sin(phi), z});
        }

        public static double[] calculate(double[] A, double[] P) {
            require3(A);
            require3(P);
            double phi = phiOf(P);
            return new double[]{
                    A[0] * Math.cos(phi) - A[1] * Math.sin(phi),
                    A[0] * Math.sin(phi) + A[1] * Math.cos(phi),
                    A[2]
            };
        }
    }

    // 14. Cartesian -> Spherical
    public static class CartesianToSpherical {

        public static double[] calculate(double[] A, double[] P) {
            require3(A);
            require3(P);
            double theta = thetaOf(P);
            double phi = phiOf(P);
            return new double[]{
                    A[0] * Math.sin(theta) * Math.cos(phi)
                            + A[1] * Math.sin(theta) * Math.sin(phi)
                            + A[2] * Math.cos(theta),
                    A[0] * Math.cos(theta) * Math.cos(phi)
                            + A[1] * Math.cos(theta) * Math.sin(phi)
                            - A[2] * Math.sin(theta),
                    -A[0] * Math.sin(phi) + A[1] * Math.cos(phi)
            };
        }
    }

    // 15. Spherical -> Cartesian
    public static class SphericalToCartesian {

        // point given in SPHERICAL coordinates (r, theta, phi)
        public static double[] calculateAtPoint(double[] A, double r, double theta, double phi) {
            return calculate(A, new double[]{
                    r * Math.sin(theta) * Math.cos(phi),
                    r * Math.sin(theta) * Math.sin(phi),
                    r * Math.cos(theta)});
        }

        public static double[] calculate(double[] A, double[] P) {
            require3(A);
            require3(P);
            double theta = thetaOf(P);
            double phi = phiOf(P);
            return new double[]{
                    A[0] * Math.sin(theta) * Math.cos(phi)
                            + A[1] * Math.cos(theta) * Math.cos(phi)
                            - A[2] * Math.sin(phi),
                    A[0] * Math.sin(theta) * Math.sin(phi)
                            + A[1] * Math.cos(theta) * Math.sin(phi)
                            + A[2] * Math.cos(phi),
                    A[0] * Math.cos(theta) - A[1] * Math.sin(theta)
            };
        }
    }

    // 16. Cylindrical -> Spherical
    public static class CylindricalToSpherical {

        // point given in CYLINDRICAL coordinates (rho, phi, z)
        public static double[] calculateAtPoint(double[] A, double rho, double phi, double z) {
            return calculate(A, new double[]{
                    rho * Math.cos(phi), rho * Math.sin(phi), z});
        }

        public static double[] calculate(double[] A, double[] P) {
            require3(A);
            require3(P);
            return CartesianToSpherical.calculate(
                    CylindricalToCartesian.calculate(A, P), P);
        }
    }

    // 17. Spherical -> Cylindrical
    public static class SphericalToCylindrical {

        // point given in SPHERICAL coordinates (r, theta, phi)
        public static double[] calculateAtPoint(double[] A, double r, double theta, double phi) {
            return calculate(A, new double[]{
                    r * Math.sin(theta) * Math.cos(phi),
                    r * Math.sin(theta) * Math.sin(phi),
                    r * Math.cos(theta)});
        }

        public static double[] calculate(double[] A, double[] P) {
            require3(A);
            require3(P);
            return CartesianToCylindrical.calculate(
                    SphericalToCartesian.calculate(A, P), P);
        }
    }

    // =====================================================================
    //  Extra mathematical operations
    // =====================================================================

    // 18. Scalar Projection of A on B   ( A . B / |B| )
    public static class ScalarProjection {

        public static double calculate(double[] A, double[] B) {
            require3(A);
            require3(B);
            double mag = Magnitude.calculate(B);

            if (mag == 0) {
                throw new IllegalArgumentException("Cannot project on a zero vector");
            }

            return DotProduct.calculate(A, B) / mag;
        }
    }

    // 19. Vector Projection of A on B   ( (A . B / |B|^2) B )
    public static class VectorProjection {

        public static double[] calculate(double[] A, double[] B) {
            require3(A);
            require3(B);
            double mag = Magnitude.calculate(B);

            if (mag == 0) {
                throw new IllegalArgumentException("Cannot project on a zero vector");
            }

            return Multiplication.calculate(
                    B, DotProduct.calculate(A, B) / (mag * mag));
        }
    }

    // 20. Direction Cosines   {cos(alpha), cos(beta), cos(gamma)}
    //     angles that A makes with the x, y and z axes
    public static class DirectionCosines {

        public static double[] calculate(double[] A) {
            require3(A);
            return UnitVector.calculate(A);
        }

        // the three angles in degrees
        public static double[] anglesInDegrees(double[] A) {
            double[] c = calculate(A);
            return new double[]{
                    Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, c[0])))),
                    Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, c[1])))),
                    Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, c[2]))))
            };
        }
    }

    // 21. Scalar Triple Product   A . (B x C)
    public static class ScalarTripleProduct {

        public static double calculate(double[] A, double[] B, double[] C) {
            require3(A);
            require3(B);
            require3(C);
            return DotProduct.calculate(A, CrossProduct.calculate(B, C));
        }
    }

    // 22. Vector Triple Product   A x (B x C)
    public static class VectorTripleProduct {

        public static double[] calculate(double[] A, double[] B, double[] C) {
            require3(A);
            require3(B);
            require3(C);
            return CrossProduct.calculate(A, CrossProduct.calculate(B, C));
        }
    }

    // 23. Volume of the parallelepiped formed by A, B, C   |A . (B x C)|
    public static class Volume {

        public static double calculate(double[] A, double[] B, double[] C) {
            return Math.abs(ScalarTripleProduct.calculate(A, B, C));
        }
    }

    // 24. Coplanar: three vectors lie in the same plane  (triple product = 0)
    public static class Coplanar {

        public static boolean check(double[] A, double[] B, double[] C) {
            return Math.abs(ScalarTripleProduct.calculate(A, B, C)) < 1e-10;
        }
    }

    // 25. Areas
    public static class Area {

        // parallelogram formed by A and B   |A x B|
        public static double parallelogram(double[] A, double[] B) {
            require3(A);
            require3(B);
            return Magnitude.calculate(CrossProduct.calculate(A, B));
        }

        // triangle formed by A and B   |A x B| / 2
        public static double triangle(double[] A, double[] B) {
            return parallelogram(A, B) / 2;
        }
    }

    // 26. Unit vector normal to the plane of A and B   (A x B) / |A x B|
    public static class UnitNormal {

        public static double[] calculate(double[] A, double[] B) {
            require3(A);
            require3(B);
            double[] n = CrossProduct.calculate(A, B);

            if (Magnitude.calculate(n) < 1e-10) {
                throw new IllegalArgumentException(
                        "Parallel vectors do not define a plane");
            }

            return UnitVector.calculate(n);
        }
    }
}

