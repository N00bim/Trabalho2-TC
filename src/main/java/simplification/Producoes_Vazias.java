package simplification;
import grammar.*;
import java.util.*;

public class Producoes_Vazias {

    public static void remover(Grammar g) {
        Set<String> V_ε = encontrarVariaveisAnulaveis(g);
        removerEpsilonProductions(g, V_ε);
    }

    // Etapa 1: Encontrar variáveis anuláveis
    private static Set<String> encontrarVariaveisAnulaveis(Grammar g) {
        Set<String> anulaveis = new HashSet<>();

        // Inicial: A -> ε
        for (Production p : g.productions) {
            if (p.right.equals("e")) {
                anulaveis.add(p.left);
            }
        }

        // Iterar até o conjunto se estabilizar
        boolean mudou;
        do {
            mudou = false;
            for (Production p : g.productions) {
                if (!anulaveis.contains(p.left)) {
                    boolean todosAnulaveis = true;
                    for (char c : p.right.toCharArray()) {
                        String s = String.valueOf(c);
                        if (!anulaveis.contains(s)) {
                            todosAnulaveis = false;
                            break;
                        }
                    }
                    if (todosAnulaveis) {
                        anulaveis.add(p.left);
                        mudou = true;
                    }
                }
            }
        } while (mudou);

        return anulaveis;
    }

    // Etapa 2: Gerar novas produções omitindo símbolos anuláveis
    private static void removerEpsilonProductions(Grammar g, Set<String> anulaveis) {
        Set<Production> novasProducoes = new HashSet<>();

        for (Production p : g.productions) {
            if (!p.right.equals("e")) {
                novasProducoes.add(p); // mantém original se não é ε
                List<Integer> indicesAnulaveis = new ArrayList<>();
                char[] symbols = p.right.toCharArray();

                for (int i = 0; i < symbols.length; i++) {
                    if (anulaveis.contains(String.valueOf(symbols[i]))) {
                        indicesAnulaveis.add(i);
                    }
                }

                int n = indicesAnulaveis.size();
                // Gera 2^n combinações omitindo símbolos anuláveis
                for (int mask = 1; mask < (1 << n); mask++) {
                    StringBuilder nova = new StringBuilder();
                    for (int i = 0; i < symbols.length; i++) {
                        if (indicesAnulaveis.contains(i)) {
                            int idx = indicesAnulaveis.indexOf(i);
                            if (((mask >> idx) & 1) == 0) {
                                nova.append(symbols[i]);
                            }
                        } else {
                            nova.append(symbols[i]);
                        }
                    }

                    if (nova.length() > 0) {
                        novasProducoes.add(new Production(p.left, nova.toString()));
                    }
                }
            }
        }

        // Remove A → ε exceto se A == S
        novasProducoes.removeIf(p -> p.right.equals("e") && !p.left.equals(g.startSymbol));

        g.productions = new ArrayList<>(novasProducoes);
    }
}

