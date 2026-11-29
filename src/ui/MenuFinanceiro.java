package ui;

import controller.FinanceiroController;
import model.Matricula;
import model.Perfil;
import model.Permissao;
import model.Plano;
import model.StatusMatricula;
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
        item(1, "Criar plano", Permissao.GERENCIAR_PLANOS);
        item(2, "Listar planos", Permissao.GERENCIAR_MATRICULAS);
        item(3, "Matricular aluno", Permissao.GERENCIAR_MATRICULAS);
        item(4, "Alterar status da matrícula", Permissao.GERENCIAR_MATRICULAS);
        item(5, "Registrar pagamento", Permissao.REGISTRAR_PAGAMENTOS);
        item(6, "Relatório de inadimplentes", Permissao.VER_RELATORIOS);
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
                for (Plano p : financeiroCtrl.listarPlanos()) {
                    System.out.println(p);
                }
                break;
            case 3:
                exigir(Permissao.GERENCIAR_MATRICULAS);
                matricular();
                break;
            case 4:
                exigir(Permissao.GERENCIAR_MATRICULAS);
                alterarStatus();
                break;
            case 5:
                exigir(Permissao.REGISTRAR_PAGAMENTOS);
                registrarPagamento();
                break;
            case 6:
                exigir(Permissao.VER_RELATORIOS);
                List<Matricula> inadimplentes = financeiroCtrl.verificarInadimplencia();
                System.out.println("Inadimplentes: " + inadimplentes.size());
                for (Matricula m : inadimplentes) {
                    System.out.println(m);
                }
                break;
            default:
                System.out.println("Opção inválida.");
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

    private void alterarStatus() {
        int idMat = in.lerInt("ID da matrícula");
        StatusMatricula novo = in.lerEnum("Novo status", StatusMatricula.values());
        System.out.println(financeiroCtrl.alterarStatusMatricula(idMat, novo));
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
}
