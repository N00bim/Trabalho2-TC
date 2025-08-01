package melhorias;

import grammar.Grammar;
import grammar.Production;
import java.util.*;

public class RemocaoRecursaoEsquerda {

    public static void aplicar(Grammar g) {
        List<String> varsOrdenadas = new ArrayList<>(g.variables);
        Collections.sort(varsOrdenadas);

        for (String Ai : varsOrdenadas) {
            List<Production> producoes = getProducoesPara(g, Ai);

            List<String> alfas = new ArrayList<>();
            List<String> betas = new ArrayList<>();
            boolean temRecursao = false;

            for (Production p : producoes) {
                if (p.right.startsWith(Ai)) {
                    alfas.add(p.right.substring(Ai.length()));
                    temRecursao = true;
                } else {
                    betas.add(p.right);
                }
            }

            if (temRecursao) {
                String Bi = gerarNovaVariavel(g);
                g.variables.add(Bi);
                List<Production> novasProducoes = new ArrayList<>();

                for (String beta : betas) {
                    novasProducoes.add(new Production(Ai, beta + Bi));
                }
                for (String alfa : alfas) {
                    novasProducoes.add(new Production(Bi, alfa + Bi));
                }
                // Produção vazia
                novasProducoes.add(new Production(Bi, "ε"));

                substituirProducoesDe(g, Ai, novasProducoes);
            }
        }
    }

    private static String gerarNovaVariavel(Grammar g) {
        int cont = 1;
        String novaVar;
        do {
            novaVar = "Z" + cont++;
        } while (g.variables.contains(novaVar));
        return novaVar;
    }

    private static List<Production> getProducoesPara(Grammar g, String var) {
        List<Production> res = new ArrayList<>();
        for (Production p : g.productions) {
            if (p.left.equals(var)) res.add(p);
        }
        return res;
    }

    private static void substituirProducoesDe(Grammar g, String var, List<Production> novas) {
        g.productions.removeIf(p -> p.left.equals(var));
        g.productions.addAll(novas);
    }
}
