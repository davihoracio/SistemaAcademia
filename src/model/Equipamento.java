package model;

import exception.EquipamentoIndisponivelException;
import exception.RegraNegocioException;

public class Equipamento {
    private int id;
    private String nome;
    private StatusEquipamento status;

    public Equipamento(int id, String nome, StatusEquipamento status) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome do equipamento é obrigatório.");
        }
        this.id = id;
        this.nome = nome;
        this.status = status;
    }

    public boolean estaDisponivel() {
        return status == StatusEquipamento.DISPONIVEL;
    }

    public void verificarDisponivel() {
        if (!estaDisponivel()) {
            throw new EquipamentoIndisponivelException("O equipamento " + nome + " está " + status + " e não pode ser usado.");
        }
    }

    public void colocarEmManutencao() {
        if (status != StatusEquipamento.DISPONIVEL) {
            throw new RegraNegocioException("Só equipamento DISPONIVEL vai para manutenção. Status atual: " + status);
        }
        this.status = StatusEquipamento.EM_MANUTENCAO;
    }

    public void liberar() {
        if (status != StatusEquipamento.EM_MANUTENCAO) {
            throw new RegraNegocioException("Só equipamento EM_MANUTENCAO pode ser liberado. Status atual: " + status);
        }
        this.status = StatusEquipamento.DISPONIVEL;
    }

    public void inativar() {
        if (status == StatusEquipamento.INATIVO) {
            throw new RegraNegocioException("Esse equipamento já está inativo.");
        }
        this.status = StatusEquipamento.INATIVO;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public StatusEquipamento getStatus() {
        return status;
    }

    public void setStatus(StatusEquipamento status) {
        this.status = status;
    }
}
