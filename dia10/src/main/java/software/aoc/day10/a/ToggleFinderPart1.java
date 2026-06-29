package software.aoc.day10.a;

import software.aoc.day10.ButtonVO;
import software.aoc.day10.ToggleFinderInterface;
import software.aoc.day10.ToggleMachineVO;

import java.util.List;

/**
 * Parte 1. El toggle es una suma XOR sobre GF(2): cada botón se pulsa 0 o 1 veces, porque
 * pulsarlo dos veces se anula. Se busca el subconjunto de botones de menor tamaño cuyo XOR
 * de máscaras iguala el patrón objetivo. El recuento de bits del subconjunto es el número
 * de pulsaciones.
 */
public final class ToggleFinderPart1 implements ToggleFinderInterface {

    @Override
    public int solve(ToggleMachineVO machine) {
        List<ButtonVO> buttons = machine.buttons();
        int n = buttons.size();
        long target = machine.targetMask();

        int best = Integer.MAX_VALUE;
        for (int subset = 0; subset < (1 << n); subset++) {
            long xor = 0;
            for (int j = 0; j < n; j++) {
                if ((subset & (1 << j)) != 0) {
                    xor ^= buttons.get(j).bitmask();
                }
            }
            if (xor == target) {
                best = Math.min(best, Integer.bitCount(subset));
            }
        }
        return best;
    }
}
