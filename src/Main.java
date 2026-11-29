import controller.*;
import model.Perfil;
import model.StatusEquipamento;
import model.TipoPlano;
import model.Turno;
import repository.*;
import ui.MenuPrincipal;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;

public class Main {
    private static final String PASTA = "data/";

    public static void main(String[] args) {
        // pasta data/ criada automaticamente
        try {
            Files.createDirectories(Paths.get(PASTA));
        } catch (IOException e) {
            System.out.println("Não foi possível criar a pasta " + PASTA + ": " + e.getMessage());
            return;
        }

        try {

            // 1) pessoas
            AlunoRepository alunoRepo = new AlunoArquivo(PASTA + "alunos.txt");
            InstrutorRepository instrutorRepo = new InstrutorArquivo(PASTA + "instrutores.txt");
            AdministrativoRepository adminRepo = new AdministrativoArquivo(PASTA + "administrativos.txt");
            RecepcionistaRepository recepcionistaRepo = new RecepcionistaArquivo(PASTA + "recepcionistas.txt");
            PessoaLocalizador localizador = new PessoaLocalizador(alunoRepo, instrutorRepo, adminRepo, recepcionistaRepo);

            // 2) planos e equipamentos
            PlanoRepository planoRepo = new PlanoArquivo(PASTA + "planos.txt");
            EquipamentoRepository equipamentoRepo = new EquipamentoArquivo(PASTA + "equipamentos.txt");

            // 3) matrículas e exercícios
            MatriculaRepository matriculaRepo = new MatriculaArquivo(PASTA + "matriculas.txt",
                    alunoRepo, planoRepo, recepcionistaRepo);
            ExercicioRepository exercicioRepo = new ExercicioArquivo(PASTA + "exercicios.txt", equipamentoRepo);

            // 4) pagamentos
            PagamentoRepository pagamentoRepo = new PagamentoArquivo(PASTA + "pagamentos.txt", matriculaRepo);

            // 5) treinos, aulas e avaliações
            TreinoRepository treinoRepo = new TreinoArquivo(PASTA + "treinos.txt",
                    alunoRepo, instrutorRepo, exercicioRepo);
            AulaColetivaRepository aulaRepo = new AulaColetivaArquivo(PASTA + "aulas.txt",
                    instrutorRepo, alunoRepo);
            AvaliacaoFisicaRepository avaliacaoRepo = new AvaliacaoFisicaArquivo(PASTA + "avaliacoes.txt",
                    localizador, instrutorRepo);

            // 6) usuários por último (cada um aponta para uma pessoa)
            UsuarioRepository usuarioRepo = new UsuarioArquivo(PASTA + "usuarios.txt", localizador);

            // controllers
            UsuarioController usuarioCtrl = new UsuarioController(usuarioRepo, alunoRepo, instrutorRepo,
                    adminRepo, recepcionistaRepo);
            FinanceiroController financeiroCtrl = new FinanceiroController(planoRepo, matriculaRepo,
                    pagamentoRepo, alunoRepo, recepcionistaRepo);
            AulaColetivaController aulaCtrl = new AulaColetivaController(aulaRepo, instrutorRepo, alunoRepo, matriculaRepo);
            EquipamentoController equipamentoCtrl = new EquipamentoController(equipamentoRepo);
            TreinoController treinoCtrl = new TreinoController(alunoRepo, instrutorRepo, exercicioRepo,
                    treinoRepo, avaliacaoRepo, equipamentoRepo);

            // primeiro uso: sem nenhum usuário ninguém consegue entrar, então cria os dados de exemplo
            if (usuarioCtrl.listarUsuarios().isEmpty()) {
                carregarDadosDeExemplo(usuarioCtrl, financeiroCtrl, equipamentoCtrl);
                // se sobrou arquivo antigo na pasta, o cadastro de exemplo pode bater com dado q já existe
                if (usuarioCtrl.listarUsuarios().isEmpty()) {
                    System.out.println("Não deu pra criar os usuários de exemplo porque a pasta " + PASTA
                            + " tem dados antigos sem usuários.");
                    System.out.println("Apague a pasta " + PASTA + " e abra o sistema de novo.");
                    return;
                }
                System.out.println("Primeiro uso: dados de exemplo criados.");
                System.out.println("Logins: admin / admin123 | recep / recep123 | instrutor / instrutor123 | aluno / aluno123");
            }

            // toda vez q abre, marca como VENCIDA as matrículas q passaram da data de fim
            int vencidas = financeiroCtrl.atualizarVencidas();
            if (vencidas > 0) {
                System.out.println(vencidas + " matrícula(s) venceram e foram marcadas como VENCIDA.");
            }

            new MenuPrincipal(usuarioCtrl, financeiroCtrl, aulaCtrl, equipamentoCtrl, treinoCtrl).iniciar();

        } catch (RuntimeException e) {
            System.out.println("Erro ao carregar os dados: " + e.getMessage());
            System.out.println("Confira os arquivos da pasta " + PASTA);
        }
    }

    // um usuário de cada perfil, dois planos e um equipamento, pra já dar pra usar o sistema
    private static void carregarDadosDeExemplo(UsuarioController usuarioCtrl, FinanceiroController financeiroCtrl,
                                               EquipamentoController equipamentoCtrl) {
        usuarioCtrl.cadastrarAdmin(usuarioCtrl.proximoId(Perfil.ADMINISTRATIVO), "Carlos Gerente", "11111111111",
                LocalDate.of(1985, 5, 10), "(84) 99999-0001", 4500.00, LocalDate.of(2022, 1, 15),
                "Gerente Geral", "admin", "admin123");
        usuarioCtrl.cadastrarRecepcionista(usuarioCtrl.proximoId(Perfil.RECEPCIONISTA), "Ana Recepção", "22222222222",
                LocalDate.of(1998, 8, 20), "(84) 99999-0002", 1800.00, LocalDate.of(2024, 3, 1),
                Turno.MANHA, 10, "recep", "recep123");
        usuarioCtrl.cadastrarInstrutor(usuarioCtrl.proximoId(Perfil.INSTRUTOR), "Marcos Personal", "33333333333",
                LocalDate.of(1992, 11, 3), "(84) 99999-0003", 2800.00, LocalDate.of(2023, 6, 10),
                "CREF-12345/RN", 24, "instrutor", "instrutor123");
        usuarioCtrl.cadastrarAluno(usuarioCtrl.proximoId(Perfil.ALUNO), "João Aluno", "44444444444",
                LocalDate.of(2000, 4, 12), "(84) 99999-0004", "", "aluno", "aluno123");

        // só cria plano e equipamento se ainda n tiver nenhum
        if (financeiroCtrl.listarPlanos().isEmpty()) {
            financeiroCtrl.criarPlano(1, "Plano Mensal", 120.00, TipoPlano.MENSAL);
            financeiroCtrl.criarPlano(2, "Plano Trimestral", 320.00, TipoPlano.TRIMESTRAL);
        }
        if (equipamentoCtrl.listarEquipamentos().isEmpty()) {
            equipamentoCtrl.cadastrarEquipamento(1, "Supino Reto", StatusEquipamento.DISPONIVEL);
        }
    }
}
