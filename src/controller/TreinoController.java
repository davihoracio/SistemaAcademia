package controller;

import exception.EntidadeNaoEncontradaException;
import exception.RegraNegocioException;
import model.*;
import repository.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class TreinoController {
    private static final int DIAS_ENTRE_AVALIACOES = 30;

    private AlunoRepository alunoRepo;
    private InstrutorRepository instrutorRepo;
    private ExercicioRepository exercicioRepo;
    private TreinoRepository treinoRepo;
    private AvaliacaoFisicaRepository avaliacaoRepo;
    private EquipamentoRepository equipamentoRepo;

    public TreinoController(AlunoRepository alunoRepo, InstrutorRepository instrutorRepo, ExercicioRepository exercicioRepo, TreinoRepository treinoRepo, AvaliacaoFisicaRepository avaliacaoRepo, EquipamentoRepository equipamentoRepo) {
        this.alunoRepo = alunoRepo;
        this.instrutorRepo = instrutorRepo;
        this.exercicioRepo = exercicioRepo;
        this.treinoRepo = treinoRepo;
        this.avaliacaoRepo = avaliacaoRepo;
        this.equipamentoRepo = equipamentoRepo;
    }

    //----------------------------------------------------------------------------------------------- exercícios
    public String cadastrarExercicio(int id, String nome, GrupoMuscular grupoMuscular, double peso, int idEquipamento, int repeticoes) {
        if (exercicioRepo.existePorId(id)) {
            throw new RegraNegocioException("Já existe um exercício com o id " + id + ".");
        }
        Equipamento equipamento = equipamentoRepo.buscarPorId(idEquipamento).orElse(null);
        if (equipamento == null) {
            throw new EntidadeNaoEncontradaException("Equipamento " + idEquipamento + " não encontrado.");
        }
        if (peso < 0 || repeticoes <= 0) {
            throw new RegraNegocioException("O peso não pode ser negativo e as repetições precisam ser maiores que zero.");
        }
        Exercicio novo = new Exercicio(id, nome, grupoMuscular, peso, equipamento, repeticoes);
        exercicioRepo.salvar(novo);

        return "Exercício cadastrado com sucesso!";
    }

    public List<Exercicio> listarExercicios() {
        return exercicioRepo.listarTodos();
    }

    //-------------------------------------------------------------------------------------------------- treinos
    // exercício q está em algum treino n pode sumir, senão o treino fica apontando pra nada
    public String removerExercicio(int idExercicio) {
        Exercicio exercicio = buscarExercicio(idExercicio);
        for (Treino treino : treinoRepo.listarTodos()) {
            for (Exercicio doTreino : treino.getExercicios()) {
                if (doTreino.getId() == idExercicio) {
                    throw new RegraNegocioException("O exercício \"" + exercicio.getNome() + "\" está no treino "
                            + treino.getId() + ". Tire ele do treino antes de remover.");
                }
            }
        }
        exercicioRepo.remover(idExercicio);
        return "Exercício removido com sucesso!";
    }

    public String montarTreino(int id, int idAluno, int idInstrutor, String objetivo) {
        if (treinoRepo.existePorId(id)) {
            throw new RegraNegocioException("Já existe um treino com o id " + id + ".");
        }
        Aluno aluno = buscarAluno(idAluno);
        Instrutor instrutor = buscarInstrutor(idInstrutor);

        Treino treino = new Treino(id, aluno, instrutor, objetivo);
        treinoRepo.salvar(treino);
        return "Treino montado com sucesso! ID do treino: " + treino.getId();
    }

    public String adicionarExercicioNoTreino(int idTreino, int idExercicio) {
        Treino treino = buscarTreino(idTreino);
        Exercicio exercicio = buscarExercicio(idExercicio);

        // regra de negócio: equipamento em manutenção ou inativo n entra em treino novo
        if (exercicio.getEquipamento() != null) {
            exercicio.getEquipamento().verificarDisponivel(); // lança EquipamentoIndisponivelException
        }
        treino.adicionarExercicio(exercicio);
        treinoRepo.salvar(treino);
        return "Exercício adicionado ao treino!";
    }

    public String removerExercicioDoTreino(int idTreino, int idExercicio) {
        Treino treino = buscarTreino(idTreino);
        Exercicio exercicio = buscarExercicio(idExercicio);

        if (!treino.getExercicios().contains(exercicio)) {
            throw new RegraNegocioException("Esse exercício não está no treino.");
        }
        treino.removerExercicio(exercicio);
        treinoRepo.salvar(treino);
        return "Exercício removido do treino!";
    }

    public List<Treino> listarTreinosDoAluno(int idAluno) {
        buscarAluno(idAluno);
        return treinoRepo.buscarPorAluno(idAluno);
    }

    public String removerTreino(int idTreino) {
        buscarTreino(idTreino);
        treinoRepo.remover(idTreino);
        return "Treino removido com sucesso!";
    }

    //----------------------------------------------------------------------------------------------- avaliações
    public String registrarAvaliacao(int id, int idAluno, int idInstrutor, LocalDate data, double peso, double altura) {
        if (avaliacaoRepo.existePorId(id)) {
            throw new RegraNegocioException("Já existe uma avaliação com o id " + id + ".");
        }
        Aluno aluno = buscarAluno(idAluno);
        Instrutor instrutor = buscarInstrutor(idInstrutor);
        if (peso <= 0 || altura <= 0) {
            throw new RegraNegocioException("Peso e altura precisam ser maiores que zero.");
        }

        // regra de negócio: intervalo mínimo de 30 dias entre duas avaliações da mesma pessoa
        for (AvaliacaoFisica anterior : avaliacaoRepo.buscarPorAvaliado(aluno)) {
            long dias = Math.abs(ChronoUnit.DAYS.between(anterior.getData(), data));
            if (dias < DIAS_ENTRE_AVALIACOES) {
                throw new RegraNegocioException(aluno.getNome() + " já fez avaliação em " + anterior.getData()
                        + ". O intervalo mínimo é de " + DIAS_ENTRE_AVALIACOES + " dias.");
            }
        }

        AvaliacaoFisica avaliacao = new AvaliacaoFisica(id, aluno, instrutor, data, peso, altura);
        avaliacaoRepo.salvar(avaliacao);

        return "Avaliação física registrada! IMC: " + String.format("%.1f", avaliacao.calcularImc())
                + " (" + avaliacao.classificarImc() + ")";
    }

    // histórico de avaliações do aluno
    public List<AvaliacaoFisica> listarAvaliacoesDoAluno(int idAluno) {
        Aluno aluno = buscarAluno(idAluno);
        return avaliacaoRepo.buscarPorAvaliado(aluno); // compara o tipo tbm, pq aluno 1 e instrutor 1 têm o mesmo id
    }

    //----------------------------------------------------------------------------------------------- ids e buscas
    public int proximoIdExercicio() {
        int maior = 0;
        for (Exercicio e : exercicioRepo.listarTodos()) {
            if (e.getId() > maior) {
                maior = e.getId();
            }
        }
        return maior + 1;
    }

    public int proximoIdTreino() {
        int maior = 0;
        for (Treino t : treinoRepo.listarTodos()) {
            if (t.getId() > maior) {
                maior = t.getId();
            }
        }
        return maior + 1;
    }

    public int proximoIdAvaliacao() {
        int maior = 0;
        for (AvaliacaoFisica a : avaliacaoRepo.listarTodos()) {
            if (a.getId() > maior) {
                maior = a.getId();
            }
        }
        return maior + 1;
    }

    private Aluno buscarAluno(int idAluno) {
        Aluno aluno = alunoRepo.buscarPorId(idAluno).orElse(null);
        if (aluno == null) {
            throw new EntidadeNaoEncontradaException("Aluno " + idAluno + " não encontrado.");
        }
        return aluno;
    }

    private Instrutor buscarInstrutor(int idInstrutor) {
        Instrutor instrutor = instrutorRepo.buscarPorId(idInstrutor).orElse(null);
        if (instrutor == null) {
            throw new EntidadeNaoEncontradaException("Instrutor " + idInstrutor + " não encontrado.");
        }
        return instrutor;
    }

    private Treino buscarTreino(int idTreino) {
        Treino treino = treinoRepo.buscarPorId(idTreino).orElse(null);
        if (treino == null) {
            throw new EntidadeNaoEncontradaException("Treino " + idTreino + " não encontrado.");
        }
        return treino;
    }

    private Exercicio buscarExercicio(int idExercicio) {
        Exercicio exercicio = exercicioRepo.buscarPorId(idExercicio).orElse(null);
        if (exercicio == null) {
            throw new EntidadeNaoEncontradaException("Exercício " + idExercicio + " não encontrado.");
        }
        return exercicio;
    }
}
//Avaliacao fisica, treino e exercicio
