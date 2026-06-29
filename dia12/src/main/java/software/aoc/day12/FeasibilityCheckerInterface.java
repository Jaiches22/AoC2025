package software.aoc.day12;

import java.util.List;

/** Strategy: contrato para decidir si una region puede albergar todos sus regalos (DIP). */
public interface FeasibilityCheckerInterface {
    boolean canFitAllPresents(RegionVO region, List<ShapeVO> shapes);
}
