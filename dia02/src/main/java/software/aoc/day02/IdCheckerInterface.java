package software.aoc.day02;

/** Strategy: contrato de "ID invalido". El orquestador depende de esta abstraccion (DIP). */
public interface IdCheckerInterface {
    boolean isInvalid(long n);
}
