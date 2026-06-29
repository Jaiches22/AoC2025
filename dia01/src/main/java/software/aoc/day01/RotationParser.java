package software.aoc.day01;

/**
 * Parser: convierte una linea de texto (p.ej. "L68") en un RotationVO. Comun.
 */
public class RotationParser {
    public RotationVO parse(String line) {
        char direction = line.charAt(0);
        int steps = Integer.parseInt(line.substring(1));
        return new RotationVO(direction, steps);
    }
}
