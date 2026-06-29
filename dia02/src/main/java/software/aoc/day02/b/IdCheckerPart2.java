package software.aoc.day02.b;

import software.aoc.day02.IdCheckerInterface;

/**
 * ConcreteStrategy Parte 2: invalido si alguna unidad (periodo divisor de la longitud)
 * repetida >=2 veces reconstruye el numero. OCP: clase nueva, no se toca la Parte 1.
 */
public class IdCheckerPart2 implements IdCheckerInterface {
    @Override
    public boolean isInvalid(long n) {
        String s = Long.toString(n);
        int len = s.length();
        for (int period = 1; period <= len / 2; period++) {
            if (len % period != 0) continue;
            String unit = s.substring(0, period);
            if (unit.repeat(len / period).equals(s)) return true;
        }
        return false;
    }
}
