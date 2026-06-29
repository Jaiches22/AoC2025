package software.aoc.day04;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Parser: convierte List<String> en un PaperGridModel, creando un CellVO por cada rollo. SRP. */
public class GridParser {

    private static final char ROLL = '@';

    public PaperGridModel parse(List<String> lines) {
        Set<CellVO> rolls = new HashSet<>();
        for (int r = 0; r < lines.size(); r++) {
            String line = lines.get(r);
            for (int c = 0; c < line.length(); c++) {
                if (line.charAt(c) == ROLL) {
                    rolls.add(new CellVO(r, c));
                }
            }
        }
        return new PaperGridModel(rolls);
    }
}
