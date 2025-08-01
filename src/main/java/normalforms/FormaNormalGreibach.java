package normalforms;

import grammar.Grammar;
import grammar.Production;
import java.util.*;
import java.util.stream.Collectors;

public class FormaNormalGreibach {

    private static int newVarCounter = 1;
    private static Map<String, String> terminalVars = new HashMap<>();

    public static void normalizar(Grammar g) {
        terminalVars.clear();

        Map<String, String> renames = renomearVariaveis(g);
        List<String> orderedVars = new ArrayList<>(renames.values());
        Collections.sort(orderedVars);

        substituicaoParaFrente(g, orderedVars);
        eliminarRecursaoEsquerdaImediata(g, orderedVars);
        substituicaoParaTras(g);

        substituirTerminaisPosSegundaPosicao(g);
        removerProducaoVaziaExcetoInicial(g);
    }

    private static void substituirTerminaisPosSegundaPosicao(Grammar g) {
        // Para todas produções, substitui terminais na posição > 0 por variáveis auxiliares
        List<Production> novasProducoes = new ArrayList<>();
        Set<String> novasVariaveis = new HashSet<>(g.variables);

        for (Production p : g.productions) {
            String right = p.right;
            if (right.length() <= 1) {
                novasProducoes.add(p);
                continue;
            }

            StringBuilder novaDireita = new StringBuilder();
            // primeiro símbolo permanece (terminal ou variável)
            novaDireita.append(right.charAt(0));

            // Processa o restante dos símbolos da direita
            int i = 1;
            while (i < right.length()) {
                String simbolo;
                if (Character.isUpperCase(right.charAt(i))) {
                    // captura variável com dígitos (ex: A1, Z2)
                    int j = i + 1;
                    while (j < right.length() && Character.isDigit(right.charAt(j))) j++;
                    simbolo = right.substring(i, j);
                    novaDireita.append(simbolo);
                    i = j;
                } else {
                    // terminal simples
                    simbolo = String.valueOf(right.charAt(i));
                    String varAux = terminalVars.get(simbolo);
                    if (varAux == null) {
                        varAux = gerarNovaVariavel(g, novasVariaveis);
                        terminalVars.put(simbolo, varAux);
                        // cria produção varAux -> simbolo
                        novasProducoes.add(new Production(varAux, simbolo));
                    }
                    novaDireita.append(varAux);
                    i++;
                }
            }
            novasProducoes.add(new Production(p.left, novaDireita.toString()));
        }
        g.productions = novasProducoes;
        g.variables = novasVariaveis;
    }

    private static void removerProducaoVaziaExcetoInicial(Grammar g) {
        // Remove produções vazias exceto para o símbolo inicial, se necessário
        String inicio = g.startSymbol;
        g.productions.removeIf(p -> p.right.equals("ε") && !p.left.equals(inicio));
    }

    // ... (mantém os métodos anteriores sem alteração) ...

    private static void substituicaoParaFrente(Grammar g, List<String> orderedVars) {
        for (int i = 0; i < orderedVars.size(); i++) {
            String Ai = orderedVars.get(i);
            boolean mudou;
            do {
                mudou = false;
                List<Production> novas = new ArrayList<>();

                for (Production p : getProducoesPara(g, Ai)) {
                    String primeiroSimbolo = getPrimeiroSimbolo(p.right);
                    int j = orderedVars.indexOf(primeiroSimbolo);

                    if (j != -1 && j < i) {
                        mudou = true;
                        String alpha = p.right.substring(primeiroSimbolo.length());
                        for (Production pAj : getProducoesPara(g, primeiroSimbolo)) {
                            novas.add(new Production(Ai, pAj.right + alpha));
                        }
                    } else {
                        novas.add(p);
                    }
                }

                if (mudou) substituirProducoesDe(g, Ai, novas);
            } while (mudou);
        }
    }

