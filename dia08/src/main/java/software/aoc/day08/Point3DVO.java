package software.aoc.day08;

/** Value Object inmutable: coordenadas 3D + distancia al cuadrado (long, exacta). */
public record Point3DVO(int x, int y, int z) {
    public long squaredDistanceTo(Point3DVO other) {
        long dx = (long) (this.x - other.x);
        long dy = (long) (this.y - other.y);
        long dz = (long) (this.z - other.z);
        return dx * dx + dy * dy + dz * dz;
    }

    @Override public String toString() { return "(" + x + "," + y + "," + z + ")"; }
}
