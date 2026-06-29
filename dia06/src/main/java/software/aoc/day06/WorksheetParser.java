package software.aoc.day06;

import java.util.ArrayList;
import java.util.List;

/**
 * Parser: separa la hoja en problemas. Aplica padding a todas las lineas y detecta las
 * columnas separadoras (vacias en numeros y en la linea de operadores). SRP.
 */
public class WorksheetParser {

    public List<ProblemVO> parse(List<String> rawLines) {
        List<String> lines = new ArrayList<>(rawLines.stream().filter(l -> !l.isEmpty()).toList());
        if (lines.isEmpty()) return List.of();

        String operatorLine = lines.remove(lines.size() - 1);

        int width = operatorLine.length();
        for (String l : lines) width = Math.max(width, l.length());
        List<String> numberLines = new ArrayList<>();
        for (String l : lines) numberLines.add(pad(l, width));
        String ops = pad(operatorLine, width);

        List<ProblemVO> problems = new ArrayList<>();
        int c = 0;
        while (c < width) {
            if (isSeparator(numberLines, ops, c)) { c++; continue; }
            int start = c;
            while (c < width && !isSeparator(numberLines, ops, c)) c++;
            char operator = operatorFor(ops, start, c);
            problems.add(new ProblemVO(numberLines, start, c, operator));
        }
        return problems;
    }

    private boolean isSeparator(List<String> numberLines, String ops, int col) {
        if (ops.charAt(col) != ' ') return false;
        for (String l : numberLines) if (l.charAt(col) != ' ') return false;
        return true;
    }

    private char operatorFor(String ops, int start, int end) {
        for (int i = start; i < end; i++) if (ops.charAt(i) != ' ') return ops.charAt(i);
        throw new IllegalStateException("Problema sin operador en columnas [" + start + "," + end + ")");
    }

    private String pad(String s, int width) {
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < width) sb.append(' ');
        return sb.toString();
    }
}
