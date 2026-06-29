package software.aoc.day10;

import java.util.List;

/** Máquina vista como problema de joltage (Parte 2): contadores objetivo y botones. */
public record JoltageMachineVO(int[] joltages, List<ButtonVO> buttons) {

    public JoltageMachineVO {
        joltages = joltages.clone();    // copia defensiva al construir
        buttons = List.copyOf(buttons);
    }

    @Override
    public int[] joltages() {
        return joltages.clone();        // copia defensiva al exponer: VO inmutable
    }
}