    private static void eliminarRecursaoEsquerdaImediata(Grammar g, List<String> orderedVars) {
        for (String Ai : orderedVars) {
            List<Production> producoes = getProducoesPara(g, Ai);
            List<String> alfas = new ArrayList<>();
            List<String> betas = new ArrayList<>();
            boolean recursao = false;

            for (Production p : producoes) {
                if (p.right.startsWith(Ai)) {
                    alfas.add(p.right.substring(Ai.length()));
                    recursao = true;
                } else {
                    betas.add(p.right);
                }
            }

            if (recursao) {
                String Bi = gerarNovaVariavel(g);
                g.variables.add(Bi);
                List<Production> novas = new ArrayList<>();

                for (String beta : betas) {
                    novas.add(new Production(Ai, beta + Bi));
                }
                for (String alfa : alfas) {
                    novas.add(new Production(Bi, alfa + Bi));
                }
                novas.add(new Production(Bi, "ε"));

                substituirProducoesDe(g, Ai, novas);
            }
        }
    }

    private static void substituicaoParaTras(Grammar g) {
        List<String> vars = new ArrayList<>(g.variables);
        Collections.sort(vars);

        for (int i = vars.size() - 1; i >= 0; i--) {
            String Ai = vars.get(i);
            boolean mudou;

            int maxIter = 100;

            do {
                mudou = false;
                List<Production> novas = new ArrayList<>();
                Set<String> seen = new HashSet<>();

                for (Production p : getProducoesPara(g, Ai)) {
                    String primeiroSimbolo = getPrimeiroSimbolo(p.right);

                    if (g.variables.contains(primeiroSimbolo)) {
                        mudou = true;
                        String alpha = p.right.substring(primeiroSimbolo.length());
                        for (Production pSub : getProducoesPara(g, primeiroSimbolo)) {
                            String novaDir = pSub.right + alpha;
                            if (!seen.contains(novaDir)) {
                                novas.add(new Production(Ai, novaDir));
                                seen.add(novaDir);
                            }
                        }
                    } else {
                        if (!seen.contains(p.right)) {
                            novas.add(p);
                            seen.add(p.right);
                        }
                    }
                }

                if (mudou) substituirProducoesDe(g, Ai, novas);

            } while (mudou && --maxIter > 0);

            if (maxIter == 0) {
                System.err.println("Limite máximo de iterações atingido para variável " + Ai);
            }
        }
    }

    private static String gerarNovaVariavel(Grammar g) {
        return gerarNovaVariavel(g, g.variables);
    }

    private static String gerarNovaVariavel(Grammar g, Set<String> varsExistentes) {
        String novaVar;
        do {
            novaVar = "Z" + newVarCounter++;
        } while (varsExistentes.contains(novaVar));
        varsExistentes.add(novaVar);
        g.variables.add(novaVar);
        return novaVar;
    }

    private static Map<String, String> renomearVariaveis(Grammar g) {
        Map<String, String> renames = new HashMap<>();
        Map<String, String> reverseRenames = new HashMap<>();
        int i = 1;
        List<String> sortedVars = new ArrayList<>(g.variables);
        Collections.sort(sortedVars);

        for (String var : sortedVars) {
            String novoNome = "A" + i++;
            renames.put(var, novoNome);
            reverseRenames.put(novoNome, var);
        }

        Set<String> novasVars = new HashSet<>(renames.values());
        List<Production> novasProds = new ArrayList<>();

        for (Production p : g.productions) {
            String novoEsq = renames.get(p.left);
            StringBuilder novoDir = new StringBuilder();

            String temp = p.right;
            while (!temp.isEmpty()) {
                String simbolo = getPrimeiroSimbolo(temp);
                novoDir.append(renames.getOrDefault(simbolo, simbolo));
                temp = temp.substring(simbolo.length());
            }
            novasProds.add(new Production(novoEsq, novoDir.toString()));
        }

        g.variables = novasVars;
        g.productions = novasProds;
        g.startSymbol = renames.get(g.startSymbol);

        return reverseRenames;
    }

    private static String getPrimeiroSimbolo(String s) {
        if (s == null || s.isEmpty()) return "";
        if (Character.isUpperCase(s.charAt(0))) {
            int i = 1;
            while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
            return s.substring(0, i);
        }
        return s.substring(0, 1);
    }

    private static List<Production> getProducoesPara(Grammar g, String var) {
        return g.productions.stream().filter(p -> p.left.equals(var)).collect(Collectors.toList());
    }

    private static void substituirProducoesDe(Grammar g, String var, List<Production> novas) {
        g.productions.removeIf(p -> p.left.equals(var));
        g.productions.addAll(novas);
    }
}
