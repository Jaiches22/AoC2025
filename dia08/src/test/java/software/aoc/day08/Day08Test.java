package software.aoc.day08;

import software.aoc.day08.b.CircuitMetricPart2;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Day08Test {
    // 4 cajas en línea: A(0,0,0) B(1,0,0) C(10,0,0) D(11,0,0).
    // Pares más cercanos: A-B (1), C-D (1), luego B-C (81)...
    // connectNPairs(1) une el primer par -> circuitos {A,B},{C},{D} = tamaños 2,1,1.
    // connectUntilUnified: une A-B, C-D, y B-C unifica -> última fusión = B-C -> 1*10 = 10.
    private List<Point3DVO> points() {
        return new PointParser().parse(List.of("0,0,0", "1,0,0", "10,0,0", "11,0,0"));
    }

    @Test @DisplayName("connectNPairs(1): producto de los 3 circuitos mayores = 2 (tamaños 2,1,1)")
    void connectOnePair() {
        CircuitConnectorModel c = new CircuitConnectorModel(points());
        CircuitState state = c.connectNPairs(1);
        assertEquals(2, state.topThreeProduct());
    }

    @Test @DisplayName("Parte 2: producto X de la última fusión = 10")
    void part2() {
        CircuitConnectorModel c = new CircuitConnectorModel(points());
        assertEquals(10, new PlaygroundSolver(new CircuitMetricPart2()).solve(c));
    }

    @Test @DisplayName("Point3DVO: distancia al cuadrado")
    void squaredDistance() {
        assertEquals(1, new Point3DVO(0,0,0).squaredDistanceTo(new Point3DVO(1,0,0)));
        assertEquals(100, new Point3DVO(0,0,0).squaredDistanceTo(new Point3DVO(0,6,8)));
    }

    @Test @DisplayName("UnionFind: union devuelve true solo si fusiona componentes distintas")
    void unionFind() {
        UnionFind uf = new UnionFind(3);
        assertTrue(uf.union(0, 1));
        assertFalse(uf.union(0, 1));
        assertEquals(2, uf.getComponentCount());
    }
}
