package software.aoc.day03;

/**
 * Modelo de dominio: un banco de baterias (digitos) y el algoritmo greedy para formar
 * el mayor numero de K digitos SIN reordenar. Datos + algoritmo juntos (alta cohesion).
 * Es un record (inmutable) pero su rol es Model porque maxJoltage es un algoritmo de dominio.
 */
public record BatteryBankModel(String digits) {

    public long maxJoltage(int batteries) {
        StringBuilder result = new StringBuilder();
        int n = digits.length();
        int start = 0;
        for (int chosen = 0; chosen < batteries; chosen++) {
            int windowEnd = n - (batteries - chosen - 1); // deja sitio para los que faltan
            int bestIdx = start;
            for (int i = start; i < windowEnd; i++) {
                if (digits.charAt(i) > digits.charAt(bestIdx)) bestIdx = i;
            }
            result.append(digits.charAt(bestIdx));
            start = bestIdx + 1;
        }
        return Long.parseLong(result.toString());
    }
}
