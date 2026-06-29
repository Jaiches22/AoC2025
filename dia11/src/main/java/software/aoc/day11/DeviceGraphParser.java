package software.aoc.day11;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Parser: cada linea "origen: destino1 destino2 ..." alimenta la adyacencia. SRP. */
public class DeviceGraphParser {
    public DeviceGraphModel parse(List<String> lines) {
        Map<String, Set<String>> adjacency = new HashMap<>();
        for (String line : lines) {
            if (line.isBlank()) continue;
            String[] parts = line.split(": ");
            String source = parts[0].trim();
            String[] targets = parts[1].trim().split(" ");
            adjacency.computeIfAbsent(source, k -> new HashSet<>())
                     .addAll(Arrays.asList(targets));
        }
        return new DeviceGraphModel(adjacency);
    }
}
