package ui;

import controller.AulaColetivaController;
import controller.EquipamentoController;
import controller.TreinoController;
import model.AulaColetiva;
import model.GrupoMuscular;
import model.Permissao;
import model.StatusEquipamento;
import model.Treino;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class MenuTreinoAula extends MenuBase {
    private final AulaColetivaController aulaCtrl;
    private final EquipamentoController equipamentoCtrl;
    private final TreinoController treinoCtrl;

    public MenuTreinoAula(Entrada in, AulaColetivaController aulaCtrl,
                          EquipamentoController equipamentoCtrl, TreinoController treinoCtrl) {
        super(in);
        this.aulaCtrl = aulaCtrl;
        this.equipamentoCtrl = equipamentoCtrl;
        this.treinoCtrl = treinoCtrl;
    }

    @Override
    protected String titulo() {
        return "AULAS, EQUIPAMENTOS E TREINOS";
    }

    @Override
    protected void mostrarOpcoes() {
        item(1, "Criar aula coletiva", Permissao.GERENCIAR_AULAS);
        item(2, "Listar aulas disponíveis", Permissao.VER_PROPRIOS_DADOS);
        item(3, "Inscrever aluno em aula", Permissao.INSCREVER_EM_AULA);
        item(4, "Cancelar inscrição em aula", Permissao.INSCREVER_EM_AULA);
        item(5, "Alterar status de equipamento", Permissao.GERENCIAR_EQUIPAMENTOS);
        item(6, "Cadastrar exercício", Permissao.GERENCIAR_TREINOS);
        item(7, "Montar treino", Permissao.GERENCIAR_TREINOS);
        item(8, "Adicionar exercício ao treino", Permissao.GERENCIAR_TREINOS);
        item(9, "Registrar avaliação física", Permissao.REGISTRAR_AVALIACOES);
        item(10, "Ver treinos de um aluno", Permissao.VER_PROPRIOS_DADOS);
    }

    @Override
    protected void executar(int opcao) {
        switch (opcao) {
            case 1:
                exigir(Permissao.GERENCIAR_AULAS);
                criarAula();
                break;
            case 2:
                for (AulaColetiva a : aulaCtrl.listarAulasDisponiveis()) {
                    System.out.println(a);
                }
                break;
            case 3:
                exigir(Permissao.INSCREVER_EM_AULA);
                System.out.println(aulaCtrl.inscreverAlunoNaAula(in.lerInt("ID da aula"), idDoAluno()));
                break;
            case 4:
                exigir(Permissao.INSCREVER_EM_AULA);
                System.out.println(aulaCtrl.cancelarInscricao(in.lerInt("ID da aula"), idDoAluno()));
                break;
            case 5:
                exigir(Permissao.GERENCIAR_EQUIPAMENTOS);
                alterarStatusEquipamento();
                break;
            case 6:
                exigir(Permissao.GERENCIAR_TREINOS);
                cadastrarExercicio();
                break;
            case 7:
                exigir(Permissao.GERENCIAR_TREINOS);
                System.out.println(treinoCtrl.montarTreino(in.lerInt("ID do treino"), in.lerInt("ID do aluno"),
                        idDoInstrutor(), in.lerTexto("Objetivo")));
                break;
            case 8:
                exigir(Permissao.GERENCIAR_TREINOS);
                System.out.println(treinoCtrl.adicionarExercicioNoTreino(in.lerInt("ID do treino"),
                        in.lerInt("ID do exercício")));
                break;
            case 9:
                exigir(Permissao.REGISTRAR_AVALIACOES);
                System.out.println(treinoCtrl.registrarAvaliacao(in.lerInt("ID da avaliação"),
                        in.lerInt("ID do aluno"), idDoInstrutor(), LocalDate.now(),
                        in.lerDouble("Peso (kg)"), in.lerDouble("Altura (m)")));
                break;
            case 10:
                int idAluno = idDoAluno();
                for (Treino t : treinoCtrl.listarTreinosDoAluno(idAluno)) {
                    System.out.println(t);
                }
                break;
            default:
                System.out.println("Opção inválida.");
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

    private void alterarStatusEquipamento() {
        int idEq = in.lerInt("ID do equipamento");
        StatusEquipamento novo = in.lerEnum("Novo status", StatusEquipamento.values());
        System.out.println(equipamentoCtrl.alterarStatusEquipamento(idEq, novo));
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
