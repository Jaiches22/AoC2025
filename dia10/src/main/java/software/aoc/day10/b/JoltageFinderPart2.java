package software.aoc.day10.b;

import software.aoc.day10.ButtonVO;
import software.aoc.day10.JoltageFinderInterface;
import software.aoc.day10.JoltageMachineVO;

import java.util.ArrayList;
import java.util.List;

/**
 * Parte 2. Pulsar un botón incrementa en 1 cada contador que afecta. Sea x_b el numero de
 * veces que se pulsa el boton b: para cada contador i se cumple la ecuacion
 * suma de x_b (sobre los botones que tocan i) = objetivo_i. Hay que minimizar la suma de
 * pulsaciones sujeta a x_b entero no negativo.
 *
 * Es un sistema lineal con variables enteras. Se reduce la matriz [A | objetivo] a su forma
 * escalonada reducida con aritmetica de fracciones exactas (sin redondeos) y quedan unas pocas
 * variables libres (el sistema tiene como mucho 3 grados de libertad). Cada variable basica
 * queda determinada por las libres. Se enumeran los valores enteros de las libres dentro de su
 * cota (una variable libre no puede superar el menor de los objetivos de los contadores que
 * toca) y, para cada combinacion valida (basicas enteras y no negativas), se toma la suma
 * minima. Asi se obtiene el optimo entero exacto.
 */
public final class JoltageFinderPart2 implements JoltageFinderInterface {

    @Override
    public long solve(JoltageMachineVO machine) {
        int[] target = machine.joltages();
        List<ButtonVO> buttons = machine.buttons();
        int counters = target.length;
        int variables = buttons.size();

        Fraction[][] matrix = buildAugmentedMatrix(target, buttons, counters, variables);
        int rank = reduceToRowEchelon(matrix, counters, variables);

        boolean[] isPivotColumn = markPivotColumns(matrix, rank, variables);
        List<Integer> freeColumns = collectFreeColumns(isPivotColumn, variables);
        int[] freeBounds = boundsForFreeVariables(freeColumns, buttons, target);

        return minimizePresses(matrix, rank, variables, freeColumns, freeBounds);
    }

    private Fraction[][] buildAugmentedMatrix(int[] target, List<ButtonVO> buttons, int counters, int variables) {
        Fraction[][] matrix = new Fraction[counters][variables + 1];
        for (int row = 0; row < counters; row++) {
            for (int col = 0; col < variables; col++) {
                matrix[row][col] = Fraction.ZERO;
            }
            matrix[row][variables] = Fraction.of(target[row]);
        }
        for (int col = 0; col < variables; col++) {
            for (int counter : buttons.get(col).indices()) {
                matrix[counter][col] = Fraction.ONE;
            }
        }
        return matrix;
    }

    /** Gauss-Jordan exacto. Devuelve el rango; tras la llamada la fila r tiene su pivote normalizado a 1. */
    private int reduceToRowEchelon(Fraction[][] matrix, int counters, int variables) {
        int rank = 0;
        for (int col = 0; col < variables && rank < counters; col++) {
            int pivot = -1;
            for (int row = rank; row < counters; row++) {
                if (!matrix[row][col].isZero()) {
                    pivot = row;
                    break;
                }
            }
            if (pivot < 0) {
                continue;
            }
            Fraction[] swap = matrix[rank];
            matrix[rank] = matrix[pivot];
            matrix[pivot] = swap;

            Fraction inverse = matrix[rank][col].inverse();
            for (int c = 0; c <= variables; c++) {
                matrix[rank][c] = matrix[rank][c].times(inverse);
            }
            for (int row = 0; row < counters; row++) {
                if (row != rank && !matrix[row][col].isZero()) {
                    Fraction factor = matrix[row][col];
                    for (int c = 0; c <= variables; c++) {
                        matrix[row][c] = matrix[row][c].minus(factor.times(matrix[rank][c]));
                    }
                }
            }
            rank++;
        }
        return rank;
    }

