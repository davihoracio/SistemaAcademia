package view;

import controller.FinanceiroController;
import controller.UsuarioController;
import model.Matricula;
import model.Plano;
import model.StatusMatricula;
import model.Usuario;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class MenuRecepcionistaView {
    private Scanner sc;
    private Usuario usuarioLogado;
    private UsuarioController usuarioCtrl;
    private FinanceiroController financeiroCtrl;

    public MenuRecepcionistaView(Scanner sc, Usuario usuarioLogado,
                                 UsuarioController usuarioCtrl,
                                 FinanceiroController financeiroCtrl) {
        this.sc = sc;
        this.usuarioLogado = usuarioLogado;
        this.usuarioCtrl = usuarioCtrl;
        this.financeiroCtrl = financeiroCtrl;
    }

    public void exibir() {
        while (true) {
            System.out.println("\n=== MENU RECEPCIONISTA (" + usuarioLogado.getPessoa().getNome() + ") ===");
            System.out.println("1. Cadastrar Novo Aluno");
            System.out.println("2. Listar Planos Disponíveis");
            System.out.println("3. Realizar Matrícula");
            System.out.println("4. Registrar Pagamento");
            System.out.println("5. Alterar Status de Matrícula (Trancar / Cancelar)");
            System.out.println("6. Verificar Inadimplência");
            System.out.println("0. Sair (Logout)");

            int opcao = Console.lerInt(sc, "Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrarAluno();
                case 2 -> listarPlanos();
                case 3 -> realizarMatricula();
                case 4 -> registrarPagamento();
                case 5 -> alterarStatusMatricula();
                case 6 -> verificarInadimplencia();
                case 0 -> {
                    System.out.println("Encerrando sessão...");
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void cadastrarAluno() {
        System.out.println("\n--- Cadastro de Aluno ---");
        int id = Console.lerInt(sc, "ID do Aluno: ");
        String nome = Console.lerTexto(sc, "Nome completo: ");
        String cpf = Console.lerTexto(sc, "CPF: ");
        LocalDate nascimento = Console.lerData(sc, "Data de Nascimento");
        String telefone = Console.lerTexto(sc, "Telefone: ");
        String responsavel = Console.lerTextoOpcional(sc, "Nome do Responsável (deixe vazio se maior de idade): ");
        String login = Console.lerTexto(sc, "Login de acesso: ");
        String senha = Console.lerTexto(sc, "Senha de acesso: ");

        String resultado = usuarioCtrl.cadastrarAluno(id, nome, cpf, nascimento, telefone, responsavel, login, senha);
        System.out.println(resultado);
    }

    private void listarPlanos() {
        System.out.println("\n--- Planos Cadastrados ---");
        List<Plano> planos = financeiroCtrl.listarPlanos();
        if (planos.isEmpty()) {
            System.out.println("Nenhum plano cadastrado.");
            return;
        }
        for (Plano p : planos) {
            System.out.printf("ID: %d | %s | R$ %.2f | Tipo: %s | Status: %s%n",
                    p.getId(), p.getNome(), p.getValor(), p.getTipo(), p.getStatus());
        }
    }

    private void realizarMatricula() {
        System.out.println("\n--- Nova Matrícula ---");
        listarPlanos(); // Mostra os planos antes para facilitar a escolha do ID

        int idMatricula = Console.lerInt(sc, "ID da Matrícula: ");
        int idAluno = Console.lerInt(sc, "ID do Aluno: ");
        int idPlano = Console.lerInt(sc, "ID do Plano escolhido: ");

        // Pega automaticamente o ID do recepcionista que está logado no sistema
        int idRecepcionista = usuarioLogado.getPessoa().getId();

        String resultado = financeiroCtrl.realizarMatricula(idMatricula, idAluno, idPlano, idRecepcionista);
        System.out.println(resultado);
    }

    private void registrarPagamento() {
        System.out.println("\n--- Registrar Pagamento ---");
        int idPagamento = Console.lerInt(sc, "ID do Pagamento: ");
        int idMatricula = Console.lerInt(sc, "ID da Matrícula: ");
        double valor = Console.lerDouble(sc, "Valor do Pagamento (R$): ");

        System.out.println("Forma de Pagamento:");
        System.out.println("  1 - Cartão (Crédito / Débito)");
        System.out.println("  2 - Dinheiro");
        System.out.println("  3 - Pix");
        int forma = Console.lerInt(sc, "Escolha: ");

        String resultado;
        switch (forma) {
            case 1 -> {
                boolean credito = Console.lerSimNao(sc, "É no Crédito? (N para Débito)");
                int parcelas = credito ? Console.lerInt(sc, "Número de parcelas: ") : 1;
                resultado = financeiroCtrl.registrarPagamentoCartao(idPagamento, idMatricula, valor, parcelas, credito);
            }
            case 2 -> {
                double valorRecebido = Console.lerDouble(sc, "Valor entregue pelo cliente (R$): ");
                resultado = financeiroCtrl.registrarPagamentoDinheiro(idPagamento, idMatricula, valor, valorRecebido);
            }
            case 3 -> {
                double desconto = Console.lerDouble(sc, "Percentual de desconto (%): ");
                resultado = financeiroCtrl.registrarPagamentoPix(idPagamento, idMatricula, valor, desconto);
            }
            default -> resultado = "Forma de pagamento inválida.";
        }
        System.out.println(resultado);
    }

    private void alterarStatusMatricula() {
        System.out.println("\n--- Alterar Status de Matrícula ---");
        int idMatricula = Console.lerInt(sc, "ID da Matrícula: ");
        StatusMatricula novoStatus = Console.lerEnum(sc, "Selecione o novo status:", StatusMatricula.class);

        String resultado = financeiroCtrl.alterarStatusMatricula(idMatricula, novoStatus);
        System.out.println(resultado);
    }

    private void verificarInadimplencia() {
        System.out.println("\n--- Matrículas Inadimplentes ---");
        List<Matricula> inadimplentes = financeiroCtrl.verificarInadimplencia();
        if (inadimplentes.isEmpty()) {
            System.out.println("Nenhuma matrícula vencida encontrada.");
            return;
        }
        for (Matricula m : inadimplentes) {
            System.out.printf("Matrícula #%d | Aluno: %s | Plano: %s | Venceu em: %s%n",
                    m.getId(), m.getAluno().getNome(), m.getPlano().getNome(), m.getDataFim());
        }
    }
}