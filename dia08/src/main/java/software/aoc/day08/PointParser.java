package software.aoc.day08;

import java.util.ArrayList;
import java.util.List;

/** Parser: cada linea "x,y,z" es un Point3DVO. SRP. */
public class PointParser {
    public List<Point3DVO> parse(List<String> lines) {
        List<Point3DVO> points = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) continue;
            String[] parts = line.split(",");
            int x = Integer.parseInt(parts[0].strip());
            int y = Integer.parseInt(parts[1].strip());
            int z = Integer.parseInt(parts[2].strip());
            points.add(new Point3DVO(x, y, z));
        }
        return points;
    }
}
