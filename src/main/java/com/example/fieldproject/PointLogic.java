package com.example.fieldproject;

/**
 * Logic for point operations: addition, subtraction, scalar multiplication
 * and distance. Points can be given in Cartesian, Cylindrical or Spherical
 * coordinates.
 *
 * Point formats (angles are in DEGREES):
 *   CARTESIAN   -> {x, y, z}
 *   CYLINDRICAL -> {rho, phi, z}      rho >= 0, phi = azimuth angle from +x axis
 *   SPHERICAL   -> {r, theta, phi}    r >= 0, theta = angle from +z axis (0..180),
 *                                     phi = azimuth angle from +x axis
 *
 * All operations are done in Cartesian coordinates internally, because adding
 * or scaling cylindrical/spherical coordinates directly gives wrong results.
 * The answer is then converted to the requested result system.
 */
public class PointLogic {

    public enum CoordinateSystem {
        CARTESIAN, CYLINDRICAL, SPHERICAL
    }

    private static final double EPS = 1e-10;

    private PointLogic() {}

    // ------------------------------------------------------------------
    // Public operations
    // ------------------------------------------------------------------

    /** Returns A + B, with each point in its own system and the result in resultSystem. */
    public static double[] add(double[] a, CoordinateSystem sysA,
                               double[] b, CoordinateSystem sysB,
                               CoordinateSystem resultSystem) {
        double[] ca = toCartesian(a, sysA);
        double[] cb = toCartesian(b, sysB);
        double[] sum = {ca[0] + cb[0], ca[1] + cb[1], ca[2] + cb[2]};
        return fromCartesian(sum, resultSystem);
    }

    /** Returns A - B, with each point in its own system and the result in resultSystem. */
    public static double[] subtract(double[] a, CoordinateSystem sysA,
                                    double[] b, CoordinateSystem sysB,
                                    CoordinateSystem resultSystem) {
        double[] ca = toCartesian(a, sysA);
        double[] cb = toCartesian(b, sysB);
        double[] diff = {ca[0] - cb[0], ca[1] - cb[1], ca[2] - cb[2]};
        return fromCartesian(diff, resultSystem);
    }

    /** Returns k * A, with A in sysA and the result in resultSystem. */
    public static double[] multiplyByScalar(double[] a, CoordinateSystem sysA,
                                            double k, CoordinateSystem resultSystem) {
        double[] ca = toCartesian(a, sysA);
        double[] scaled = {k * ca[0], k * ca[1], k * ca[2]};
        return fromCartesian(scaled, resultSystem);
    }

