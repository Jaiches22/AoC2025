package software.aoc.day08;

/** Value Object: un par conectado. xProduct castea a long ANTES de multiplicar (evita overflow). */
public record ConnectionVO(Point3DVO from, Point3DVO to) {
    public long xProduct() { return (long) from.x() * to.x(); }

    @Override public String toString() { return from + " <-> " + to; }
}
