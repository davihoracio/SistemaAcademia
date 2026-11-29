package controller;

import model.Equipamento;
import model.GrupoMuscular;
import model.StatusEquipamento;
import repository.EquipamentoRepository;

import java.util.List;

public class EquipamentoController {
    private EquipamentoRepository equipamentoRepo;

    public EquipamentoController(EquipamentoRepository equipamentoRepo) {
        this.equipamentoRepo = equipamentoRepo;
    }

    public String cadastrarEquipamento(int id, String nome, StatusEquipamento status) {
        if (equipamentoRepo.buscarPorId(id).isPresent()) {
            return "Erro: Já existe um equipamento cadastrado com este ID.";
        }
        if (nome == null || nome.isBlank()) {
            return "Erro: O nome do equipamento é obrigatório.";
        }

        Equipamento equipamento = new Equipamento(id, nome, StatusEquipamento.DISPONIVEL);
        equipamentoRepo.salvar(equipamento);

        return "Equipamento cadastrado com sucesso!";
    }

    public List<Equipamento> listarEquipamentos() {
        return equipamentoRepo.listarTodos();
    }

    public String alterarStatusEquipamento(int idEquipamento, StatusEquipamento novoStatus) {
        Equipamento equipamento = equipamentoRepo.buscarPorId(idEquipamento).orElse(null);
        if (equipamento == null) {
            return "Erro: Equipamento não encontrado.";
        }
        equipamento.setStatus(novoStatus);
        equipamentoRepo.salvar(equipamento);
        return "Status do equipamento atualizado para: " + novoStatus;
    }
}