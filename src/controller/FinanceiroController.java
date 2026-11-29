package controller;

import exception.EntidadeNaoEncontradaException;
import exception.PagamentoInvalidoException;
import exception.PlanoDescontinuadoException;
import exception.RegraNegocioException;
import model.*;
import repository.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class FinanceiroController {
    private PlanoRepository planoRepo;
    private MatriculaRepository matriculaRepo;
    private PagamentoRepository pagamentoRepo;
    private AlunoRepository alunoRepo;
    private RecepcionistaRepository recepcionistaRepo;

    public FinanceiroController(PlanoRepository planoRepo, MatriculaRepository matriculaRepo, PagamentoRepository pagamentoRepo, AlunoRepository alunoRepo, RecepcionistaRepository recepcionistaRepo) {
        this.planoRepo = planoRepo;
        this.matriculaRepo = matriculaRepo;
        this.pagamentoRepo = pagamentoRepo;
        this.alunoRepo = alunoRepo;
        this.recepcionistaRepo = recepcionistaRepo;
    }

    //------------------------------------------------------------------------------------------------ planos
    public String criarPlano(int id, String nome, double valor, TipoPlano tipo) {
        if (planoRepo.existePorId(id)) {
            throw new RegraNegocioException("Já existe um plano com o id " + id + ".");
        }
        if (valor <= 0) {
            throw new RegraNegocioException("O valor do plano precisa ser maior que zero.");
        }
        Plano plano = new Plano(id, nome, valor, tipo);
        planoRepo.salvar(plano);
        return "Plano cadastrado com sucesso!";
    }

    public List<Plano> listarPlanos() {
        return planoRepo.listarTodos();
    }

    public String alterarValorPlano(int idPlano, double novoValor) {
        Plano plano = buscarPlano(idPlano);
        if (novoValor <= 0) {
            throw new RegraNegocioException("O valor do plano precisa ser maior que zero.");
        }
        plano.setValor(novoValor);
        planoRepo.salvar(plano);
        return "Valor do plano \"" + plano.getNome() + "\" alterado para R$ " + String.format("%.2f", novoValor);
    }

    // plano q saiu de venda n é apagado, só descontinuado: n aceita matrícula nova nem renovação
    public String descontinuarPlano(int idPlano) {
        Plano plano = buscarPlano(idPlano);
        plano.descontinuar();
        planoRepo.salvar(plano);
        return "Plano \"" + plano.getNome() + "\" descontinuado. Quem já está matriculado continua até o fim.";
    }

    public String reativarPlano(int idPlano) {
        Plano plano = buscarPlano(idPlano);
        plano.reativar();
        planoRepo.salvar(plano);
        return "Plano \"" + plano.getNome() + "\" voltou a ser vendido.";
    }

    // só dá pra remover plano q nunca teve matrícula, senão as matrículas antigas ficariam sem plano
    public String removerPlano(int idPlano) {
        Plano plano = buscarPlano(idPlano);
        if (!matriculaRepo.buscarPorPlano(idPlano).isEmpty()) {
            throw new RegraNegocioException("O plano \"" + plano.getNome() + "\" tem matrículas vinculadas e não pode ser removido. Use a opção de descontinuar.");
        }
        planoRepo.remover(idPlano);
        return "Plano removido com sucesso!";
    }

    //--------------------------------------------------------------------------------------------- matrículas
    // matrícula feita na recepção: já nasce ATIVA pq a assinatura é presencial
    public String realizarMatricula(int idMatricula, int idAluno, int idPlano, int idRecepcionista) {
        Aluno aluno = buscarAluno(idAluno);
        Plano plano = buscarPlano(idPlano);
        Recepcionista recepcionista = buscarRecepcionista(idRecepcionista);
        validarNovaMatricula(idMatricula, aluno, plano);

        Matricula matricula = new Matricula(idMatricula, aluno, plano, LocalDate.now(), StatusMatricula.ATIVA, recepcionista, 0);
        matriculaRepo.salvar(matricula);

        recepcionista.registrarMatricula(); //incrementar na meta
        recepcionistaRepo.salvar(recepcionista);

        return "Matrícula realizada com sucesso! Vencimento: " + matricula.getDataFim();
    }

    // matrícula feita pelo próprio aluno (online): fica PENDENTE até a recepção confirmar a assinatura
    public String solicitarMatricula(int idMatricula, int idAluno, int idPlano) {
        Aluno aluno = buscarAluno(idAluno);
        Plano plano = buscarPlano(idPlano);
        validarNovaMatricula(idMatricula, aluno, plano);

        Matricula matricula = new Matricula(idMatricula, aluno, plano, LocalDate.now(), StatusMatricula.PENDENTE);
        matriculaRepo.salvar(matricula);
        return "Matrícula solicitada! Ela fica PENDENTE até você assinar os termos na recepção.";
    }

    private void validarNovaMatricula(int idMatricula, Aluno aluno, Plano plano) {
        if (matriculaRepo.existePorId(idMatricula)) {
            throw new RegraNegocioException("Já existe uma matrícula com o id " + idMatricula + ".");
        }
        if (!plano.aceitaNovaMatricula()) {
            throw new PlanoDescontinuadoException("O plano \"" + plano.getNome() + "\" foi descontinuado e não aceita matrícula nova.");
        }
        // regra de negócio: o aluno só pode ter uma matrícula em aberto por vez
        for (Matricula m : matriculaRepo.buscarPorAluno(aluno.getId())) {
            if (m.getStatus() == StatusMatricula.ATIVA || m.getStatus() == StatusMatricula.TRANCADA
                    || m.getStatus() == StatusMatricula.PENDENTE) {
                throw new RegraNegocioException("O aluno " + aluno.getNome() + " já tem a matrícula " + m.getId()
                        + " em aberto (" + m.getStatus() + ").");
            }
        }
    }

    public String confirmarAssinatura(int idMatricula, int idRecepcionista) {
        Matricula matricula = buscarMatricula(idMatricula);
        Recepcionista recepcionista = buscarRecepcionista(idRecepcionista);

        matricula.confirmarAssinatura(recepcionista); // lança TransicaoInvalidaException se n estiver PENDENTE
        matricula.setDataInicio(LocalDate.now());     // o período começa a contar da confirmação
        matriculaRepo.salvar(matricula);
        recepcionistaRepo.salvar(recepcionista);
        return "Assinatura confirmada! Matrícula ativa até: " + matricula.getDataFim();
    }

    public String trancarMatricula(int idMatricula, int dias) {
        Matricula matricula = buscarMatricula(idMatricula);
        matricula.trancar(dias);
        matriculaRepo.salvar(matricula);
        return "Matrícula trancada por " + dias + " dias. Novo vencimento: " + matricula.getDataFim();
    }

    public String reativarMatricula(int idMatricula) {
        Matricula matricula = buscarMatricula(idMatricula);
        matricula.reativar();
        matriculaRepo.salvar(matricula);
        return "Matrícula reativada!";
    }

    public String cancelarMatricula(int idMatricula) {
        Matricula matricula = buscarMatricula(idMatricula);
        matricula.cancelar();
        matriculaRepo.salvar(matricula);
        return "Matrícula cancelada.";
    }

    public List<Matricula> listarMatriculas() {
        return matriculaRepo.listarTodos();
    }

    public List<Matricula> listarMatriculasDoAluno(int idAluno) {
        return matriculaRepo.buscarPorAluno(idAluno);
    }

    // marca como VENCIDA toda matrícula ativa q já passou da data de fim. Roda qnd o sistema abre.
    public int atualizarVencidas() {
        int quantas = 0;
        LocalDate hoje = LocalDate.now();
        for (Matricula m : matriculaRepo.listarTodos()) {
            if (m.getStatus() == StatusMatricula.ATIVA && hoje.isAfter(m.getDataFim())) {
                m.vencer(hoje);
                matriculaRepo.salvar(m);
                quantas++;
            }
        }
        return quantas;
    }

    public List<Matricula> verificarInadimplencia() {
        atualizarVencidas();
        List<Matricula> inadimplentes = new ArrayList<>();
        for (Matricula m : matriculaRepo.listarTodos()) {
            if (m.getStatus() == StatusMatricula.VENCIDA) {
                inadimplentes.add(m);
            }
        }
        return inadimplentes;
    }

    //--------------------------------------------------------------------------------------------- pagamentos
    public String registrarPagamentoCartao(int idPagamento, int idMatricula, double valorPago, int parcelas, boolean credito) {
        Matricula matricula = buscarMatricula(idMatricula);
        validarPagamento(idPagamento, matricula);

        PagamentoCartao pagamento = new PagamentoCartao(idPagamento, matricula, valorPago, LocalDate.now(), parcelas, credito);
        String detalhe = parcelas + "x de R$ " + String.format("%.2f", pagamento.calcularValorParcela());
        return concluirPagamento(pagamento, matricula, detalhe);
    }

    public String registrarPagamentoDinheiro(int idPagamento, int idMatricula, double valorPago, double valorRecebido) {
        Matricula matricula = buscarMatricula(idMatricula);
        validarPagamento(idPagamento, matricula);

        PagamentoDinheiro pagamento = new PagamentoDinheiro(idPagamento, matricula, valorPago, LocalDate.now(), valorRecebido);
        String detalhe = "troco de R$ " + String.format("%.2f", pagamento.calcularTroco());
        return concluirPagamento(pagamento, matricula, detalhe);
    }

    public String registrarPagamentoPix(int idPagamento, int idMatricula, double valorPago, double percentualDesconto) {
        Matricula matricula = buscarMatricula(idMatricula);
        validarPagamento(idPagamento, matricula);

        PagamentoPix pagamento = new PagamentoPix(idPagamento, matricula, valorPago, LocalDate.now(), percentualDesconto);
        String detalhe = "pix com " + percentualDesconto + "% de desconto";
        return concluirPagamento(pagamento, matricula, detalhe);
    }

    private void validarPagamento(int idPagamento, Matricula matricula) {
        if (pagamentoRepo.existePorId(idPagamento)) {
            throw new PagamentoInvalidoException("Já existe um pagamento com o id " + idPagamento + ".");
        }
        validarMatriculaParaPagamento(matricula);
    }

    // público pq o menu confere isso antes de perguntar a forma de pagamento
    public void validarMatriculaParaPagamento(Matricula matricula) {
        if (!matricula.podeReceberPagamento()) {
            throw new PagamentoInvalidoException("Matrícula cancelada não recebe pagamento.");
        }
        if (matricula.getStatus() == StatusMatricula.PENDENTE) {
            throw new PagamentoInvalidoException("A matrícula ainda está PENDENTE. Confirme a assinatura antes de pagar.");
        }
    }

    // recebe a classe mãe: funciona com pix, cartão ou dinheiro (polimorfismo)
    private String concluirPagamento(Pagamento pagamento, Matricula matricula, String detalhe) {
        // matrícula vencida só volta a ficar ativa com pagamento (e se o plano ainda for vendido)
        boolean renovou = false;
        if (matricula.getStatus() == StatusMatricula.VENCIDA) {
            matricula.renovar(LocalDate.now());
            renovou = true;
        }
        pagamentoRepo.salvar(pagamento);
        matriculaRepo.salvar(matricula);

        // cada forma de pagamento calcula o valor final do seu jeito
        String texto = "Pagamento registrado! Valor final: R$ " + String.format("%.2f", pagamento.calcularValorFinal())
                + " (" + detalhe + ").";
        if (renovou) {
            texto = texto + " Matrícula renovada até: " + matricula.getDataFim();
        }
        return texto;
    }

    public List<Pagamento> listarPagamentosDaMatricula(int idMatricula) {
        buscarMatricula(idMatricula);
        return pagamentoRepo.buscarPorMatricula(idMatricula);
    }

    //----------------------------------------------------------------------------------------------- ids e buscas
    // id automático: maior id q já existe + 1
    public int proximoIdPlano() {
        int maior = 0;
        for (Plano p : planoRepo.listarTodos()) {
            if (p.getId() > maior) {
                maior = p.getId();
            }
        }
        return maior + 1;
    }

    public int proximoIdMatricula() {
        int maior = 0;
        for (Matricula m : matriculaRepo.listarTodos()) {
            if (m.getId() > maior) {
                maior = m.getId();
            }
        }
        return maior + 1;
    }

    public int proximoIdPagamento() {
        int maior = 0;
        for (Pagamento p : pagamentoRepo.listarTodos()) {
            if (p.getId() > maior) {
                maior = p.getId();
            }
        }
        return maior + 1;
    }

    public Matricula buscarMatricula(int idMatricula) {
        Matricula matricula = matriculaRepo.buscarPorId(idMatricula).orElse(null);
        if (matricula == null) {
            throw new EntidadeNaoEncontradaException("Matrícula " + idMatricula + " não encontrada.");
        }
        return matricula;
    }

    private Plano buscarPlano(int idPlano) {
        Plano plano = planoRepo.buscarPorId(idPlano).orElse(null);
        if (plano == null) {
            throw new EntidadeNaoEncontradaException("Plano " + idPlano + " não encontrado.");
        }
        return plano;
    }

    private Aluno buscarAluno(int idAluno) {
        Aluno aluno = alunoRepo.buscarPorId(idAluno).orElse(null);
        if (aluno == null) {
            throw new EntidadeNaoEncontradaException("Aluno " + idAluno + " não encontrado.");
        }
        return aluno;
    }

    private Recepcionista buscarRecepcionista(int idRecepcionista) {
        Recepcionista recepcionista = recepcionistaRepo.buscarPorId(idRecepcionista).orElse(null);
        if (recepcionista == null) {
            throw new EntidadeNaoEncontradaException("Recepcionista " + idRecepcionista + " não encontrada.");
        }
        return recepcionista;
    }
}
//Gerencia plano, matricula e pagamento