    private boolean[] markPivotColumns(Fraction[][] matrix, int rank, int variables) {
        boolean[] isPivotColumn = new boolean[variables];
        for (int row = 0; row < rank; row++) {
            for (int col = 0; col < variables; col++) {
                if (!matrix[row][col].isZero()) {
                    isPivotColumn[col] = true;
                    break;
                }
            }
        }
        return isPivotColumn;
    }

    private List<Integer> collectFreeColumns(boolean[] isPivotColumn, int variables) {
        List<Integer> freeColumns = new ArrayList<>();
        for (int col = 0; col < variables; col++) {
            if (!isPivotColumn[col]) {
                freeColumns.add(col);
            }
        }
        return freeColumns;
    }

    private int[] boundsForFreeVariables(List<Integer> freeColumns, List<ButtonVO> buttons, int[] target) {
        int[] bounds = new int[freeColumns.size()];
        for (int k = 0; k < freeColumns.size(); k++) {
            int min = Integer.MAX_VALUE;
            for (int counter : buttons.get(freeColumns.get(k)).indices()) {
                min = Math.min(min, target[counter]);
            }
            bounds[k] = (min == Integer.MAX_VALUE) ? 0 : min;
        }
        return bounds;
    }

    private long minimizePresses(Fraction[][] matrix, int rank, int variables,
                                 List<Integer> freeColumns, int[] freeBounds) {
        return search(0, new int[freeColumns.size()], matrix, rank, variables, freeColumns, freeBounds);
    }

    private long search(int depth, int[] freeValues, Fraction[][] matrix, int rank, int variables,
                        List<Integer> freeColumns, int[] freeBounds) {
        if (depth == freeColumns.size()) {
            return evaluate(freeValues, matrix, rank, variables, freeColumns);
        }
        long best = Long.MAX_VALUE;
        for (int value = 0; value <= freeBounds[depth]; value++) {
            freeValues[depth] = value;
            best = Math.min(best, search(depth + 1, freeValues, matrix, rank, variables, freeColumns, freeBounds));
        }
        return best;
    }

    private long evaluate(int[] freeValues, Fraction[][] matrix, int rank, int variables, List<Integer> freeColumns) {
        long total = 0;
        for (int value : freeValues) {
            total += value;
        }
        for (int row = 0; row < rank; row++) {
            Fraction value = matrix[row][variables];
            for (int k = 0; k < freeColumns.size(); k++) {
                Fraction coefficient = matrix[row][freeColumns.get(k)];
                if (!coefficient.isZero()) {
                    value = value.minus(coefficient.times(Fraction.of(freeValues[k])));
                }
            }
            if (!value.isInteger() || value.isNegative()) {
                return Long.MAX_VALUE; // combinacion invalida: descartada por el minimo
            }
            total += value.toLong();
        }
        return total;
    }

    /** Fraccion exacta inmutable. Mantiene la eliminacion libre de errores de redondeo. */
    private static final class Fraction {
        static final Fraction ZERO = new Fraction(0, 1);
        static final Fraction ONE = new Fraction(1, 1);

        private final long numerator;
        private final long denominator;

        private Fraction(long numerator, long denominator) {
            if (denominator < 0) {
                numerator = -numerator;
                denominator = -denominator;
            }
            long divisor = gcd(Math.abs(numerator), denominator);
            this.numerator = numerator / divisor;
            this.denominator = denominator / divisor;
        }

        static Fraction of(long value) {
            return new Fraction(value, 1);
        }

        boolean isZero() {
            return numerator == 0;
        }

        boolean isNegative() {
            return numerator < 0;
        }

        boolean isInteger() {
            return denominator == 1;
        }

        long toLong() {
            return numerator;
        }

        Fraction inverse() {
            return new Fraction(denominator, numerator);
        }

        Fraction times(Fraction other) {
            return new Fraction(numerator * other.numerator, denominator * other.denominator);
        }

        Fraction minus(Fraction other) {
            return new Fraction(numerator * other.denominator - other.numerator * denominator,
                    denominator * other.denominator);
        }

        private static long gcd(long a, long b) {
            while (b != 0) {
                long temp = b;
                b = a % b;
                a = temp;
            }
            return a == 0 ? 1 : a;
        }
    }
}
