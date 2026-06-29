package software.aoc.day10;

import java.util.List;

/**
 * Un botón de la máquina: los índices que afecta y su máscara de bits precalculada.
 * En la Parte 1 el botón invierte (toggle) esos índices; en la Parte 2 incrementa esos contadores.
 */
public record ButtonVO(List<Integer> indices, long bitmask) {

    public ButtonVO {
        indices = List.copyOf(indices); // copia defensiva: VO inmutable
    }

    /** Construye el botón a partir de sus índices, precalculando la máscara de bits. */
    public ButtonVO(List<Integer> indices) {
        this(indices, computeMask(indices));
    }

    private static long computeMask(List<Integer> indices) {
        long mask = 0;
        for (int index : indices) {
            mask |= (1L << index);
        }
        return mask;
    }
}
