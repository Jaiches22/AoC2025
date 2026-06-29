package software.aoc.day07;

/** Value Object: una posicion (fila, columna) con navegacion trivial. Inmutable. */
public record PositionVO(int row, int col) {
    public PositionVO below() { return new PositionVO(row + 1, col); }
    public PositionVO left()  { return new PositionVO(row, col - 1); }
    public PositionVO right() { return new PositionVO(row, col + 1); }
}
