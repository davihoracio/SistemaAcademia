package controller;

import exception.ConflitoHorarioException;
import exception.EntidadeNaoEncontradaException;
import exception.MatriculaInativaException;
import exception.RegraNegocioException;
import model.Aluno;
import model.AulaColetiva;
import model.Instrutor;
import model.Matricula;
import repository.AlunoRepository;
import repository.AulaColetivaRepository;
import repository.InstrutorRepository;
import repository.MatriculaRepository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AulaColetivaController {
    private AulaColetivaRepository aulaRepo;
    private InstrutorRepository instrutorRepo;
    private AlunoRepository alunoRepo;
    private MatriculaRepository matriculaRepo;

    public AulaColetivaController(AulaColetivaRepository aulaRepo, InstrutorRepository instrutorRepo, AlunoRepository alunoRepo, MatriculaRepository matriculaRepo) {
        this.aulaRepo = aulaRepo;
        this.instrutorRepo = instrutorRepo;
        this.alunoRepo = alunoRepo;
        this.matriculaRepo = matriculaRepo;
    }

    public String criarAula(int id, String modalidade, int idInstrutor, List<DayOfWeek> dias, LocalTime horario, int vagas){
        if (aulaRepo.existePorId(id)) {
            throw new RegraNegocioException("Já existe uma aula com o id " + id + ".");
        }
        Instrutor instrutor = instrutorRepo.buscarPorId(idInstrutor).orElse(null);
        if (instrutor == null) {
            throw new EntidadeNaoEncontradaException("Instrutor " + idInstrutor + " não encontrado.");
        }

        // regra de negócio: o instrutor n pode ter duas aulas no mesmo dia e horário
        for (AulaColetiva aulaExistente : aulaRepo.listarTodos()) {
            if (aulaExistente.conflitaCom(instrutor, dias, horario)) {
                throw new ConflitoHorarioException("O instrutor " + instrutor.getNome() + " já dá a aula de "
                        + aulaExistente.getModalidade() + " nesse horário em um dos dias escolhidos.");
            }
        }
        AulaColetiva novaAula = new AulaColetiva(id, modalidade, instrutor, dias, horario, vagas);
        aulaRepo.salvar(novaAula);
        return "Aula coletiva criada com sucesso!";
    }

    public List<AulaColetiva> listarAulas() {
        return aulaRepo.listarTodos();
    }

    public List<AulaColetiva> listarAulasDisponiveis() {
        List<AulaColetiva> disponiveis = new ArrayList<>();
        for (AulaColetiva aula : aulaRepo.listarTodos()) {
            if (aula.temVaga()) {
                disponiveis.add(aula);
            }
        }
        return disponiveis;
    }

    public String inscreverAlunoNaAula(int idAula, int idAluno) {
        AulaColetiva aula = buscarAula(idAula);
        Aluno aluno = buscarAluno(idAluno);

        // regra de negócio: só aluno com matrícula ativa participa de aula
        if (!temMatriculaAtiva(aluno)) {
            throw new MatriculaInativaException("O aluno " + aluno.getNome() + " não tem matrícula ativa.");
        }
        aula.inscreverAluno(aluno); // lança exceção se a aula estiver lotada ou o aluno já estiver inscrito
        aulaRepo.salvar(aula);
        return "Inscrição realizada com sucesso!";
    }

    public String cancelarInscricao(int idAula, int idAluno) {
        AulaColetiva aula = buscarAula(idAula);
        Aluno aluno = buscarAluno(idAluno);

        aula.cancelarInscricao(aluno); // lança exceção se o aluno n estiver inscrito
        aulaRepo.salvar(aula);
        return "Inscrição cancelada com sucesso!";
    }

    public String alterarVagas(int idAula, int novasVagas) {
        AulaColetiva aula = buscarAula(idAula);
        if (novasVagas < aula.getAlunos().size()) {
            throw new RegraNegocioException("A aula já tem " + aula.getAlunos().size() + " inscritos, não dá pra ter menos vagas que isso.");
        }
        if (novasVagas <= 0) {
            throw new RegraNegocioException("A aula precisa ter pelo menos 1 vaga.");
        }
        aula.setVagas(novasVagas);
        aulaRepo.salvar(aula);
        return "Vagas da aula de " + aula.getModalidade() + " alteradas para " + novasVagas + ".";
    }

    public String removerAula(int idAula) {
        AulaColetiva aula = buscarAula(idAula);
        if (!aula.getAlunos().isEmpty()) {
            throw new RegraNegocioException("A aula tem " + aula.getAlunos().size() + " alunos inscritos e não pode ser removida.");
        }
        aulaRepo.remover(idAula);
        return "Aula removida com sucesso!";
    }

    public int proximoIdAula() {
        int maior = 0;
        for (AulaColetiva a : aulaRepo.listarTodos()) {
            if (a.getId() > maior) {
                maior = a.getId();
            }
        }
        return maior + 1;
    }

    private boolean temMatriculaAtiva(Aluno aluno) {
        for (Matricula m : matriculaRepo.buscarPorAluno(aluno.getId())) {
            if (m.estaAtiva()) {
                return true;
            }
        }
        return false;
    }

    private AulaColetiva buscarAula(int idAula) {
        AulaColetiva aula = aulaRepo.buscarPorId(idAula).orElse(null);
        if (aula == null) {
            throw new EntidadeNaoEncontradaException("Aula " + idAula + " não encontrada.");
        }
        return aula;
    }

    private Aluno buscarAluno(int idAluno) {
        Aluno aluno = alunoRepo.buscarPorId(idAluno).orElse(null);
        if (aluno == null) {
            throw new EntidadeNaoEncontradaException("Aluno " + idAluno + " não encontrado.");
        }
        return aluno;
    }
}
//Gerencia aulaColetiva, mas cruza instrutor, aluno e matricula
