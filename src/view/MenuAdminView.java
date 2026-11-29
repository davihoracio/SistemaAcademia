package view;

import controller.EquipamentoController;
import controller.FinanceiroController;
import controller.UsuarioController;
import model.Equipamento;
import model.StatusEquipamento;
import model.TipoPlano;
import model.Turno;
import model.Usuario;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class MenuAdminView {
    private Scanner sc;
    private Usuario usuarioLogado;
    private UsuarioController usuarioCtrl;
    private FinanceiroController financeiroCtrl;
    private EquipamentoController equipCtrl;

    public MenuAdminView(Scanner sc, Usuario usuarioLogado,
                         UsuarioController usuarioCtrl,
                         FinanceiroController financeiroCtrl,
                         EquipamentoController equipCtrl) {
        this.sc = sc;
        this.usuarioLogado = usuarioLogado;
        this.usuarioCtrl = usuarioCtrl;
        this.financeiroCtrl = financeiroCtrl;
        this.equipCtrl = equipCtrl;
    }

    public void exibir() {
        while (true) {
            System.out.println("\n=== MENU ADMINISTRATIVO (" + usuarioLogado.getPessoa().getNome() + ") ===");
            System.out.println("1. Cadastrar Instrutor");
            System.out.println("2. Cadastrar Recepcionista");
            System.out.println("3. Cadastrar Administrativo");
            System.out.println("4. Listar Usuários");
            System.out.println("5. Remover Usuário");
            System.out.println("6. Desbloquear Conta de Usuário");
            System.out.println("7. Criar Novo Plano");
            System.out.println("8. Cadastrar Equipamento");
            System.out.println("9. Listar Equipamentos");
            System.out.println("10. Alterar Status de Equipamento");
            System.out.println("0. Sair (Logout)");

            int opcao = Console.lerInt(sc, "Escolha uma opção: ");

            switch (opcao) {
                case 1 -> cadastrarInstrutor();
                case 2 -> cadastrarRecepcionista();
                case 3 -> cadastrarAdmin();
                case 4 -> listarUsuarios();
                case 5 -> removerUsuario();
                case 6 -> desbloquearUsuario();
                case 7 -> criarPlano();
                case 8 -> cadastrarEquipamento();
                case 9 -> listarEquipamentos();
                case 10 -> alterarStatusEquipamento();
                case 0 -> {
                    System.out.println("Encerrando sessão administrativa...");
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    // --- GESTÃO DE FUNCIONÁRIOS E USUÁRIOS ---

    private void cadastrarInstrutor() {
        System.out.println("\n--- Cadastro de Instrutor ---");
        int id = Console.lerInt(sc, "ID do Instrutor: ");
        String nome = Console.lerTexto(sc, "Nome completo: ");
        String cpf = Console.lerTexto(sc, "CPF: ");
        LocalDate nascimento = Console.lerData(sc, "Data de Nascimento");
        String telefone = Console.lerTexto(sc, "Telefone: ");
        double salarioBase = Console.lerDouble(sc, "Salário Base (R$): ");
        LocalDate admissao = Console.lerData(sc, "Data de Admissão");
        String cref = Console.lerTexto(sc, "Registro CREF: ");
        int cargaHoraria = Console.lerInt(sc, "Carga Horária Semanal (horas): ");
        String login = Console.lerTexto(sc, "Login de acesso: ");
        String senha = Console.lerTexto(sc, "Senha de acesso: ");

        String resultado = usuarioCtrl.cadastrarInstrutor(
                id, nome, cpf, nascimento, telefone, salarioBase, admissao, cref, cargaHoraria, login, senha
        );
        System.out.println(resultado);
    }

    private void cadastrarRecepcionista() {
        System.out.println("\n--- Cadastro de Recepcionista ---");
        int id = Console.lerInt(sc, "ID do Recepcionista: ");
        String nome = Console.lerTexto(sc, "Nome completo: ");
        String cpf = Console.lerTexto(sc, "CPF: ");
        LocalDate nascimento = Console.lerData(sc, "Data de Nascimento");
        String telefone = Console.lerTexto(sc, "Telefone: ");
        double salarioBase = Console.lerDouble(sc, "Salário Base (R$): ");
        LocalDate admissao = Console.lerData(sc, "Data de Admissão");
        Turno turno = Console.lerEnum(sc, "Selecione o Turno:", Turno.class);
        int metaMatriculas = Console.lerInt(sc, "Meta mensal de matrículas: ");
        String login = Console.lerTexto(sc, "Login de acesso: ");
        String senha = Console.lerTexto(sc, "Senha de acesso: ");

        String resultado = usuarioCtrl.cadastrarRecepcionista(
                id, nome, cpf, nascimento, telefone, salarioBase, admissao, turno, metaMatriculas, login, senha
        );
        System.out.println(resultado);
    }

    private void cadastrarAdmin() {
        System.out.println("\n--- Cadastro de Administrativo ---");
        int id = Console.lerInt(sc, "ID do Administrativo: ");
        String nome = Console.lerTexto(sc, "Nome completo: ");
        String cpf = Console.lerTexto(sc, "CPF: ");
        LocalDate nascimento = Console.lerData(sc, "Data de Nascimento");
        String telefone = Console.lerTexto(sc, "Telefone: ");
        double salarioBase = Console.lerDouble(sc, "Salário Base (R$): ");
        LocalDate admissao = Console.lerData(sc, "Data de Admissão");
        String cargo = Console.lerTexto(sc, "Cargo (ex: Gerente, Financeiro): ");
        String login = Console.lerTexto(sc, "Login de acesso: ");
        String senha = Console.lerTexto(sc, "Senha de acesso: ");

        String resultado = usuarioCtrl.cadastrarAdmin(
                id, nome, cpf, nascimento, telefone, salarioBase, admissao, cargo, login, senha
        );
        System.out.println(resultado);
    }

    private void listarUsuarios() {
        System.out.println("\n--- Usuários Cadastrados ---");
        List<Usuario> usuarios = usuarioCtrl.listarUsuarios();
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        for (Usuario u : usuarios) {
            String statusBloqueio = usuarioCtrl.estaBloqueado(u.getLogin()) ? " [BLOQUEADO]" : "";
            System.out.printf("Login: %s | Nome: %s | CPF: %s | Perfil: %s%s%n",
                    u.getLogin(), u.getPessoa().getNome(), u.getPessoa().getCpf(), u.getPerfil(), statusBloqueio);
        }
    }

    private void removerUsuario() {
        System.out.println("\n--- Remover Usuário ---");
        String login = Console.lerTexto(sc, "Login do usuário a remover: ");
        if (login.equals(usuarioLogado.getLogin())) {
            System.out.println("Erro: Você não pode remover a sua própria conta enquanto está logado.");
            return;
        }
        System.out.println(usuarioCtrl.removerUsuario(login));
    }

    private void desbloquearUsuario() {
        System.out.println("\n--- Desbloquear Conta ---");
        String login = Console.lerTexto(sc, "Login da conta bloqueada: ");
        if (!usuarioCtrl.estaBloqueado(login)) {
            System.out.println("Esta conta não está bloqueada.");
            return;
        }
        usuarioCtrl.desbloquearUsuario(login);
        System.out.println("Conta '" + login + "' desbloqueada com sucesso!");
    }

    // --- GESTÃO DE PLANOS ---

    private void criarPlano() {
        System.out.println("\n--- Criar Novo Plano ---");
        int id = Console.lerInt(sc, "ID do Plano: ");
        String nome = Console.lerTexto(sc, "Nome do Plano (ex: Plano Gold): ");
        double valor = Console.lerDouble(sc, "Valor (R$): ");
        TipoPlano tipo = Console.lerEnum(sc, "Selecione o Tipo do Plano:", TipoPlano.class);

        System.out.println(financeiroCtrl.criarPlano(id, nome, valor, tipo));
    }

    // --- GESTÃO DE EQUIPAMENTOS ---

    private void cadastrarEquipamento() {
        System.out.println("\n--- Cadastrar Equipamento ---");
        int id = Console.lerInt(sc, "ID do Equipamento: ");
        String nome = Console.lerTexto(sc, "Nome do Equipamento (ex: Supino Reto, Esteira 01): ");
        String grupoMuscular = Console.lerTexto(sc, "Grupo Muscular / Categoria: ");

        // Ajuste os argumentos abaixo conforme a assinatura exata do seu EquipamentoController.cadastrarEquipamento()
        System.out.println(equipCtrl.cadastrarEquipamento(id, nome, StatusEquipamento.DISPONIVEL));
    }

    private void listarEquipamentos() {
        System.out.println("\n--- Equipamentos da Academia ---");
        List<Equipamento> equipamentos = equipCtrl.listarEquipamentos();
        if (equipamentos.isEmpty()) {
            System.out.println("Nenhum equipamento cadastrado.");
            return;
        }
        for (Equipamento e : equipamentos) {
            System.out.printf("ID: %d | %s | Status: %s%n", e.getId(), e.getNome(), e.getStatus());
        }
    }

    private void alterarStatusEquipamento() {
        System.out.println("\n--- Alterar Status de Equipamento ---");
        listarEquipamentos();
        int id = Console.lerInt(sc, "ID do Equipamento: ");
        StatusEquipamento novoStatus = Console.lerEnum(sc, "Novo Status:", StatusEquipamento.class);

        System.out.println(equipCtrl.alterarStatusEquipamento(id, novoStatus));
    }
}