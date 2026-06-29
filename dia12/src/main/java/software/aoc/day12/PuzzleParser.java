package software.aoc.day12;

import java.util.ArrayList;
import java.util.List;

/**
 * Parser: detecta cabeceras de forma ("0:", "1:"...) y lineas de region ("42x47: ...").
 * Cuenta las celdas ocupadas ('#') de cada forma a partir de sus filas. SRP.
 */
public class PuzzleParser {

    public PuzzleInputVO parse(List<String> lines) {
        List<ShapeVO> shapes = new ArrayList<>();
        List<RegionVO> regions = new ArrayList<>();
        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) { i++; continue; }
            if (isShapeHeader(line)) {
                int index = Integer.parseInt(line.replace(":", ""));
                int cellCount = 0;
                i++;
                while (i < lines.size()
                        && !lines.get(i).trim().isEmpty()
                        && !isShapeHeader(lines.get(i).trim())
                        && !isRegionLine(lines.get(i).trim())) {
                    cellCount += countCells(lines.get(i).trim());
                    i++;
                }
                shapes.add(new ShapeVO(index, cellCount));
            } else if (isRegionLine(line)) {
                regions.add(parseRegion(line));
                i++;
            } else {
                i++;
            }
        }
        return new PuzzleInputVO(shapes, regions);
    }

    private int countCells(String row) {
        int count = 0;
        for (int c = 0; c < row.length(); c++) {
            if (row.charAt(c) == '#') count++;
        }
        return count;
    }

    private RegionVO parseRegion(String line) {
        String[] parts = line.split(":");
        String[] dims = parts[0].trim().split("x");
        int width = Integer.parseInt(dims[0]);
        int height = Integer.parseInt(dims[1]);
        String[] tokens = parts[1].trim().split("\\s+");
        List<Integer> counts = new ArrayList<>();
        for (String t : tokens) counts.add(Integer.parseInt(t));
        return new RegionVO(width, height, counts);
    }

    private boolean isShapeHeader(String line) { return line.matches("\\d+:"); }
    private boolean isRegionLine(String line)  { return line.matches("\\d+x\\d+:.*"); }
}
