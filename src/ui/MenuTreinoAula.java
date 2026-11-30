package ui;

import controller.AulaColetivaController;
import controller.EquipamentoController;
import controller.TreinoController;
import model.AulaColetiva;
import model.AvaliacaoFisica;
import model.Equipamento;
import model.Exercicio;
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
    private static final String[] NOMES_DOS_DIAS = {"seg", "ter", "qua", "qui", "sex", "sáb", "dom"};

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
        secao("Aulas coletivas");
        item(1, "Criar aula coletiva", Permissao.GERENCIAR_AULAS);
        item(2, "Listar aulas", Permissao.VER_PROPRIOS_DADOS);
        item(3, "Inscrever aluno em aula", Permissao.INSCREVER_EM_AULA);
        item(4, "Cancelar inscrição em aula", Permissao.INSCREVER_EM_AULA);
        item(5, "Alterar vagas de uma aula", Permissao.GERENCIAR_AULAS);
        item(6, "Remover aula", Permissao.GERENCIAR_AULAS);
        secao("Equipamentos");
        item(7, "Cadastrar equipamento", Permissao.GERENCIAR_EQUIPAMENTOS);
        item(8, "Listar equipamentos", Permissao.GERENCIAR_TREINOS);
        item(9, "Alterar status de equipamento", Permissao.GERENCIAR_EQUIPAMENTOS);
        secao("Treinos");
        item(10, "Cadastrar exercício", Permissao.GERENCIAR_TREINOS);
        item(11, "Listar exercícios", Permissao.GERENCIAR_TREINOS);
        item(12, "Remover exercício", Permissao.GERENCIAR_TREINOS);
        item(13, "Montar treino", Permissao.GERENCIAR_TREINOS);
        item(14, "Adicionar exercício ao treino", Permissao.GERENCIAR_TREINOS);
        item(15, "Remover exercício do treino", Permissao.GERENCIAR_TREINOS);
        item(16, "Ver treinos de um aluno", Permissao.VER_PROPRIOS_DADOS);
        item(17, "Remover treino", Permissao.GERENCIAR_TREINOS);
        secao("Avaliações físicas");
        item(18, "Registrar avaliação física", Permissao.REGISTRAR_AVALIACOES);
        item(19, "Ver avaliações de um aluno", Permissao.VER_PROPRIOS_DADOS);
    }

    @Override
    protected void executar(int opcao) {
        switch (opcao) {
            case 1:
                exigir(Permissao.GERENCIAR_AULAS);
                criarAula();
                break;
            case 2:
                listarAulas();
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
                exigir(Permissao.GERENCIAR_AULAS);
                System.out.println(aulaCtrl.alterarVagas(in.lerInt("ID da aula"), in.lerInt("Nova quantidade de vagas")));
                break;
            case 6:
                exigir(Permissao.GERENCIAR_AULAS);
                System.out.println(aulaCtrl.removerAula(in.lerInt("ID da aula")));
                break;
            case 7:
                exigir(Permissao.GERENCIAR_EQUIPAMENTOS);
                cadastrarEquipamento();
                break;
            case 8:
                exigir(Permissao.GERENCIAR_TREINOS);
                listarEquipamentos();
                break;
            case 9:
                exigir(Permissao.GERENCIAR_EQUIPAMENTOS);
                alterarStatusEquipamento();
                break;
            case 10:
                exigir(Permissao.GERENCIAR_TREINOS);
                cadastrarExercicio();
                break;
            case 11:
                exigir(Permissao.GERENCIAR_TREINOS);
                listarExercicios();
                break;
            case 12:
                exigir(Permissao.GERENCIAR_TREINOS);
                System.out.println(treinoCtrl.removerExercicio(in.lerInt("ID do exercício")));
                break;
            case 13:
                exigir(Permissao.GERENCIAR_TREINOS);
                System.out.println(treinoCtrl.montarTreino(treinoCtrl.proximoIdTreino(), in.lerInt("ID do aluno"),
                        idDoInstrutor(), in.lerTexto("Objetivo")));
                break;
            case 14:
                exigir(Permissao.GERENCIAR_TREINOS);
                System.out.println(treinoCtrl.adicionarExercicioNoTreino(in.lerInt("ID do treino"),
                        in.lerInt("ID do exercício")));
                break;
            case 15:
                exigir(Permissao.GERENCIAR_TREINOS);
                System.out.println(treinoCtrl.removerExercicioDoTreino(in.lerInt("ID do treino"),
                        in.lerInt("ID do exercício")));
                break;
            case 16:
                verTreinos();
                break;
            case 17:
                exigir(Permissao.GERENCIAR_TREINOS);
                System.out.println(treinoCtrl.removerTreino(in.lerInt("ID do treino")));
                break;
            case 18:
                exigir(Permissao.REGISTRAR_AVALIACOES);
                System.out.println(treinoCtrl.registrarAvaliacao(treinoCtrl.proximoIdAvaliacao(),
                        in.lerInt("ID do aluno"), idDoInstrutor(), LocalDate.now(),
                        in.lerDouble("Peso (kg)"), in.lerDouble("Altura (m)")));
                break;
            case 19:
                verAvaliacoes();
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    //---------------------------------------------------------------------------------------------------- aulas
    private void criarAula() {
        int id = aulaCtrl.proximoIdAula();
        System.out.println("ID gerado automaticamente: " + id);
        String modalidade = in.lerTexto("Modalidade");
        int idInstrutor = idDoInstrutor();
        List<DayOfWeek> dias = lerDias();
        LocalTime hora = in.lerHora("Horário");
        int vagas = in.lerInt("Vagas");
        System.out.println(aulaCtrl.criarAula(id, modalidade, idInstrutor, dias, hora, vagas));
    }

    private void listarAulas() {
        List<AulaColetiva> aulas = aulaCtrl.listarAulas();
        if (aulas.isEmpty()) {
            System.out.println("Nenhuma aula cadastrada.");
            return;
        }
        for (AulaColetiva a : aulas) {
            String dias = "";
            for (DayOfWeek d : a.getDias()) {
                dias = dias + NOMES_DOS_DIAS[d.getValue() - 1] + " ";
            }
            String lotacao = a.getAlunos().size() + "/" + a.getVagas() + " inscritos";
            if (!a.temVaga()) {
                lotacao = lotacao + " (LOTADA)";
            }
            System.out.println("ID " + a.getId() + " | " + a.getModalidade() + " | Instrutor: " + a.getInstrutor().getNome()
                    + " | " + dias + "às " + a.getHorario() + " | " + lotacao);
        }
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

    //--------------------------------------------------------------------------------------------- equipamentos
    private void cadastrarEquipamento() {
        int id = equipamentoCtrl.proximoIdEquipamento();
        System.out.println("ID gerado automaticamente: " + id);
        String nome = in.lerTexto("Nome do equipamento");
        System.out.println(equipamentoCtrl.cadastrarEquipamento(id, nome, StatusEquipamento.DISPONIVEL));
    }

    private void listarEquipamentos() {
        List<Equipamento> equipamentos = equipamentoCtrl.listarEquipamentos();
        if (equipamentos.isEmpty()) {
            System.out.println("Nenhum equipamento cadastrado.");
            return;
        }
        for (Equipamento e : equipamentos) {
            System.out.println("ID " + e.getId() + " | " + e.getNome() + " | " + e.getStatus());
        }
    }

    private void alterarStatusEquipamento() {
        listarEquipamentos();
        int idEq = in.lerInt("ID do equipamento");
        StatusEquipamento novo = in.lerEnum("Novo status", StatusEquipamento.values());
        System.out.println(equipamentoCtrl.alterarStatusEquipamento(idEq, novo));
    }

    //-------------------------------------------------------------------------------------------------- treinos
    private void cadastrarExercicio() {
        int id = treinoCtrl.proximoIdExercicio();
        System.out.println("ID gerado automaticamente: " + id);
        String nome = in.lerTexto("Nome");
        GrupoMuscular grupo = in.lerEnum("Grupo muscular", GrupoMuscular.values());
        double peso = in.lerDouble("Peso (kg)");
        int reps = in.lerInt("Repetições");
        listarEquipamentos();
        int idEq = in.lerInt("ID do equipamento");
        System.out.println(treinoCtrl.cadastrarExercicio(id, nome, grupo, peso, idEq, reps));
    }

    private void listarExercicios() {
        List<Exercicio> exercicios = treinoCtrl.listarExercicios();
        if (exercicios.isEmpty()) {
            System.out.println("Nenhum exercício cadastrado.");
            return;
        }
        for (Exercicio e : exercicios) {
            System.out.println("ID " + e.getId() + " | " + descreverExercicio(e));
        }
    }

    private String descreverExercicio(Exercicio e) {
        String texto = e.getNome() + " (" + e.getGrupoMuscular() + ") | " + e.getPeso() + " kg x " + e.getRepeticoes() + " repetições";
        if (e.getEquipamento() != null) {
            texto = texto + " | " + e.getEquipamento().getNome();
        }
        return texto;
    }

    private void verTreinos() {
        List<Treino> treinos = treinoCtrl.listarTreinosDoAluno(idDoAluno());
        if (treinos.isEmpty()) {
            System.out.println("Nenhum treino cadastrado para esse aluno.");
            return;
        }
        for (Treino t : treinos) {
            System.out.println("Treino " + t.getId() + " | " + t.getObjetivo() + " | Aluno: " + t.getAluno().getNome()
                    + " | Instrutor: " + t.getInstrutor().getNome());
            if (t.getExercicios().isEmpty()) {
                System.out.println("   (sem exercícios ainda)");
            }
            for (Exercicio e : t.getExercicios()) {
                System.out.println("   - " + descreverExercicio(e));
            }
        }
    }

    //----------------------------------------------------------------------------------------------- avaliações
    private void verAvaliacoes() {
        List<AvaliacaoFisica> avaliacoes = treinoCtrl.listarAvaliacoesDoAluno(idDoAluno());
        if (avaliacoes.isEmpty()) {
            System.out.println("Nenhuma avaliação física registrada para esse aluno.");
            return;
        }
        for (AvaliacaoFisica a : avaliacoes) {
            System.out.println(a.getData() + " | " + a.getPeso() + " kg | " + a.getAltura() + " m | IMC "
                    + String.format("%.1f", a.calcularImc()) + " (" + a.classificarImc() + ") | Avaliador: " + a.getInstrutor().getNome());
        }
    }
}
