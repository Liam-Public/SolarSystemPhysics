package a24.sim3.physics;

import java.text.DecimalFormat;

public class Vector implements Cloneable {
    public double x;
    public double y;

    public Vector(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Vector() {
        this(0, 0);
    }

    public Vector(Vector from, Vector to) {
        this(to.x - from.x, to.y - from.y);
    }

    public void set(Vector vector) {
        this.x = vector.x;
        this.y = vector.y;
    }

    public void set(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void add(Vector vector) {
        x += vector.x;
        y += vector.y;
    }

    public void subtract(Vector vector) {
        x -= vector.x;
        y -= vector.y;
    }

    public void multiply(double scalar) {
        x *= scalar;
        y *= scalar;
    }

    public void multiply(Vector vector) {
        x *= vector.x;
        y *= vector.y;
    }

    public void divide(double scalar) {
        x /= scalar;
        y /= scalar;
    }

    public void divide(Vector vector) {
        x /= vector.x;
        y /= vector.y;
    }

    public double dotProduct(Vector vector) {
        return vector.x * x + vector.y * y;
    }

    public double getAngle() {
        return Math.atan2(y, x);
    }

    public double getAngleBetweenVectors(Vector vector) {
        return Math.atan2(vector.y - y, vector.x - x);
    }

    public double getLength() {
        return Math.sqrt(Math.pow(x, 2) + Math.pow(y, 2));
    }

    public double getDistance(Vector vector) {
        return Math.sqrt(Math.pow(x - vector.x, 2) + Math.pow(y - vector.y, 2));
    }

    public Vector getNormalized() {
        double length = getLength();
        return new Vector(x * 1/length, y * 1/length);
    }

    public boolean isNull() {
        return x == 0 && y == 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Vector vector = (Vector) o;
        return x == vector.x && y == vector.y;
    }

    @Override
    public Object clone() {
        return new Vector(x, y);
    }

    @Override
    public int hashCode() {
        return (int)(x * 31 + y);
    }

    @Override
    public String toString() {
        DecimalFormat decimalFormat = new DecimalFormat("0.###E0");
        return "{x=" + decimalFormat.format(x) + ", y=" + decimalFormat.format(y) + "}";
    }
}
