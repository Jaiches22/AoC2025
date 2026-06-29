package software.aoc.day07;

/**
 * Modelo de dominio: el grid del manifold. Sabe localizar la fuente (S), bajar hasta el
 * siguiente splitter (^) y dar las posiciones a izquierda/derecha de un splitter.
 * Alta cohesion: la navegacion del grid vive donde estan las celdas.
 */
public class TachyonManifoldModel {
    private static final char SOURCE = 'S';
    private static final char SPLITTER = '^';

    private final char[][] grid;
    private final int rows;
    private final int cols;

    public TachyonManifoldModel(char[][] grid) {
        this.grid = grid;
        this.rows = grid.length;
        this.cols = grid.length == 0 ? 0 : grid[0].length;
    }

    public PositionVO sourcePosition() {
        for (int c = 0; c < cols; c++) {
            if (grid[0][c] == SOURCE) return new PositionVO(0, c);
        }
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (grid[r][c] == SOURCE) return new PositionVO(r, c);
        throw new IllegalStateException("No hay fuente S en el manifold");
    }

    /** Baja en vertical desde la celda justo debajo de 'start' hasta hallar un splitter. */
    public PositionVO findNextSplitter(PositionVO start) {
        PositionVO p = start.below();
        while (inBounds(p)) {
            if (grid[p.row()][p.col()] == SPLITTER) return p;
            p = p.below();
        }
        return null; // el rayo sale del grid
    }

    public boolean hasLeft(PositionVO splitter)  { return splitter.col() - 1 >= 0; }
    public boolean hasRight(PositionVO splitter) { return splitter.col() + 1 < cols; }
    public PositionVO leftOf(PositionVO splitter)  { return splitter.left(); }
    public PositionVO rightOf(PositionVO splitter) { return splitter.right(); }

    private boolean inBounds(PositionVO p) {
        return p.row() >= 0 && p.row() < rows && p.col() >= 0 && p.col() < cols;
    }
}
