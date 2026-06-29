package software.aoc.day02;

import java.util.ArrayList;
import java.util.List;

/** Parser: convierte el texto "a-b,c-d,..." en una lista de IdRangeVO. SRP. */
public class RangeParser {
    public List<IdRangeVO> parse(List<String> lines) {
        String joined = String.join(",", lines.stream().filter(l -> !l.isBlank()).toList());
        List<IdRangeVO> ranges = new ArrayList<>();
        for (String token : joined.split(",")) {
            if (token.isBlank()) continue;
            String[] parts = token.trim().split("-");
            ranges.add(new IdRangeVO(Long.parseLong(parts[0].trim()), Long.parseLong(parts[1].trim())));
        }
        return ranges;
    }
}
