package software.aoc.day09;

import java.util.List;

/**
 * Sparse table para consultas de rango en O(1): minimo de rightX y maximo de leftX
 * sobre un rango de bandas. SRP: solo encapsula la estructura de consulta.
 */
public class BandRangeQuery {
    private final long[][] sparseMinRight;
    private final long[][] sparseMaxLeft;
    private final int m;
    private final int log;

    public BandRangeQuery(List<BandVO> bands) {
        this.m   = bands.size();
        this.log = Math.max(1, 32 - Integer.numberOfLeadingZeros(m));
        sparseMinRight = new long[log][m];
        sparseMaxLeft  = new long[log][m];

        for (int i = 0; i < m; i++) {
            sparseMinRight[0][i] = bands.get(i).rightX();
            sparseMaxLeft[0][i]  = bands.get(i).leftX();
        }
        for (int k = 1; k < log; k++) {
            for (int i = 0; i + (1 << k) <= m; i++) {
                int half = 1 << (k - 1);
                sparseMinRight[k][i] = Math.min(sparseMinRight[k-1][i], sparseMinRight[k-1][i + half]);
                sparseMaxLeft[k][i]  = Math.max(sparseMaxLeft[k-1][i],  sparseMaxLeft[k-1][i + half]);
            }
        }
    }

    public long rangeMinRight(int l, int r) {
        int k = 31 - Integer.numberOfLeadingZeros(r - l + 1);
        return Math.min(sparseMinRight[k][l], sparseMinRight[k][r - (1 << k) + 1]);
    }

    public long rangeMaxLeft(int l, int r) {
        int k = 31 - Integer.numberOfLeadingZeros(r - l + 1);
        return Math.max(sparseMaxLeft[k][l], sparseMaxLeft[k][r - (1 << k) + 1]);
    }
}
