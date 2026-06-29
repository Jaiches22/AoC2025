package software.aoc.day06;

import java.util.List;

/**
 * Context: evalua UN problema combinando COMO se leen los numeros (Strategy inyectada)
 * con QUE operacion se aplica (segun el operador del problema). DIP: depende de la
 * interfaz de lectura, no de una implementacion.
 */
public class ProblemEvaluator {
    private final NumberReaderInterface reader;

    public ProblemEvaluator(NumberReaderInterface reader) {
        this.reader = reader;
    }

    public long evaluate(ProblemVO problem) {
        List<Long> numbers = reader.readNumbers(problem);
        return Operation.fromSymbol(problem.operator()).apply(numbers);
    }
}
