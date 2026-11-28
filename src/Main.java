import controller.*;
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
            // A ORDEM IMPORTA: cada repositório lê o arquivo ao ser criado
            // e precisa que os repositórios de que depende já estejam carregados.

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
            AulaColetivaController aulaCtrl = new AulaColetivaController(aulaRepo, instrutorRepo, alunoRepo);
            EquipamentoController equipamentoCtrl = new EquipamentoController(equipamentoRepo);
            TreinoController treinoCtrl = new TreinoController(alunoRepo, instrutorRepo, exercicioRepo,
                    treinoRepo, avaliacaoRepo, equipamentoRepo);

            // primeiro uso: sem nenhum usuário ninguém consegue entrar
            if (usuarioCtrl.listarUsuarios().isEmpty()) {
                System.out.println(usuarioCtrl.cadastrarAdmin(1, "Administrador", "52998224725",
                        LocalDate.of(1990, 1, 1), "0000-0000", 3000.0, LocalDate.now(),
                        "Gerente", "admin", "admin123"));
                System.out.println("Login inicial: admin / admin123");
            }

            new MenuPrincipal(usuarioCtrl, financeiroCtrl, aulaCtrl, equipamentoCtrl, treinoCtrl).iniciar();

        } catch (RuntimeException e) {
            // hoje uma linha inválida em qualquer .txt derruba a carga inteira
            System.out.println("Erro ao carregar os dados: " + e.getMessage());
            System.out.println("Confira os arquivos da pasta " + PASTA);
        }
    }
}
