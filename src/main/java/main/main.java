package main;

import java.util.Scanner;
import grammar.*;
import simplification.*;
import melhorias.*;
import normalforms.*;

public class main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Grammar g = new Grammar();

        System.out.println("Digite produções (ex: S -> Abc | a). Linha vazia para encerrar:");
        while (true) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) break;

            String[] parts = line.split("->");
            if (parts.length != 2) continue;
            String left = parts[0].trim();
            String[] rightParts = parts[1].split("\\|");
            for (String right : rightParts) {
                g.addProduction(left, right.trim());
            }
        }

        System.out.println("\nGramática antes da simplificação:");
        g.imprimir();

        // Etapas de simplificação
        Simbolo_Inutil.simplificar(g);
        Producoes_Vazias.remover(g);
        SubstituicaoVariaveis.aplicar(g);

        System.out.println("\nGramática após simplificação:");
        g.imprimir();

        // Melhorias antes da normalização
        RemocaoRecursaoEsquerda.aplicar(g);
        System.out.println("\nGramática após remover recursão à esquerda:");
        g.imprimir();

        FatoracaoEsquerda.aplicar(g);
        System.out.println("\nGramática após Fatorar:");
        g.imprimir();

        // Escolha de normalização
        String opcao = "";
        while (!opcao.equalsIgnoreCase("C") && !opcao.equalsIgnoreCase("G")) {
            System.out.print("\nDeseja converter para qual Forma Normal? (C = Chomsky, G = Greibach): ");
            opcao = scanner.nextLine().trim();
        }

        if (opcao.equalsIgnoreCase("C")) {
            FormaNormalChomsky.normalizar(g);
            System.out.println("\nGramática após normalização para Forma Normal de Chomsky:");
        } else {
            FormaNormalGreibach.normalizar(g);
            System.out.println("\nGramática após normalização para Forma Normal de Greibach:");
        }

        g.imprimir();
    }
}
