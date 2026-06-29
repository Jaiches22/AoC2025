package software.aoc.day04;

/** Strategy: contrato de conteo. El orquestador depende de esta abstraccion (DIP). */
public interface RollCounterInterface {
    long count(PaperGridModel grid);
}
