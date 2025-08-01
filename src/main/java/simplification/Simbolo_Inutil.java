package simplification;
import java.util.*;
import grammar.*;

public class Simbolo_Inutil {

    public static void simplificar(Grammar g) {
        etapa1_removerNaoGeradoras(g);
        etapa2_removerInatingiveis(g);
    }

    // Etapa 1: Remover variáveis que não geram terminais
    private static void etapa1_removerNaoGeradoras(Grammar g) {
        Set<String> V1 = new HashSet<>();
        boolean mudou;

        do {
            mudou = false;
            for (Production p : g.productions) {
                if (!V1.contains(p.left)) {
                    boolean gera = true;
                    for (char c : p.right.toCharArray()) {
                        String s = String.valueOf(c);
                        if (!g.terminals.contains(s) && !V1.contains(s)) {
                            gera = false;
                            break;
                        }
                    }
                    if (gera) {
                        V1.add(p.left);
                        mudou = true;
                    }
                }
            }
        } while (mudou);

        // Remove produções e símbolos que não estão em V1
        g.productions.removeIf(p -> !V1.contains(p.left) ||
                !p.right.chars().allMatch(c -> g.terminals.contains(String.valueOf((char) c)) || V1.contains(String.valueOf((char) c))));
        g.variables.retainAll(V1);
    }

    // Etapa 2: Remover símbolos que não são atingíveis a partir de S
    private static void etapa2_removerInatingiveis(Grammar g) {
        Set<String> V2 = new HashSet<>();
        Set<String> T2 = new HashSet<>();
        V2.add(g.startSymbol);

        boolean mudou;
        do {
            mudou = false;
            for (Production p : g.productions) {
                if (V2.contains(p.left)) {
                    for (char c : p.right.toCharArray()) {
                        String s = String.valueOf(c);
                        if (Character.isUpperCase(c)) {
                            if (V2.add(s)) mudou = true;
                        } else {
                            if (T2.add(s)) mudou = true;
                        }
                    }
                }
            }
        } while (mudou);

        // Remove produções que têm símbolos fora dos conjuntos acessíveis
        g.productions.removeIf(p -> !V2.contains(p.left) ||
                !p.right.chars().allMatch(c -> V2.contains(String.valueOf((char) c)) || T2.contains(String.valueOf((char) c))));
        g.variables.retainAll(V2);
        g.terminals.retainAll(T2);
    }
}
