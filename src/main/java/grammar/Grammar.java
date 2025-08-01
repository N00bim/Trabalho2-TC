package grammar;
import java.util.*;

public class Grammar {
    public Set<String> variables = new HashSet<>();
    public Set<String> terminals = new HashSet<>();
    public List<Production> productions = new ArrayList<>();
    public String startSymbol = "S";

    public void addProduction(String left, String right) {
        variables.add(left);
        for (char c : right.toCharArray()) {
            if (Character.isUpperCase(c)) {
                variables.add(String.valueOf(c));
            } else {
                terminals.add(String.valueOf(c));
            }
        }
        productions.add(new Production(left, right));
    }

    public void imprimir() {
        System.out.println("Variáveis: " + variables);
        System.out.println("Terminais: " + terminals);
        System.out.println("Produções:");
        for (Production p : productions) {
            System.out.println("  " + p);
        }
    }
}

