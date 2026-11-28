package model;

import exception.AulaLotadaException;
import exception.RegraNegocioException;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AulaColetiva {
    private int id;
    private String modalidade;
    private Instrutor instrutor;
    private List<DayOfWeek> dias;
    private LocalTime horario;
    private int vagas;
    private List<Aluno> alunos;

    public AulaColetiva(int id, String modalidade, Instrutor instrutor, List<DayOfWeek> dias, LocalTime horario, int vagas) {
        if (modalidade == null || modalidade.isBlank()) {
            throw new RegraNegocioException("A modalidade da aula é obrigatória.");
        }
        if (dias == null || dias.isEmpty()) {
            throw new RegraNegocioException("A aula precisa de pelo menos um dia da semana.");
        }
        if (vagas <= 0) {
            throw new RegraNegocioException("A aula precisa ter pelo menos 1 vaga.");
        }
        this.id = id;
        this.modalidade = modalidade;
        this.instrutor = instrutor;
        this.dias = new ArrayList<>(dias);
        this.horario = horario;
        this.vagas = vagas;
        this.alunos = new ArrayList<>();
    }

    public boolean temVaga(){
        return alunos.size() < vagas;
    }

    public boolean matricularAluno(Aluno aluno){
        if(!temVaga() || alunos.contains(aluno)){
            return false;
        }
        alunos.add(aluno);
        return true;
    }

    public void inscreverAluno(Aluno aluno) {
        if (alunos.contains(aluno)) {
            throw new RegraNegocioException("O aluno " + aluno.getNome() + " já está inscrito nesta aula.");
        }
        if (!temVaga()) {
            throw new AulaLotadaException("A aula de " + modalidade + " está lotada (" + vagas + " vagas).");
        }
        alunos.add(aluno);
    }

    public void cancelarInscricao(Aluno aluno) {
        if (!alunos.remove(aluno)) {
            throw new RegraNegocioException("O aluno " + aluno.getNome() + " não está inscrito nesta aula.");
        }
    }

    public boolean conflitaCom(Instrutor outroInstrutor, List<DayOfWeek> outrosDias, LocalTime outroHorario) {
        if (instrutor.getId() != outroInstrutor.getId() || !horario.equals(outroHorario)) {
            return false;
        }
        for (DayOfWeek dia : outrosDias) {
            if (dias.contains(dia)) {
                return true;
            }
        }
        return false;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getModalidade() {
        return modalidade;
    }

    public void setModalidade(String modalidade) {
        this.modalidade = modalidade;
    }

    public Instrutor getInstrutor() {
        return instrutor;
    }

    public void setInstrutor(Instrutor instrutor) {
        this.instrutor = instrutor;
    }

    public List<DayOfWeek> getDias() {
        return dias;
    }

    public void setDias(List<DayOfWeek> dias) {
        this.dias = dias;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public int getVagas() {
        return vagas;
    }

    public void setVagas(int vagas) {
        this.vagas = vagas;
    }

    public List<Aluno> getAlunos() {
        return alunos;
    }

    public void setAlunos(List<Aluno> alunos) {
        this.alunos = alunos;
    }
}
