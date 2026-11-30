package ui;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Scanner;

// Leitura segura do terminal: digitar letra onde se espera número não derruba o programa
public class Entrada {
    private final Scanner sc = new Scanner(System.in);
    // STRICT recusa data que não existe (31/02) em vez de trocar pelo último dia do mês; no modo estrito o ano é "uuuu"
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    // texto obrigatório. Recusa ";" porque ele é o separador dos arquivos .txt
    public String lerTexto(String msg) {
        while (true) {
            String t = lerTextoOpcional(msg);
            if (t.isEmpty()) {
                System.out.println("Campo obrigatório.");
            } else {
                return t;
            }
        }
    }

    // pode ficar vazio (só dar Enter)
    public String lerTextoOpcional(String msg) {
        while (true) {
            System.out.print(msg + ": ");
            String t = sc.nextLine().trim();
            if (t.contains(";")) {
                System.out.println("Não use ponto e vírgula (;).");
            } else {
                return t;
            }
        }
    }

    public int lerInt(String msg) {
        while (true) {
            System.out.print(msg + ": ");
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número inteiro.");
            }
        }
    }

    public double lerDouble(String msg) {
        while (true) {
            System.out.print(msg + ": ");
            try {
                return Double.parseDouble(sc.nextLine().trim().replace(",", "."));
            } catch (NumberFormatException e) {
                System.out.println("Digite um número (ex.: 99,90).");
            }
        }
    }

    public LocalDate lerData(String msg) {
        while (true) {
            System.out.print(msg + " (dd/MM/aaaa): ");
            try {
                return LocalDate.parse(sc.nextLine().trim(), FORMATO_DATA);
            } catch (DateTimeParseException e) {
                System.out.println("Data inválida. Exemplo: 25/12/2000");
            }
        }
    }

    public LocalTime lerHora(String msg) {
        while (true) {
            System.out.print(msg + " (HH:mm): ");
            try {
                return LocalTime.parse(sc.nextLine().trim());
            } catch (DateTimeParseException e) {
                System.out.println("Hora inválida. Exemplo: 18:30");
            }
        }
    }

    public boolean lerSimNao(String msg) {
        while (true) {
            System.out.print(msg + " (s/n): ");
            String t = sc.nextLine().trim().toLowerCase();
            if (t.equals("s")) return true;
            if (t.equals("n")) return false;
            System.out.println("Digite s ou n.");
        }
    }

    // mostra os valores do enum numerados e devolve o escolhido
    public <E extends Enum<E>> E lerEnum(String msg, E[] valores) {
        System.out.println(msg + ":");
        for (int i = 0; i < valores.length; i++) {
            System.out.println("  " + (i + 1) + " - " + valores[i]);
        }
        while (true) {
            int n = lerInt("Escolha");
            if (n >= 1 && n <= valores.length) {
                return valores[n - 1];
            }
            System.out.println("Opção inválida.");
        }
    }

    public void pausar() {
        System.out.print("\n[Enter para continuar]");
        sc.nextLine();
    }
}
