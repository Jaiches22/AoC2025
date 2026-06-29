package software.aoc.day01;

/**
 * Modelo de dominio del dial circular (0..99): posicion, rotacion y conteo de
 * cruces por 0. Toda la "fisica" del dial vive aqui (alta cohesion). Comun.
 */
public class DialModel {
    private static final int SIZE = 100;
    private int position;

    public DialModel(int initialPosition) {
        this.position = initialPosition;
    }

    public void rotate(RotationVO rotation) {
        if (rotation.direction() == 'L') {
            position = ((position - rotation.steps()) % SIZE + SIZE) % SIZE;
        } else {
            position = (position + rotation.steps()) % SIZE;
        }
    }

    public int countZeroCrossings(RotationVO rotation) {
        if (rotation.direction() == 'L') {
            return (rotation.steps() + (SIZE - position) % SIZE) / SIZE;
        } else {
            return (position + rotation.steps()) / SIZE;
        }
    }

    public int getPosition() {
        return position;
    }
}
