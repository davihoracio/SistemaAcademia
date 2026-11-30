package ui;

import controller.FinanceiroController;
import model.Matricula;
import model.Pagamento;
import model.Perfil;
import model.Permissao;
import model.Plano;
import model.TipoPlano;

import java.util.List;

public class MenuFinanceiro extends MenuBase {
    // TODO: confirmar com o grupo (a pendência cita 5% no pix)
    private static final double DESCONTO_PIX = 5.0;

    private final FinanceiroController financeiroCtrl;

    public MenuFinanceiro(Entrada in, FinanceiroController financeiroCtrl) {
        super(in);
        this.financeiroCtrl = financeiroCtrl;
    }

    @Override
    protected String titulo() {
        return "FINANCEIRO (PLANOS, MATRÍCULAS E PAGAMENTOS)";
    }

    @Override
    protected void mostrarOpcoes() {
        secao("Planos");
        item(1, "Criar plano", Permissao.GERENCIAR_PLANOS);
        item(2, "Listar planos", Permissao.GERENCIAR_MATRICULAS);
        item(3, "Alterar valor de um plano", Permissao.GERENCIAR_PLANOS);
        item(4, "Descontinuar plano (tirar de venda)", Permissao.GERENCIAR_PLANOS);
        item(5, "Voltar a vender um plano descontinuado", Permissao.GERENCIAR_PLANOS);
        item(6, "Remover plano", Permissao.GERENCIAR_PLANOS);
        secao("Matrículas");
        item(7, "Matricular aluno", Permissao.GERENCIAR_MATRICULAS);
        item(8, "Listar matrículas", Permissao.GERENCIAR_MATRICULAS);
        item(9, "Confirmar assinatura de matrícula pendente", Permissao.GERENCIAR_MATRICULAS);
        item(10, "Trancar matrícula", Permissao.GERENCIAR_MATRICULAS);
        item(11, "Reativar matrícula trancada", Permissao.GERENCIAR_MATRICULAS);
        item(12, "Cancelar matrícula", Permissao.GERENCIAR_MATRICULAS);
        secao("Pagamentos e relatórios");
        item(13, "Registrar pagamento", Permissao.REGISTRAR_PAGAMENTOS);
        item(14, "Ver pagamentos de uma matrícula", Permissao.REGISTRAR_PAGAMENTOS);
        item(15, "Relatório de inadimplentes", Permissao.VER_RELATORIOS);
        secao("Matrícula online");
        item(16, "Solicitar matrícula online", Permissao.SOLICITAR_MATRICULA);
        item(17, "Ver matrículas de um aluno", Permissao.SOLICITAR_MATRICULA);
    }

