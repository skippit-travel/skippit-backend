package com.skippit.provider;

public class SupplierException extends RuntimeException {
    public enum Kind { REFUSED, UNKNOWN, BUSY }

    private final Kind kind;

    public SupplierException(Kind kind, String message) {
        super(message);
        this.kind = kind;
    }

    public Kind kind() {
        return kind;
    }

    public static SupplierException refused(String message) {
        return new SupplierException(Kind.REFUSED, message);
    }

    public static SupplierException busy(String message) {
        return new SupplierException(Kind.BUSY, message);
    }

    public static SupplierException unknown(String message) {
        return new SupplierException(Kind.UNKNOWN, message);
    }
}
