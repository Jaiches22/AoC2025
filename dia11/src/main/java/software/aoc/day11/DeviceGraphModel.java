package software.aoc.day11;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Modelo inmutable del grafo dirigido. Copia defensiva de la adyacencia. */
public final class DeviceGraphModel {
    private final Map<String, Set<String>> adjacency;

    public DeviceGraphModel(Map<String, Set<String>> adjacency) {
        Map<String, Set<String>> copy = new HashMap<>();
        adjacency.forEach((k, v) -> copy.put(k, Set.copyOf(v)));
        this.adjacency = Collections.unmodifiableMap(copy);
    }
    public Set<String> neighborsOf(String device) {
        return adjacency.getOrDefault(device, Collections.emptySet());
    }
}
