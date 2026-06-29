package software.aoc.day06;

import java.util.List;

/** Strategy: como se leen los numeros de un problema (por filas o por columnas). */
public interface NumberReaderInterface {
    List<Long> readNumbers(ProblemVO problem);
}