    @Override
    protected void executar(int opcao) {
        switch (opcao) {
            case 1:
                exigir(Permissao.GERENCIAR_PLANOS);
                criarPlano();
                break;
            case 2:
                exigir(Permissao.GERENCIAR_MATRICULAS);
                listarPlanos();
                break;
            case 3:
                exigir(Permissao.GERENCIAR_PLANOS);
                System.out.println(financeiroCtrl.alterarValorPlano(in.lerInt("ID do plano"), in.lerDouble("Novo valor")));
                break;
            case 4:
                exigir(Permissao.GERENCIAR_PLANOS);
                System.out.println(financeiroCtrl.descontinuarPlano(in.lerInt("ID do plano")));
                break;
            case 5:
                exigir(Permissao.GERENCIAR_PLANOS);
                System.out.println(financeiroCtrl.reativarPlano(in.lerInt("ID do plano")));
                break;
            case 6:
                exigir(Permissao.GERENCIAR_PLANOS);
                System.out.println(financeiroCtrl.removerPlano(in.lerInt("ID do plano")));
                break;
            case 7:
                exigir(Permissao.GERENCIAR_MATRICULAS);
                matricular();
                break;
            case 8:
                exigir(Permissao.GERENCIAR_MATRICULAS);
                mostrarMatriculas(financeiroCtrl.listarMatriculas());
                break;
            case 9:
                exigir(Permissao.GERENCIAR_MATRICULAS);
                System.out.println(financeiroCtrl.confirmarAssinatura(in.lerInt("ID da matrícula"), idDaRecepcionista()));
                break;
            case 10:
                exigir(Permissao.GERENCIAR_MATRICULAS);
                System.out.println(financeiroCtrl.trancarMatricula(in.lerInt("ID da matrícula"),
                        in.lerInt("Por quantos dias (1 a 30)")));
                break;
            case 11:
                exigir(Permissao.GERENCIAR_MATRICULAS);
                System.out.println(financeiroCtrl.reativarMatricula(in.lerInt("ID da matrícula")));
                break;
            case 12:
                exigir(Permissao.GERENCIAR_MATRICULAS);
                System.out.println(financeiroCtrl.cancelarMatricula(in.lerInt("ID da matrícula")));
                break;
            case 13:
                exigir(Permissao.REGISTRAR_PAGAMENTOS);
                registrarPagamento();
                break;
            case 14:
                exigir(Permissao.REGISTRAR_PAGAMENTOS);
                listarPagamentos();
                break;
            case 15:
                exigir(Permissao.VER_RELATORIOS);
                relatorioInadimplentes();
                break;
            case 16:
                exigir(Permissao.SOLICITAR_MATRICULA);
                solicitarMatricula();
                break;
            case 17:
                exigir(Permissao.SOLICITAR_MATRICULA);
                mostrarMatriculas(financeiroCtrl.listarMatriculasDoAluno(idDoAluno()));
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    //--------------------------------------------------------------------------------------------------- planos
    private void criarPlano() {
        int id = financeiroCtrl.proximoIdPlano();
        System.out.println("ID gerado automaticamente: " + id);
        String nome = in.lerTexto("Nome");
        double valor = in.lerDouble("Valor");
        TipoPlano tipo = in.lerEnum("Tipo do plano", TipoPlano.values());
        System.out.println(financeiroCtrl.criarPlano(id, nome, valor, tipo));
    }

    private void listarPlanos() {
        List<Plano> planos = financeiroCtrl.listarPlanos();
        if (planos.isEmpty()) {
            System.out.println("Nenhum plano cadastrado.");
            return;
        }
        for (Plano p : planos) {
            System.out.println("ID " + p.getId() + " | " + p.getNome() + " | " + reais(p.getValor())
                    + " | " + p.getTipo() + " | " + p.getStatus());
        }
    }

    //------------------------------------------------------------------------------------------------ matrículas
    private void matricular() {
        int idMatricula = financeiroCtrl.proximoIdMatricula();
        int idAluno = in.lerInt("ID do aluno");
        System.out.println("Aluno: " + financeiroCtrl.buscarAluno(idAluno).getNome());
        listarPlanos();
        int idPlano = in.lerInt("ID do plano");
        System.out.println(financeiroCtrl.realizarMatricula(idMatricula, idAluno, idPlano, idDaRecepcionista()));
    }

    // feita pelo aluno, fica PENDENTE até a recepção confirmar a assinatura
    private void solicitarMatricula() {
        int idMatricula = financeiroCtrl.proximoIdMatricula();
        int idAluno = idDoAluno();
        listarPlanos();
        int idPlano = in.lerInt("ID do plano");
        System.out.println(financeiroCtrl.solicitarMatricula(idMatricula, idAluno, idPlano));
    }

    // recepcionista logada usa o próprio id; administrativo informa quem atendeu
    private int idDaRecepcionista() {
        if (logado.getPerfil() == Perfil.RECEPCIONISTA) {
            return logado.getPessoa().getId();
        }
        return in.lerInt("ID da recepcionista responsável");
    }

    private void mostrarMatriculas(List<Matricula> matriculas) {
        if (matriculas.isEmpty()) {
            System.out.println("Nenhuma matrícula encontrada.");
            return;
        }
        for (Matricula m : matriculas) {
            System.out.println("ID " + m.getId() + " | " + m.getAluno().getNome() + " | " + m.getPlano().getNome()
                    + " | de " + m.getDataInicio() + " até " + m.getDataFim() + " | " + m.getStatus());
        }
    }

    //------------------------------------------------------------------------------------------------ pagamentos
    private void registrarPagamento() {
        int idMat = in.lerInt("ID da matrícula");
        Matricula matricula = financeiroCtrl.buscarMatricula(idMat);
        financeiroCtrl.validarMatriculaParaPagamento(matricula); // cancelada ou pendente para aqui
        double valor = matricula.getPlano().getValor(); // o valor cobrado é o do plano
        System.out.println("Aluno: " + matricula.getAluno().getNome() + " | Plano: " + matricula.getPlano().getNome()
                + " | Valor: " + reais(valor) + " | Situação: " + matricula.getStatus());

        int idPag = financeiroCtrl.proximoIdPagamento();
        System.out.println("Forma de pagamento: 1-Cartão  2-Dinheiro  3-Pix");
        int forma = in.lerInt("Forma");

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

    private void listarPagamentos() {
        List<Pagamento> pagamentos = financeiroCtrl.listarPagamentosDaMatricula(in.lerInt("ID da matrícula"));
        if (pagamentos.isEmpty()) {
            System.out.println("Nenhum pagamento nessa matrícula.");
            return;
        }
        for (Pagamento p : pagamentos) {
            // getClass().getSimpleName() dá PagamentoPix, PagamentoCartao ou PagamentoDinheiro
            String forma = p.getClass().getSimpleName().replace("Pagamento", "");
            System.out.println("ID " + p.getId() + " | " + p.getDataPagamento() + " | " + forma
                    + " | valor " + reais(p.getValor()) + " | valor final " + reais(p.calcularValorFinal()));
        }
    }

    private void relatorioInadimplentes() {
        List<Matricula> inadimplentes = financeiroCtrl.verificarInadimplencia();
        System.out.println("Inadimplentes: " + inadimplentes.size());
        for (Matricula m : inadimplentes) {
            System.out.println("Matrícula " + m.getId() + " | " + m.getAluno().getNome() + " | Tel " + m.getAluno().getTelefone()
                    + " | " + m.getPlano().getNome() + " | venceu em " + m.getDataFim());
        }
    }
}
