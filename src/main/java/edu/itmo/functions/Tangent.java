package edu.itmo.functions;

public class Tangent {

    private static final double PI = 3.14159265358979323846264338327950288;
    private static final double EPS = 1e-12;
    private static final int MAX_TERMS = 1000;

    public static double tan(double x) {
        double normalized = normalize(x);
        double sin = sinSeries(normalized);
        double cos = cosSeries(normalized);
        if (abs(cos) < EPS) {
            return Double.NaN;
        }
        return sin / cos;
    }

    private static double normalize(double x) {
        double twoPi = 2.0 * PI;
        double reduced = x % twoPi;
        if (reduced > PI) {
            reduced -= twoPi;
        } else if (reduced < -PI) {
            reduced += twoPi;
        }
        return reduced;
    }

    // sin(x) = x - x^3/3! + x^5/5! - ...
    private static double sinSeries(double x) {
        double term = x;
        double sum = x;
        for (int n = 1; n < MAX_TERMS; n++) {
            term *= -1.0 * x * x / ((2.0 * n) * (2.0 * n + 1.0));
            sum += term;
            if (abs(term) < EPS) {
                break;
            }
        }
        return sum;
    }

    // cos(x) = 1 - x^2/2! + x^4/4! - ...
    private static double cosSeries(double x) {
        double term = 1.0;
        double sum = 1.0;
        for (int n = 1; n < MAX_TERMS; n++) {
            term *= -1.0 * x * x / ((2.0 * n - 1.0) * (2.0 * n));
            sum += term;
            if (abs(term) < EPS) {
                break;
            }
        }
        return sum;
    }

    private static double abs(double value) {
        return value < 0 ? -value : value;
    }
}
