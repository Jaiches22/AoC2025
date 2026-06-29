package software.aoc.day06;

import java.util.List;

/**
 * Value Object: un problema de la hoja. Guarda sus lineas de numeros (con padding),
 * el rango de columnas [start, end) y el operador. Inmutable (copia defensiva).
 */
public final class ProblemVO {
    private final List<String> numberLines;
    private final int columnStart;
    private final int columnEnd;
    private final char operator;

    public ProblemVO(List<String> numberLines, int columnStart, int columnEnd, char operator) {
        this.numberLines = List.copyOf(numberLines);
        this.columnStart = columnStart;
        this.columnEnd = columnEnd;
        this.operator = operator;
    }

    public List<String> numberLines() { return numberLines; }
    public int columnStart() { return columnStart; }
    public int columnEnd() { return columnEnd; }
    public char operator() { return operator; }
}
