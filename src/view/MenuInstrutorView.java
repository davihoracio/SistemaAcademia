package view;

import controller.AulaColetivaController;
import controller.TreinoController;
import model.AulaColetiva;
import model.Exercicio;
import model.GrupoMuscular;
import model.Usuario;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class MenuInstrutorView {
    private Scanner sc;
    private Usuario usuarioLogado;
    private TreinoController treinoCtrl;
    private AulaColetivaController aulaCtrl;

    public MenuInstrutorView(Scanner sc, Usuario usuarioLogado,
                             TreinoController treinoCtrl,
                             AulaColetivaController aulaCtrl) {
        this.sc = sc;
        this.usuarioLogado = usuarioLogado;
        this.treinoCtrl = treinoCtrl;
        this.aulaCtrl = aulaCtrl;
    }

    public void exibir() {
        while (true) {
            System.out.println("\n=== MENU INSTRUTOR (" + usuarioLogado.getPessoa().getNome() + ") ===");
            System.out.println("1. Criar Ficha de Treino para Aluno");
            System.out.println("2. Adicionar Exercício a um Treino");
            System.out.println("3. Cadastrar Novo Exercício no Catálogo");
            System.out.println("4. Registrar Avaliação Física");
            System.out.println("5. Criar Aula Coletiva");
            System.out.println("6. Listar Aulas Coletivas");
            System.out.println("0. Sair (Logout)");

            int opcao = Console.lerInt(sc, "Escolha uma opção: ");

            switch (opcao) {
                case 1 -> criarTreino();
                case 2 -> adicionarExercicioAoTreino();
                case 3 -> cadastrarExercicioCatalogo();
                case 4 -> registrarAvaliacaoFisica();
                case 5 -> criarAulaColetiva();
                case 6 -> listarAulas();
                case 0 -> {
                    System.out.println("Encerrando sessão do instrutor...");
                    return;
                }
                default -> System.out.println("Opção inválida.");
            }
        }
    }

    // --- GESTÃO DE TREINOS E AVALIAÇÕES ---

    private void criarTreino() {
        System.out.println("\n--- Criar Ficha de Treino ---");
        int idTreino = Console.lerInt(sc, "ID do Treino: ");
        int idAluno = Console.lerInt(sc, "ID do Aluno: ");
        String objetivo = Console.lerTexto(sc, "Objetivo do treino (ex: Hipertrofia, Emagrecimento): ");

        // Usa automaticamente o ID do instrutor autenticado
        int idInstrutor = usuarioLogado.getPessoa().getId();

        String resultado = treinoCtrl.montarTreino(idTreino, idAluno, idInstrutor, objetivo);
        System.out.println(resultado);
    }

    private void adicionarExercicioAoTreino() {
        System.out.println("\n--- Adicionar Exercício ao Treino ---");
        listarExerciciosCatalogo();

        int idTreino = Console.lerInt(sc, "ID do Treino: ");
        int idExercicio = Console.lerInt(sc, "ID do Exercício: ");
        int series = Console.lerInt(sc, "Número de séries: ");
        int repeticoes = Console.lerInt(sc, "Repetições por série: ");
        double carga = Console.lerDouble(sc, "Carga sugerida (kg): ");

        String resultado = treinoCtrl.adicionarExercicioNoTreino(idTreino, idExercicio);
        System.out.println(resultado);
    }

    private void cadastrarExercicioCatalogo() {
        System.out.println("\n--- Novo Exercício no Catálogo ---");
        int id = Console.lerInt(sc, "ID do Exercício: ");
        String nome = Console.lerTexto(sc, "Nome do Exercício (ex: Supino Inclinado): ");
        GrupoMuscular grupo = Console.lerEnum(sc, "Grupo Muscular:", GrupoMuscular.class);
        double peso = Console.lerDouble(sc, "Peso / Carga (kg): ");
        int idEquipamento = Console.lerInt(sc, "ID do Equipamento utilizado: ");
        int repeticoes = Console.lerInt(sc, "Número de repetições: ");

        String resultado = treinoCtrl.cadastrarExercicio(id, nome, grupo, peso, idEquipamento, repeticoes);
        System.out.println(resultado);
    }

    private void listarExerciciosCatalogo() {
        System.out.println("\n--- Exercícios Disponíveis ---");
        List<Exercicio> exercicios = treinoCtrl.listarExercicios();
        if (exercicios.isEmpty()) {
            System.out.println("Nenhum exercício cadastrado no catálogo.");
            return;
        }
        for (Exercicio e : exercicios) {
            System.out.printf("ID: %d | %s (%s)%n", e.getId(), e.getNome(), e.getGrupoMuscular());
        }
    }

    private void registrarAvaliacaoFisica() {
        System.out.println("\n--- Registrar Avaliação Física ---");
        int idAvaliacao = Console.lerInt(sc, "ID da Avaliação: ");
        int idAluno = Console.lerInt(sc, "ID do Aluno: ");
        double peso = Console.lerDouble(sc, "Peso (kg): ");
        double altura = Console.lerDouble(sc, "Altura (m, ex: 1.75): ");
        double percentualGordura = Console.lerDouble(sc, "Percentual de Gordura (%): ");

        int idInstrutor = usuarioLogado.getPessoa().getId();

        String resultado = treinoCtrl.registrarAvaliacao(idAvaliacao, idAluno, idInstrutor, LocalDate.now(), altura, percentualGordura);
        System.out.println(resultado);
    }

    // --- GESTÃO DE AULAS COLETIVAS ---

    private void criarAulaColetiva() {
        System.out.println("\n--- Criar Aula Coletiva ---");
        int idAula = Console.lerInt(sc, "ID da Aula: ");
        String modalidade = Console.lerTexto(sc, "Modalidade (ex: Spinning, FitDance, Cross): ");
        int capacidade = Console.lerInt(sc, "Capacidade máxima de alunos: ");
        LocalTime horarioInicio = lerHorario("Horário de início");
        int duracaoMinutos = Console.lerInt(sc, "Duração (em minutos): ");

        List<DayOfWeek> diasSemana = new ArrayList<>();
        System.out.println("Adicione os dias da semana em que a aula ocorre:");
        do {
            DayOfWeek dia = Console.lerEnum(sc, "Selecione o dia:", DayOfWeek.class);
            if (!diasSemana.contains(dia)) {
                diasSemana.add(dia);
            }
        } while (Console.lerSimNao(sc, "Deseja adicionar outro dia da semana?"));

        int idInstrutor = usuarioLogado.getPessoa().getId();

        String resultado = aulaCtrl.criarAula(idAula, modalidade, idInstrutor, diasSemana, horarioInicio, capacidade);
        System.out.println(resultado);
    }

    private void listarAulas() {
        System.out.println("\n--- Aulas Coletivas Cadastradas ---");
        List<AulaColetiva> aulas = aulaCtrl.listarAulasDisponiveis();
        if (aulas.isEmpty()) {
            System.out.println("Nenhuma aula coletiva cadastrada.");
            return;
        }
        for (AulaColetiva a : aulas) {
            System.out.printf("ID: %d | %s | Instrutor: %s | Horário: %s | Vagas: %d/%d%n",
                    a.getId(), a.getModalidade(), a.getInstrutor().getNome(),
                    a.getHorario(), a.getAlunos().size(), a.getVagas());
        }
    }

    private LocalTime lerHorario(String prompt) {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        while (true) {
            System.out.print(prompt + " (HH:mm, ex: 18:30): ");
            try {
                return LocalTime.parse(sc.nextLine().trim(), fmt);
            } catch (DateTimeParseException e) {
                System.out.println("Horário inválido. Use o formato hora:minuto (ex: 09:00).");
            }
        }
    }
}