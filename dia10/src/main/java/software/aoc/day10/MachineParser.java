package software.aoc.day10;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Interpreta una línea del input como máquina de luces (toggle) o de joltage. */
public final class MachineParser {

    private static final Pattern BUTTON = Pattern.compile("\\(([^)]*)\\)");

    public ToggleMachineVO parseToggle(String line) {
        String pattern = between(line, '[', ']');
        long target = 0;
        for (int i = 0; i < pattern.length(); i++) {
            if (pattern.charAt(i) == '#') {
                target |= (1L << i);
            }
        }
        return new ToggleMachineVO(pattern.length(), target, parseButtons(line));
    }

    public JoltageMachineVO parseJoltage(String line) {
        String[] parts = between(line, '{', '}').split(",");
        int[] joltages = new int[parts.length];
        for (int i = 0; i < parts.length; i++) {
            joltages[i] = Integer.parseInt(parts[i].trim());
        }
        return new JoltageMachineVO(joltages, parseButtons(line));
    }

    /** Parsea todas las lineas (no vacias) como maquinas de luces (Parte 1). */
    public List<ToggleMachineVO> parseToggleMachines(List<String> lines) {
        return lines.stream().filter(l -> !l.isBlank()).map(this::parseToggle).toList();
    }

    /** Parsea todas las lineas (no vacias) como maquinas de joltage (Parte 2). */
    public List<JoltageMachineVO> parseJoltageMachines(List<String> lines) {
        return lines.stream().filter(l -> !l.isBlank()).map(this::parseJoltage).toList();
    }

    private List<ButtonVO> parseButtons(String line) {
        List<ButtonVO> buttons = new ArrayList<>();
        Matcher matcher = BUTTON.matcher(line);
        while (matcher.find()) {
            List<Integer> indices = new ArrayList<>();
            for (String token : matcher.group(1).split(",")) {
                indices.add(Integer.parseInt(token.trim()));
            }
            buttons.add(new ButtonVO(indices));
        }
        return buttons;
    }

    private static String between(String line, char open, char close) {
        return line.substring(line.indexOf(open) + 1, line.indexOf(close));
    }
}
