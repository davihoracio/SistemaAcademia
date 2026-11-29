package view;

import controller.AulaColetivaController;
import controller.TreinoController;
import model.AulaColetiva;
import model.AvaliacaoFisica;
import model.Treino;
import model.Usuario;

import java.util.List;
import java.util.Scanner;

public class MenuAlunoView {
    private Scanner sc;
    private Usuario usuarioLogado;
    private TreinoController treinoCtrl;
    private AulaColetivaController aulaCtrl;

    public MenuAlunoView(Scanner sc, Usuario usuarioLogado,
                         TreinoController treinoCtrl,
                         AulaColetivaController aulaCtrl) {
        this.sc = sc;
        this.usuarioLogado = usuarioLogado;
        this.treinoCtrl = treinoCtrl;
        this.aulaCtrl = aulaCtrl;
    }

    public void exibir() {
        while (true) {
            System.out.println("\n=== ÁREA DO ALUNO (" + usuarioLogado.getPessoa().getNome() + ") ===");
            System.out.println("1. Consultar Meus Treinos");
            System.out.println("2. Consultar Minhas Avaliações Físicas");
            System.out.println("3. Listar Aulas Coletivas Disponíveis");
            System.out.println("4. Inscrever-se em Aula Coletiva");
            System.out.println("5. Cancelar Inscrição em Aula Coletiva");
            System.out.println("0. Sair (Logout)");

            int opcao = Console.lerInt(sc, "Escolha uma opção: ");

            switch (opcao) {
                case 1 -> consultarMeusTreinos();
                case 2 -> consultarMinhasAvaliacoes();
                case 3 -> listarAulasDisponiveis();
                case 4 -> inscreverEmAula();
                case 5 -> cancelarInscricaoAula();
                case 0 -> {
                    System.out.println("Saindo da área do aluno...");
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    private void consultarMeusTreinos() {
        System.out.println("\n--- Meus Treinos ---");
        int idAluno = usuarioLogado.getPessoa().getId();
        List<Treino> treinos = treinoCtrl.listarTreinosDoAluno(idAluno);

        if (treinos.isEmpty()) {
            System.out.println("Você ainda não possui treinos prescritos.");
            return;
        }
        for (Treino t : treinos) {
            System.out.println(t); // Utiliza o toString() detalhado da ficha de treino
            System.out.println("-----------------------------------");
        }
    }

    private void consultarMinhasAvaliacoes() {
        System.out.println("\n--- Histórico de Avaliações Físicas ---");
        int idAluno = usuarioLogado.getPessoa().getId();
        List<AvaliacaoFisica> avaliacoes = treinoCtrl.listarAvaliacoesDoAluno(idAluno);

        if (avaliacoes.isEmpty()) {
            System.out.println("Nenhuma avaliação física registrada até o momento.");
            return;
        }
        for (AvaliacaoFisica av : avaliacoes) {
            System.out.println(av);
        }
    }

    private void listarAulasDisponiveis() {
        System.out.println("\n--- Aulas Coletivas ---");
        List<AulaColetiva> aulas = aulaCtrl.listarAulasDisponiveis();
        if (aulas.isEmpty()) {
            System.out.println("Nenhuma aula coletiva disponível no momento.");
            return;
        }
        for (AulaColetiva a : aulas) {
            int vagasRestantes = a.getVagas() - a.getAlunos().size();
            System.out.printf("ID: %d | %s | Instrutor: %s | Horário: %s | Dias: %s | Vagas restantes: %d%n",
                    a.getId(), a.getModalidade(), a.getInstrutor().getNome(),
                    a.getHorario(), a.getDias(), vagasRestantes);
        }
    }

    private void inscreverEmAula() {
        System.out.println("\n--- Inscrição em Aula Coletiva ---");
        listarAulasDisponiveis();
        int idAula = Console.lerInt(sc, "Digite o ID da aula desejada: ");
        int idAluno = usuarioLogado.getPessoa().getId();

        String resultado = aulaCtrl.inscreverAlunoNaAula(idAula, idAluno);
        System.out.println(resultado);
    }

    private void cancelarInscricaoAula() {
        System.out.println("\n--- Cancelar Inscrição em Aula ---");
        int idAula = Console.lerInt(sc, "Digite o ID da aula que deseja sair: ");
        int idAluno = usuarioLogado.getPessoa().getId();

        String resultado = aulaCtrl.cancelarInscricao(idAula, idAluno);
        System.out.println(resultado);
    }
}