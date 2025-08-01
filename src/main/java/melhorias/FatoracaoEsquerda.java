package melhorias;

import grammar.Grammar;
import grammar.Production;
import java.util.*;

public class FatoracaoEsquerda {

    public static void aplicar(Grammar g) {
        boolean houveMudanca;

        do {
            houveMudanca = false;

            List<String> vars = new ArrayList<>(g.variables);
            for (String A : vars) {
                List<Production> prods = getProducoesPara(g, A);

                Map<String, List<String>> prefixos = encontrarPrefixosComuns(prods);

                for (Map.Entry<String, List<String>> entry : prefixos.entrySet()) {
                    String prefixo = entry.getKey();
                    List<String> restos = entry.getValue();

                    if (prefixo.isEmpty() || restos.size() < 2) continue;

                    houveMudanca = true;

                    String novoVar = gerarNovaVariavel(g);
                    g.variables.add(novoVar);

                    List<Production> novasProducoesA = new ArrayList<>();
                    List<Production> novasProducoesNovoVar = new ArrayList<>();

                    // A -> prefixo novoVar
                    novasProducoesA.add(new Production(A, prefixo + novoVar));

                    // Produções que não têm o prefixo, permanecem
                    for (Production p : prods) {
                        if (!p.right.startsWith(prefixo)) {
                            novasProducoesA.add(p);
                        }
                    }

                    // Novo var recebe os restos das produções fatoradas
                    for (String resto : restos) {
                        String r = resto.isEmpty() ? "ε" : resto;
                        novasProducoesNovoVar.add(new Production(novoVar, r));
                    }

                    substituirProducoesDe(g, A, novasProducoesA);
                    g.productions.addAll(novasProducoesNovoVar);

                    break; // refatora uma vez por vez para facilitar controle
                }
                if (houveMudanca) break;
            }

        } while (houveMudanca);
    }

    private static Map<String, List<String>> encontrarPrefixosComuns(List<Production> prods) {
        Map<String, List<String>> prefixos = new HashMap<>();

        int n = prods.size();
        for (int i = 0; i < n; i++) {
            String r1 = prods.get(i).right;
            for (int j = i + 1; j < n; j++) {
                String r2 = prods.get(j).right;
                String prefixo = prefixoComum(r1, r2);
                if (!prefixo.isEmpty()) {
                    prefixos.computeIfAbsent(prefixo, k -> new ArrayList<>());
                }
            }
        }

        // Agora preenche a lista de restos para cada prefixo
        for (String prefixo : prefixos.keySet()) {
            List<String> restos = new ArrayList<>();
            for (Production p : prods) {
                if (p.right.startsWith(prefixo)) {
                    restos.add(p.right.substring(prefixo.length()));
                }
            }
            prefixos.put(prefixo, restos);
        }

        return prefixos;
    }

    private static String prefixoComum(String s1, String s2) {
        int len = Math.min(s1.length(), s2.length());
        int i = 0;
        while (i < len && s1.charAt(i) == s2.charAt(i)) i++;
        return s1.substring(0, i);
    }

    private static String gerarNovaVariavel(Grammar g) {
        int cont = 1;
        String novaVar;
        do {
            novaVar = "Y" + cont++;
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
