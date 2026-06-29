package software.aoc.day03;

import java.util.List;

/** Parser: cada linea no vacia es un banco de baterias. SRP. */
public class BankParser {
    public List<BatteryBankModel> parse(List<String> lines) {
        return lines.stream()
                .filter(l -> !l.isBlank())
                .map(l -> new BatteryBankModel(l.trim()))
                .toList();
    }
}
