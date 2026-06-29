package software.aoc.day02.a;

import software.aoc.day02.IdCheckerInterface;

/** ConcreteStrategy Parte 1: invalido si el texto son dos mitades iguales (repetido x2). */
public class IdCheckerPart1 implements IdCheckerInterface {
    @Override
    public boolean isInvalid(long n) {
        String s = Long.toString(n);
        int len = s.length();
        if (len % 2 != 0) return false;
        return s.substring(0, len / 2).equals(s.substring(len / 2));
    }
}
