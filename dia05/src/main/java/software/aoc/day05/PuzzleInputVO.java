package software.aoc.day05;

import java.util.List;

/** Value Object: agrupa la salida del parser (rangos + IDs disponibles). */
public record PuzzleInputVO(List<RangeVO> ranges, List<Long> availableIds) {}
