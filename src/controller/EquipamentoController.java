package controller;

import exception.EntidadeNaoEncontradaException;
import exception.RegraNegocioException;
import model.Equipamento;
import model.StatusEquipamento;
import repository.EquipamentoRepository;

import java.util.List;

public class EquipamentoController {
    private EquipamentoRepository equipamentoRepo;

    public EquipamentoController(EquipamentoRepository equipamentoRepo) {
        this.equipamentoRepo = equipamentoRepo;
    }

    public String cadastrarEquipamento(int id, String nome, StatusEquipamento status) {
        if (equipamentoRepo.existePorId(id)) {
            throw new RegraNegocioException("Já existe um equipamento com o id " + id + ".");
        }
        Equipamento equipamento = new Equipamento(id, nome, StatusEquipamento.DISPONIVEL); // equipamento novo entra disponível
        equipamentoRepo.salvar(equipamento);

        return "Equipamento cadastrado com sucesso!";
    }

    public List<Equipamento> listarEquipamentos() {
        return equipamentoRepo.listarTodos();
    }

    // as regras de qual status pode virar qual ficam no próprio Equipamento
    public String alterarStatusEquipamento(int idEquipamento, StatusEquipamento novoStatus) {
        Equipamento equipamento = equipamentoRepo.buscarPorId(idEquipamento).orElse(null);
        if (equipamento == null) {
            throw new EntidadeNaoEncontradaException("Equipamento " + idEquipamento + " não encontrado.");
        }
        if (novoStatus == StatusEquipamento.EM_MANUTENCAO) {
            equipamento.colocarEmManutencao();
        } else if (novoStatus == StatusEquipamento.DISPONIVEL) {
            equipamento.liberar();
        } else {
            equipamento.inativar();
        }
        equipamentoRepo.salvar(equipamento);
        return "Status do equipamento " + equipamento.getNome() + " atualizado para: " + novoStatus;
    }

    public int proximoIdEquipamento() {
        int maior = 0;
        for (Equipamento e : equipamentoRepo.listarTodos()) {
            if (e.getId() > maior) {
                maior = e.getId();
            }
        }
        return maior + 1;
    }
}
//Classe equipamento