    /** Returns the distance between A and B (each in its own system). */
    public static double distance(double[] a, CoordinateSystem sysA,
                                  double[] b, CoordinateSystem sysB) {
        double[] ca = toCartesian(a, sysA);
        double[] cb = toCartesian(b, sysB);
        double dx = cb[0] - ca[0];
        double dy = cb[1] - ca[1];
        double dz = cb[2] - ca[2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** Returns the midpoint of A and B in resultSystem (bonus helper). */
    public static double[] midpoint(double[] a, CoordinateSystem sysA,
                                    double[] b, CoordinateSystem sysB,
                                    CoordinateSystem resultSystem) {
        double[] ca = toCartesian(a, sysA);
        double[] cb = toCartesian(b, sysB);
        double[] mid = {(ca[0] + cb[0]) / 2, (ca[1] + cb[1]) / 2, (ca[2] + cb[2]) / 2};
        return fromCartesian(mid, resultSystem);
    }

    // ------------------------------------------------------------------
    // Convenience overloads: everything in the same system
    // ------------------------------------------------------------------

    public static double[] add(double[] a, double[] b, CoordinateSystem sys) {
        return add(a, sys, b, sys, sys);
    }

    public static double[] subtract(double[] a, double[] b, CoordinateSystem sys) {
        return subtract(a, sys, b, sys, sys);
    }

    public static double[] multiplyByScalar(double[] a, double k, CoordinateSystem sys) {
        return multiplyByScalar(a, sys, k, sys);
    }

    public static double distance(double[] a, double[] b, CoordinateSystem sys) {
        return distance(a, sys, b, sys);
    }

    // ------------------------------------------------------------------
    // Conversion helpers
    // (you can replace these with calls to ConversionLogic if it already
    //  has the same conversions)
    // ------------------------------------------------------------------

    /** Converts a point from the given system to Cartesian {x, y, z}. */
    public static double[] toCartesian(double[] p, CoordinateSystem sys) {
        validate(p, sys);
        switch (sys) {
            case CYLINDRICAL: {
                double rho = p[0];
                double phi = Math.toRadians(p[1]);
                return clean(new double[]{rho * Math.cos(phi), rho * Math.sin(phi), p[2]});
            }
            case SPHERICAL: {
                double r = p[0];
                double theta = Math.toRadians(p[1]);
                double phi = Math.toRadians(p[2]);
                return clean(new double[]{
                        r * Math.sin(theta) * Math.cos(phi),
                        r * Math.sin(theta) * Math.sin(phi),
                        r * Math.cos(theta)});
            }
            default:
                return new double[]{p[0], p[1], p[2]};
        }
    }

    /** Converts a Cartesian point {x, y, z} to the given system. */
    public static double[] fromCartesian(double[] c, CoordinateSystem sys) {
        validate(c, CoordinateSystem.CARTESIAN);
        double x = c[0], y = c[1], z = c[2];
        switch (sys) {
            case CYLINDRICAL: {
                double rho = Math.sqrt(x * x + y * y);
                double phi = Math.toDegrees(Math.atan2(y, x));
                return clean(new double[]{rho, phi, z});
            }
            case SPHERICAL: {
                double r = Math.sqrt(x * x + y * y + z * z);
                double theta = (r < EPS) ? 0 : Math.toDegrees(Math.acos(z / r));
                double phi = Math.toDegrees(Math.atan2(y, x));
                return clean(new double[]{r, theta, phi});
            }
            default:
                return clean(new double[]{x, y, z});
        }
    }

    // ------------------------------------------------------------------
    // Formatting
    // ------------------------------------------------------------------

    /** Formats a point for display, e.g. "(2.0000, 45.0000°, 3.0000)" for cylindrical. */
    public static String format(double[] p, CoordinateSystem sys) {
        validate(p, sys);
        switch (sys) {
            case CYLINDRICAL:
                return String.format("(ρ = %.4f, φ = %.4f°, z = %.4f)", p[0], p[1], p[2]);
            case SPHERICAL:
                return String.format("(r = %.4f, θ = %.4f°, φ = %.4f°)", p[0], p[1], p[2]);
            default:
                return String.format("(x = %.4f, y = %.4f, z = %.4f)", p[0], p[1], p[2]);
        }
    }

    // ------------------------------------------------------------------
    // Internal utilities
    // ------------------------------------------------------------------

    private static void validate(double[] p, CoordinateSystem sys) {
        if (sys == null) {
            throw new IllegalArgumentException("Coordinate system must be specified.");
        }
        if (p == null || p.length != 3) {
            throw new IllegalArgumentException("A point must have exactly 3 values.");
        }
        if (sys == CoordinateSystem.CYLINDRICAL && p[0] < 0) {
            throw new IllegalArgumentException("Cylindrical ρ must be >= 0.");
        }
        if (sys == CoordinateSystem.SPHERICAL) {
            if (p[0] < 0) {
                throw new IllegalArgumentException("Spherical r must be >= 0.");
            }
            if (p[1] < 0 || p[1] > 180) {
                throw new IllegalArgumentException("Spherical θ must be between 0° and 180°.");
            }
        }
    }

    /** Removes floating-point noise such as 6.1e-17 and -0.0. */
    private static double[] clean(double[] p) {
        for (int i = 0; i < p.length; i++) {
            if (Math.abs(p[i]) < EPS) {
                p[i] = 0.0;
            }
        }
        return p;
    }
}