package com.example.pathmaker;

public record CoordinatePoint(int x, int y, int z) {
    @Override
    public String toString() {
        return "(" + x + "," + y + "," + z + ")";
    }
}
