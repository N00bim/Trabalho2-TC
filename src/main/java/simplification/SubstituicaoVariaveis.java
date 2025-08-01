package simplification;
import java.util.*;
import grammar.*;

public class SubstituicaoVariaveis {

    public static void aplicar(Grammar g) {
        // Etapa 1: calcular FECHO para cada variável
        Map<String, Set<String>> fecho = new HashMap<>();
        for (String A : g.variables) {
            Set<String> fechoA = new HashSet<>();
            // Inicialmente, fechoA tem as variáveis B tais que existe produção A -> B
            for (Production p : g.productions) {
                if (p.left.equals(A) && p.right.length() == 1 && g.variables.contains(p.right)) {
                    fechoA.add(p.right);
                }
            }
            // Propagação transitiva para o fecho
            boolean mudou;
            do {
                mudou = false;
                Set<String> novos = new HashSet<>(fechoA);
                for (String B : fechoA) {
                    for (Production p : g.productions) {
                        if (p.left.equals(B) && p.right.length() == 1 && g.variables.contains(p.right)) {
                            if (!novos.contains(p.right)) {
                                novos.add(p.right);
                                mudou = true;
                            }
                        }
                    }
                }
                fechoA = novos;
            } while (mudou);

            fecho.put(A, fechoA);
        }

        // Etapa 2: construir P1 removendo produções que substituem variáveis
        List<Production> novasProductions = new ArrayList<>();

        for (String A : g.variables) {
            Set<String> fechoA = fecho.get(A);
            // para cada produção A -> alpha que não é do tipo A->B (B variável)
            for (Production p : g.productions) {
                if (p.left.equals(A)) {
                    // se produção não é do tipo A->B (B variável)
                    if (!(p.right.length() == 1 && g.variables.contains(p.right))) {
                        novasProductions.add(p);
                    }
                }
            }
            // para cada B em fechoA, adicionar produções B->alpha desde que alpha não seja variável simples
            if (fechoA != null) {
                for (String B : fechoA) {
                    for (Production p : g.productions) {
                        if (p.left.equals(B)) {
                            if (!(p.right.length() == 1 && g.variables.contains(p.right))) {
                                // Adicionar produção A -> alpha
                                Production nova = new Production(A, p.right);
                                if (!novasProductions.contains(nova)) {
                                    novasProductions.add(nova);
                                }
                            }
                        }
                    }
                }
            }
        }

        // Atualizar a gramática
        g.productions = novasProductions;
    }
}


