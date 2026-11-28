package ui;

import controller.*;
import exception.AcessoNegadoException;
import exception.RegraNegocioException;
import model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MenuPrincipal {
    // TODO: confirmar com o grupo (a pendência cita 5% no pix)
    private static final double DESCONTO_PIX = 5.0;

    private final UsuarioController usuarioCtrl;
    private final FinanceiroController financeiroCtrl;
    private final AulaColetivaController aulaCtrl;
    private final EquipamentoController equipamentoCtrl;
    private final TreinoController treinoCtrl;
    private final Entrada in = new Entrada();

    private Usuario logado;

    public MenuPrincipal(UsuarioController usuarioCtrl, FinanceiroController financeiroCtrl,
                         AulaColetivaController aulaCtrl, EquipamentoController equipamentoCtrl,
                         TreinoController treinoCtrl) {
        this.usuarioCtrl = usuarioCtrl;
        this.financeiroCtrl = financeiroCtrl;
        this.aulaCtrl = aulaCtrl;
        this.equipamentoCtrl = equipamentoCtrl;
        this.treinoCtrl = treinoCtrl;
    }

    // ------------------------------------------------------------ fluxo principal
    public void iniciar() {
        while (true) {
            logado = fazerLogin();
            if (logado == null) {
                System.out.println("Sistema encerrado.");
                return;
            }
            System.out.println("\nBem-vindo(a), " + logado.getPessoa().getNome() + " (" + logado.getPerfil() + ")");
            menuLoop();
        }
    }

    private Usuario fazerLogin() {
        while (true) {
            System.out.println("\n=== GERENCIADOR DE ACADEMIA - LOGIN ===");
            System.out.println("(digite 'sair' no login para encerrar)");
            String login = in.lerTexto("Login");
            if (login.equalsIgnoreCase("sair")) {
                return null;
            }
            String senha = in.lerTexto("Senha");
            try {
                Usuario u = usuarioCtrl.login(login, senha);
                if (u != null) {
                    return u;
                }
                if (usuarioCtrl.estaBloqueado(login)) {
                    System.out.println("Usuário bloqueado por 3 tentativas erradas. Procure um administrativo.");
                } else {
                    System.out.println("Login ou senha incorretos. Tentativas restantes: "
                            + usuarioCtrl.tentativasRestantes(login));
                }
            } catch (AcessoNegadoException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void menuLoop() {
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            int op = in.lerInt("Opção");
            if (op == 0) {
                continuar = false;
            } else {
                // nenhuma exceção pode fechar o programa
                try {
                    executar(op);
                } catch (AcessoNegadoException e) {
                    System.out.println("ACESSO NEGADO: " + e.getMessage());
                } catch (RegraNegocioException e) {
                    System.out.println("Erro: " + e.getMessage());
                } catch (RuntimeException e) {
                    System.out.println("Erro inesperado: " + e.getMessage());
                }
                in.pausar();
            }
        }
        System.out.println("Sessão encerrada.");
        logado = null;
    }

    // ------------------------------------------------------------ menu
    private void mostrarMenu() {
        System.out.println("\n===== MENU (" + logado.getPerfil() + ") =====");
        item(1, "Cadastrar usuário", Permissao.GERENCIAR_PESSOAS);
        item(2, "Listar usuários", Permissao.GERENCIAR_PESSOAS);
        item(3, "Remover usuário", Permissao.GERENCIAR_PESSOAS);
        item(4, "Criar plano", Permissao.GERENCIAR_PLANOS);
        item(5, "Listar planos", Permissao.GERENCIAR_MATRICULAS);
        item(6, "Matricular aluno", Permissao.GERENCIAR_MATRICULAS);
        item(7, "Alterar status da matrícula", Permissao.GERENCIAR_MATRICULAS);
        item(8, "Registrar pagamento", Permissao.REGISTRAR_PAGAMENTOS);
        item(9, "Relatório de inadimplentes", Permissao.VER_RELATORIOS);
        item(10, "Criar aula coletiva", Permissao.GERENCIAR_AULAS);
        item(11, "Listar aulas disponíveis", Permissao.VER_PROPRIOS_DADOS);
        item(12, "Inscrever aluno em aula", Permissao.INSCREVER_EM_AULA);
        item(13, "Cancelar inscrição em aula", Permissao.INSCREVER_EM_AULA);
        item(14, "Alterar status de equipamento", Permissao.GERENCIAR_EQUIPAMENTOS);
        item(15, "Cadastrar exercício", Permissao.GERENCIAR_TREINOS);
        item(16, "Montar treino", Permissao.GERENCIAR_TREINOS);
        item(17, "Adicionar exercício ao treino", Permissao.GERENCIAR_TREINOS);
        item(18, "Registrar avaliação física", Permissao.REGISTRAR_AVALIACOES);
        item(19, "Ver treinos de um aluno", Permissao.VER_PROPRIOS_DADOS);
        System.out.println("  0 - Sair (logout)");
    }

    // só mostra a opção se o perfil tiver a permissão
    private void item(int numero, String texto, Permissao p) {
        if (logado.temPermissao(p)) {
            System.out.println("  " + numero + " - " + texto);
        }
    }

    private void executar(int op) {
        switch (op) {
            case 1:
                logado.verificarPermissao(Permissao.GERENCIAR_PESSOAS);
                cadastrarUsuario();
                break;
            case 2:
                logado.verificarPermissao(Permissao.GERENCIAR_PESSOAS);
                for (Usuario u : usuarioCtrl.listarUsuarios()) {
                    System.out.println(u.getLogin() + " | " + u.getPerfil() + " | " + u.getPessoa().getNome());
                }
                break;
            case 3:
                logado.verificarPermissao(Permissao.GERENCIAR_PESSOAS);
                System.out.println(usuarioCtrl.removerUsuario(in.lerTexto("Login do usuário")));
                break;
            case 4:
                logado.verificarPermissao(Permissao.GERENCIAR_PLANOS);
                criarPlano();
                break;
            case 5:
                logado.verificarPermissao(Permissao.GERENCIAR_MATRICULAS);
                for (Plano p : financeiroCtrl.listarPlanos()) {
                    System.out.println(p);
                }
                break;
            case 6:
                logado.verificarPermissao(Permissao.GERENCIAR_MATRICULAS);
                matricular();
                break;
            case 7:
                logado.verificarPermissao(Permissao.GERENCIAR_MATRICULAS);
                int idMat = in.lerInt("ID da matrícula");
                StatusMatricula st = in.lerEnum("Novo status", StatusMatricula.values());
                System.out.println(financeiroCtrl.alterarStatusMatricula(idMat, st));
                break;
            case 8:
                logado.verificarPermissao(Permissao.REGISTRAR_PAGAMENTOS);
                registrarPagamento();
                break;
            case 9:
                logado.verificarPermissao(Permissao.VER_RELATORIOS);
                List<Matricula> inadimplentes = financeiroCtrl.verificarInadimplencia();
                System.out.println("Inadimplentes: " + inadimplentes.size());
                for (Matricula m : inadimplentes) {
                    System.out.println(m);
                }
                break;
            case 10:
                logado.verificarPermissao(Permissao.GERENCIAR_AULAS);
                criarAula();
                break;
            case 11:
                for (AulaColetiva a : aulaCtrl.listarAulasDisponiveis()) {
                    System.out.println(a);
                }
                break;
            case 12:
                logado.verificarPermissao(Permissao.INSCREVER_EM_AULA);
                System.out.println(aulaCtrl.inscreverAlunoNaAula(in.lerInt("ID da aula"), idDoAluno()));
                break;
            case 13:
                logado.verificarPermissao(Permissao.INSCREVER_EM_AULA);
                System.out.println(aulaCtrl.cancelarInscricao(in.lerInt("ID da aula"), idDoAluno()));
                break;
            case 14:
                logado.verificarPermissao(Permissao.GERENCIAR_EQUIPAMENTOS);
                int idEq = in.lerInt("ID do equipamento");
                StatusEquipamento se = in.lerEnum("Novo status", StatusEquipamento.values());
                System.out.println(equipamentoCtrl.alterarStatusEquipamento(idEq, se));
                break;
            case 15:
                logado.verificarPermissao(Permissao.GERENCIAR_TREINOS);
                cadastrarExercicio();
                break;
            case 16:
                logado.verificarPermissao(Permissao.GERENCIAR_TREINOS);
                System.out.println(treinoCtrl.montarTreino(in.lerInt("ID do treino"), in.lerInt("ID do aluno"),
                        idDoInstrutor(), in.lerTexto("Objetivo")));
                break;
            case 17:
                logado.verificarPermissao(Permissao.GERENCIAR_TREINOS);
                System.out.println(treinoCtrl.adicionarExercicioNoTreino(in.lerInt("ID do treino"),
                        in.lerInt("ID do exercício")));
                break;
            case 18:
                logado.verificarPermissao(Permissao.REGISTRAR_AVALIACOES);
                System.out.println(treinoCtrl.registrarAvaliacao(in.lerInt("ID da avaliação"),
                        in.lerInt("ID do aluno"), idDoInstrutor(), LocalDate.now(),
                        in.lerDouble("Peso (kg)"), in.lerDouble("Altura (m)")));
                break;
            case 19:
                int idAluno = idDoAluno();
                for (Treino t : treinoCtrl.listarTreinosDoAluno(idAluno)) {
                    System.out.println(t);
                }
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    // ------------------------------------------------------------ ações com mais de um campo
    // aluno logado usa o próprio id; os outros perfis informam
    private int idDoAluno() {
        if (logado.getPerfil() == Perfil.ALUNO) {
            return logado.getPessoa().getId();
        }
        return in.lerInt("ID do aluno");
    }

    private int idDoInstrutor() {
        if (logado.getPerfil() == Perfil.INSTRUTOR) {
            return logado.getPessoa().getId();
        }
        return in.lerInt("ID do instrutor");
    }

    private void cadastrarUsuario() {
        Perfil tipo = in.lerEnum("Tipo de usuário", Perfil.values());
        int id = in.lerInt("ID");
        String nome = in.lerTexto("Nome");
        String cpf = in.lerTexto("CPF (só números)");
        LocalDate nasc = in.lerData("Data de nascimento");
        String tel = in.lerTexto("Telefone");

        double salario = 0;
        LocalDate admissao = null;
        if (tipo != Perfil.ALUNO) {
            salario = in.lerDouble("Salário base");
            admissao = in.lerData("Data de admissão");
        }
        String login = in.lerTexto("Login");
        String senha = in.lerTexto("Senha");

        switch (tipo) {
            case ALUNO:
                String resp = in.lerTextoOpcional("Responsável (obrigatório se menor de 18; Enter se maior)");
                System.out.println(usuarioCtrl.cadastrarAluno(id, nome, cpf, nasc, tel, resp, login, senha));
                break;
            case INSTRUTOR:
                System.out.println(usuarioCtrl.cadastrarInstrutor(id, nome, cpf, nasc, tel, salario, admissao,
                        in.lerTexto("CREF"), in.lerInt("Carga horária semanal"), login, senha));
                break;
            case RECEPCIONISTA:
                Turno turno = in.lerEnum("Turno", Turno.values());
                System.out.println(usuarioCtrl.cadastrarRecepcionista(id, nome, cpf, nasc, tel, salario, admissao,
                        turno, in.lerInt("Meta de matrículas"), login, senha));
                break;
            case ADMINISTRATIVO:
                System.out.println(usuarioCtrl.cadastrarAdmin(id, nome, cpf, nasc, tel, salario, admissao,
                        in.lerTexto("Cargo"), login, senha));
                break;
        }
    }

    private void criarPlano() {
        int id = in.lerInt("ID do plano");
        String nome = in.lerTexto("Nome");
        double valor = in.lerDouble("Valor");
        TipoPlano tipo = in.lerEnum("Tipo do plano", TipoPlano.values());
        System.out.println(financeiroCtrl.criarPlano(id, nome, valor, tipo));
    }

    private void matricular() {
        int idMatricula = in.lerInt("ID da matrícula");
        int idAluno = in.lerInt("ID do aluno");
        int idPlano = in.lerInt("ID do plano");
        int idRecep;
        if (logado.getPerfil() == Perfil.RECEPCIONISTA) {
            idRecep = logado.getPessoa().getId();
        } else {
            idRecep = in.lerInt("ID da recepcionista responsável");
        }
        System.out.println(financeiroCtrl.realizarMatricula(idMatricula, idAluno, idPlano, idRecep));
    }

    private void registrarPagamento() {
        System.out.println("Forma de pagamento: 1-Cartão  2-Dinheiro  3-Pix");
        int forma = in.lerInt("Forma");
        int idPag = in.lerInt("ID do pagamento");
        int idMat = in.lerInt("ID da matrícula");
        double valor = in.lerDouble("Valor");

        if (forma == 1) {
            boolean credito = in.lerSimNao("É crédito?");
            int parcelas = 1;
            if (credito) {
                parcelas = in.lerInt("Parcelas");
            }
            System.out.println(financeiroCtrl.registrarPagamentoCartao(idPag, idMat, valor, parcelas, credito));
        } else if (forma == 2) {
            double recebido = in.lerDouble("Valor recebido do cliente");
            System.out.println(financeiroCtrl.registrarPagamentoDinheiro(idPag, idMat, valor, recebido));
        } else if (forma == 3) {
            System.out.println(financeiroCtrl.registrarPagamentoPix(idPag, idMat, valor, DESCONTO_PIX));
        } else {
            System.out.println("Forma inválida.");
        }
    }

    private void criarAula() {
        int id = in.lerInt("ID da aula");
        String modalidade = in.lerTexto("Modalidade");
        int idInstrutor = idDoInstrutor();
        List<DayOfWeek> dias = lerDias();
        LocalTime hora = in.lerHora("Horário");
        int vagas = in.lerInt("Vagas");
        System.out.println(aulaCtrl.criarAula(id, modalidade, idInstrutor, dias, hora, vagas));
    }

    // 1=segunda ... 7=domingo
    private List<DayOfWeek> lerDias() {
        List<DayOfWeek> dias = new ArrayList<>();
        System.out.println("Dias (1=seg 2=ter 3=qua 4=qui 5=sex 6=sáb 7=dom). Digite um por vez, 0 para terminar.");
        while (true) {
            int d = in.lerInt("Dia");
            if (d == 0 && !dias.isEmpty()) {
                return dias;
            }
            if (d < 1 || d > 7) {
                System.out.println("Escolha de 1 a 7 (ou 0 para terminar, depois de ao menos um dia).");
            } else if (dias.contains(DayOfWeek.of(d))) {
                System.out.println("Dia já adicionado.");
            } else {
                dias.add(DayOfWeek.of(d));
            }
        }
    }

    private void cadastrarExercicio() {
        int id = in.lerInt("ID do exercício");
        String nome = in.lerTexto("Nome");
        GrupoMuscular grupo = in.lerEnum("Grupo muscular", GrupoMuscular.values());
        double peso = in.lerDouble("Peso (kg)");
        int idEq = in.lerInt("ID do equipamento");
        int reps = in.lerInt("Repetições");
        System.out.println(treinoCtrl.cadastrarExercicio(id, nome, grupo, peso, idEq, reps));
    }
}
