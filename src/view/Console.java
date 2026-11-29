package view;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Console {
    private static final DateTimeFormatter formatoDatas = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static String lerTexto(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            String entrada = sc.nextLine().trim();
            if (!entrada.isEmpty()) {
                return entrada;
            }
            System.out.println("Entrada vazia. Digite novamente.");
        }
    }

    // Lê texto opcional (permite deixar em branco, útil para responsável de aluno maior de idade)
    public static String lerTextoOpcional(Scanner sc, String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    // Lê número inteiro sem travar se digitarem letras
    public static int lerInt(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número inteiro.");
            }
        }
    }

    // Lê número decimal (aceita tanto ponto quanto vírgula)
    public static double lerDouble(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String texto = sc.nextLine().trim().replace(",", ".");
                return Double.parseDouble(texto);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Digite um número decimal (ex: 99.90).");
            }
        }
    }

    //lê (S/N)
    public static boolean lerSimNao(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt + " (S/N): ");
            String resp = sc.nextLine().trim().toUpperCase();
            if (resp.equals("S") || resp.equals("SIM")) return true;
            if (resp.equals("N") || resp.equals("NAO") || resp.equals("NÃO")) return false;
            System.out.println("Responda com S ou N.");
        }
    }

    //lê LocalDate no padrão brasileiro (dd/MM/yyyy)
    public static LocalDate lerData(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt + " (dd/MM/aaaa): ");
            try {
                return LocalDate.parse(sc.nextLine().trim(), formatoDatas);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Use o formato dia/mês/ano (ex: 15/08/2002).");
            }
        }
    }

    //lê qualquer Enum dinamicamente mostrando as opções disponíveis
    public static <T extends Enum<T>> T lerEnum(Scanner sc, String prompt, Class<T> enumClass) {
        T[] opcoes = enumClass.getEnumConstants();
        while (true) {
            System.out.println(prompt);
            for (int i = 0; i < opcoes.length; i++) {
                System.out.println("  " + (i + 1) + " - " + opcoes[i].name());
            }
            int escolha = lerInt(sc, "Escolha o número da opção: ");
            if (escolha >= 1 && escolha <= opcoes.length) {
                return opcoes[escolha - 1];
            }
            System.out.println("Opção fora do intervalo. Tente novamente.");
        }
    }
}