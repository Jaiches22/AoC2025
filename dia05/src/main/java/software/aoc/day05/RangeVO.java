package software.aoc.day05;

/**
 * Value Object inmutable: un rango [start, end]. Validacion en el constructor compacto.
 * contains y size viven aqui porque son operaciones del propio rango (alta cohesion).
 */
public record RangeVO(long start, long end) {
    public RangeVO {
        if (start > end) throw new IllegalArgumentException("start must be <= end");
    }

    public boolean contains(long id) {
        return id >= start && id <= end;
    }

    public long size() {
        return end - start + 1;
    }
}
