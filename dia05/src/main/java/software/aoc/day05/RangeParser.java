package software.aoc.day05;

import java.util.List;

/** Parser: dos secciones separadas por una linea en blanco (rangos + IDs). SRP. */
public class RangeParser {

    public PuzzleInputVO parse(List<String> lines) {
        int blankIndex = lines.indexOf("");

        List<RangeVO> ranges = lines.subList(0, blankIndex).stream()
                .filter(l -> !l.isBlank())
                .map(this::parseRange)
                .toList();

        List<Long> ids = lines.subList(blankIndex + 1, lines.size()).stream()
                .filter(l -> !l.isBlank())
                .map(Long::parseLong)
                .toList();

        return new PuzzleInputVO(ranges, ids);
    }

    private RangeVO parseRange(String line) {
        String[] parts = line.split("-");
        return new RangeVO(Long.parseLong(parts[0]), Long.parseLong(parts[1]));
    }
}
