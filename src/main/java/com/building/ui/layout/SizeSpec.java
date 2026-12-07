package com.building.ui.layout;

public class SizeSpec {
    public enum Type {
        FIXED,
        PROPORTIONAL,
        FILL,
        PREFERRED
    }

    private final Type type;
    private final double value;
    private final int minSize;
    private final int maxSize;

    private SizeSpec(Type type, double value, int minSize, int maxSize) {
        if (minSize < 0 || maxSize < 0 || minSize > maxSize) {
            throw new IllegalArgumentException("minSize and maxSize must be non-negative and minSize must not exceed maxSize");
        }
        this.type = type;
        this.value = value;
        this.minSize = minSize;
        this.maxSize = maxSize;
    }

    public static SizeSpec fixed(int size) {
        return new SizeSpec(Type.FIXED, size, size, size);
    }

    public static SizeSpec fixed(int size, int minSize, int maxSize) {
        return new SizeSpec(Type.FIXED, size, minSize, maxSize);
    }

    public static SizeSpec proportional(double proportion) {
        return new SizeSpec(Type.PROPORTIONAL, proportion, 0, Integer.MAX_VALUE);
    }

    public static SizeSpec fill() {
        return new SizeSpec(Type.FILL, 0, 0, Integer.MAX_VALUE);
    }

    public static SizeSpec preferred() {
        return new SizeSpec(Type.PREFERRED, 0, 0, Integer.MAX_VALUE);
    }

    public Type getType() {
        return type;
    }

    public double getValue() {
        return value;
    }

    public int getMinSize() {
        return minSize;
    }

    public int getMaxSize() {
        return maxSize;
    }
}
