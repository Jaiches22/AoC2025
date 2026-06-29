package software.aoc.day09;

import java.util.ArrayList;
import java.util.List;

/** Parser: cada linea "x,y" es una RedTileVO. SRP. */
public class TileParser {
    public List<RedTileVO> parse(List<String> lines) {
        List<RedTileVO> tiles = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) continue;
            String[] parts = line.strip().split(",");
            long x = Long.parseLong(parts[0].strip());
            long y = Long.parseLong(parts[1].strip());
            tiles.add(new RedTileVO(x, y));
        }
        return List.copyOf(tiles);
    }
}
