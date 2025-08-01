package normalforms; // ou o pacote que você estiver usando

import grammar.Grammar;
import grammar.Production;

import java.util.*;

public class FormaNormalChomsky {

    private static int newVarCounter = 1;

    public static void normalizar(Grammar g) {
        isolarTerminais(g);
        quebrarProducoesLongas(g);
    }

    private static void isolarTerminais(Grammar g) {
        Map<String, String> terminalParaVariavel = new HashMap<>();
        List<Production> producoesAdicionais = new ArrayList<>();
        List<Production> producoesModificadas = new ArrayList<>();

        for (Production p : g.productions) {
            if (p.right.length() > 1) {
                StringBuilder novoLadoDireito = new StringBuilder();
                for (char c : p.right.toCharArray()) {
                    String simbolo = String.valueOf(c);
                    if (g.terminals.contains(simbolo)) {
                        String varNova = terminalParaVariavel.computeIfAbsent(simbolo, s -> {
                            String novaVariavel = gerarNovaVariavel(g);
                            producoesAdicionais.add(new Production(novaVariavel, s));
                            g.variables.add(novaVariavel);
                            return novaVariavel;
                        });
                        novoLadoDireito.append(varNova);
                    } else {
                        novoLadoDireito.append(simbolo);
                    }
                }
                producoesModificadas.add(new Production(p.left, novoLadoDireito.toString()));
            } else {
                producoesModificadas.add(p);
            }
        }
        g.productions = producoesModificadas;
        g.productions.addAll(producoesAdicionais);
    }

    private static void quebrarProducoesLongas(Grammar g) {
        List<Production> novasProducoes = new ArrayList<>();
        for (Production p : g.productions) {
            String esquerda = p.left;
            String direita = p.right;

            // Quebra apenas se for maior que 2
            if (direita.length() <= 2) {
                novasProducoes.add(p);
            } else {
                String anterior = esquerda;
                for (int i = 0; i < direita.length() - 2; i++) {
                    String novoSimbolo = gerarNovaVariavel(g);
                    g.variables.add(novoSimbolo);
                    String producaoDireita = "" + direita.charAt(i) + novoSimbolo;
                    novasProducoes.add(new Production(anterior, producaoDireita));
                    anterior = novoSimbolo;
                }
                // Adiciona a última produção com dois símbolos finais
                String ultimosDois = direita.substring(direita.length() - 2);
                novasProducoes.add(new Production(anterior, ultimosDois));
            }
        }
        g.productions = novasProducoes;
    }

    private static String gerarNovaVariavel(Grammar g) {
        String novaVar;
        do {
            novaVar = "T" + newVarCounter++;
        } while (g.variables.contains(novaVar));
        return novaVar;
    }
}
