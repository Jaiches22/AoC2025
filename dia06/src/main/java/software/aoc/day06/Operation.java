package software.aoc.day06;

import java.util.List;

/**
 * Strategy embebido (enum): la operacion a aplicar (+ o *). Cada constante sabe
 * aplicarse. fromSymbol traduce el caracter del operador a la constante. OCP: anadir
 * una operacion es anadir una constante.
 */
public enum Operation {
    ADD {
        @Override public long apply(List<Long> operands) {
            return operands.stream().mapToLong(Long::longValue).sum();
        }
    },
    MULTIPLY {
        @Override public long apply(List<Long> operands) {
            long result = 1;
            for (long v : operands) result *= v;
            return result;
        }
    };

    public abstract long apply(List<Long> operands);

    public static Operation fromSymbol(char symbol) {
        return switch (symbol) {
            case '+' -> ADD;
            case '*' -> MULTIPLY;
            default -> throw new IllegalArgumentException("Operador desconocido: " + symbol);
        };
    }
}
