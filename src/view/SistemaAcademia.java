package view;

import controller.*;
import model.*;
import repository.*;

import java.time.LocalDate;

public class SistemaAcademia {
    private MenuPrincipalView menuPrincipal;

    public SistemaAcademia() {
        // 1. Repositories
        UsuarioRepository usuarioRepo = new UsuarioRepository();
        AlunoRepository alunoRepo = new AlunoRepository();
        InstrutorRepository instrutorRepo = new InstrutorRepository();
        AdministrativoRepository adminRepo = new AdministrativoRepository();
        RecepcionistaRepository recepcionistaRepo = new RecepcionistaRepository();

        PlanoRepository planoRepo = new PlanoRepository();
        MatriculaRepository matriculaRepo = new MatriculaRepository();
        PagamentoRepository pagamentoRepo = new PagamentoRepository();

        EquipamentoRepository equipamentoRepo = new EquipamentoRepository();
        ExercicioRepository exercicioRepo = new ExercicioRepository();
        TreinoRepository treinoRepo = new TreinoRepository();
        AvaliacaoFisicaRepository avaliacaoRepo = new AvaliacaoFisicaRepository();
        AulaColetivaRepository aulaRepo = new AulaColetivaRepository();

        // 2. Controllers
        UsuarioController usuarioCtrl = new UsuarioController(
                usuarioRepo, alunoRepo, instrutorRepo, adminRepo, recepcionistaRepo
        );
        FinanceiroController financeiroCtrl = new FinanceiroController(
                planoRepo, matriculaRepo, pagamentoRepo, alunoRepo, recepcionistaRepo
        );
        EquipamentoController equipCtrl = new EquipamentoController(equipamentoRepo);
        TreinoController treinoCtrl = new TreinoController(
                alunoRepo, instrutorRepo, exercicioRepo, treinoRepo, avaliacaoRepo, equipamentoRepo
        );
        AulaColetivaController aulaCtrl = new AulaColetivaController(
                aulaRepo, instrutorRepo, alunoRepo
        );

        // 3. Seed inicial e montagem da View principal
        carregarDadosIniciais(usuarioCtrl, financeiroCtrl, equipCtrl);
        this.menuPrincipal = new MenuPrincipalView(
                usuarioCtrl, financeiroCtrl, treinoCtrl, aulaCtrl, equipCtrl
        );
    }

    public void iniciar() {
        menuPrincipal.iniciar();
    }

    private void carregarDadosIniciais(UsuarioController usuarioCtrl,
                                       FinanceiroController financeiroCtrl,
                                       EquipamentoController equipCtrl) {
        if (!usuarioCtrl.listarUsuarios().isEmpty()) {
            return;
        }

        usuarioCtrl.cadastrarAdmin(
                1, "Carlos Gerente", "111.111.111-11", LocalDate.of(1985, 5, 10),
                "(84) 99999-0001", 4500.00, LocalDate.of(2022, 1, 15),
                "Gerente Geral", "admin", "123"
        );
        usuarioCtrl.cadastrarRecepcionista(
                2, "Ana Recepção", "222.222.222-22", LocalDate.of(1998, 8, 20),
                "(84) 99999-0002", 1800.00, LocalDate.of(2024, 3, 1),
                Turno.MANHA, 10, "recep", "123"
        );
        usuarioCtrl.cadastrarInstrutor(
                3, "Marcos Personal", "333.333.333-33", LocalDate.of(1992, 11, 3),
                "(84) 99999-0003", 2800.00, LocalDate.of(2023, 6, 10),
                "CREF-12345/RN", 24, "instrutor", "123"
        );
        usuarioCtrl.cadastrarAluno(
                4, "João Aluno", "444.444.444-44", LocalDate.of(2000, 4, 12),
                "(84) 99999-0004", "", "aluno", "123"
        );

        financeiroCtrl.criarPlano(1, "Plano Mensal", 120.00, TipoPlano.MENSAL);
        financeiroCtrl.criarPlano(2, "Plano Trimestral", 320.00, TipoPlano.TRIMESTRAL);
        equipCtrl.cadastrarEquipamento(1, "Supino Reto", StatusEquipamento.DISPONIVEL);
    }
}