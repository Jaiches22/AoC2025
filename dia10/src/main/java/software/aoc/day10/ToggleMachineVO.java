package software.aoc.day10;

import java.util.List;

/** Máquina vista como problema de luces (Parte 1): número de luces, patrón objetivo y botones. */
public record ToggleMachineVO(int lightCount, long targetMask, List<ButtonVO> buttons) {

    public ToggleMachineVO {
        buttons = List.copyOf(buttons); // copia defensiva: VO inmutable
    }
}
