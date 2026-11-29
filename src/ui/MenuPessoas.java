package ui;

import controller.UsuarioController;
import exception.RegraNegocioException;
import model.Aluno;
import model.Funcionario;
import model.Perfil;
import model.Permissao;
import model.Turno;
import model.Usuario;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

public class MenuPessoas extends MenuBase {
    private final UsuarioController usuarioCtrl;

    public MenuPessoas(Entrada in, UsuarioController usuarioCtrl) {
        super(in);
        this.usuarioCtrl = usuarioCtrl;
    }

    @Override
    protected String titulo() {
        return "PESSOAS E USUÁRIOS";
    }

    @Override
    protected void mostrarOpcoes() {
        secao("Usuários");
        item(1, "Cadastrar usuário", Permissao.GERENCIAR_PESSOAS);
        item(2, "Listar usuários", Permissao.GERENCIAR_PESSOAS);
        item(3, "Alterar nome e telefone de um usuário", Permissao.GERENCIAR_PESSOAS);
        item(4, "Remover usuário", Permissao.GERENCIAR_PESSOAS);
        item(5, "Desbloquear usuário", Permissao.GERENCIAR_PESSOAS);
        secao("Alunos");
        item(6, "Cadastrar aluno", Permissao.CADASTRAR_ALUNOS);
        item(7, "Listar alunos", Permissao.CADASTRAR_ALUNOS);
        secao("Relatórios");
        item(8, "Folha de pagamento", Permissao.VER_RELATORIOS);
    }

    @Override
    protected void executar(int opcao) {
        switch (opcao) {
            case 1:
                exigir(Permissao.GERENCIAR_PESSOAS);
                cadastrarUsuario();
                break;
            case 2:
                exigir(Permissao.GERENCIAR_PESSOAS);
                listarUsuarios();
                break;
            case 3:
                exigir(Permissao.GERENCIAR_PESSOAS);
                alterarDados();
                break;
            case 4:
                exigir(Permissao.GERENCIAR_PESSOAS);
                removerUsuario();
                break;
            case 5:
                exigir(Permissao.GERENCIAR_PESSOAS);
                System.out.println(usuarioCtrl.desbloquearUsuario(in.lerTexto("Login do usuário")));
                break;
            case 6:
                exigir(Permissao.CADASTRAR_ALUNOS);
                cadastrarPessoa(Perfil.ALUNO);
                break;
            case 7:
                exigir(Permissao.CADASTRAR_ALUNOS);
                listarAlunos();
                break;
            case 8:
                exigir(Permissao.VER_RELATORIOS);
                folhaDePagamento();
                break;
            default:
                System.out.println("Opção inválida.");
        }
    }

    private void listarUsuarios() {
        List<Usuario> usuarios = usuarioCtrl.listarUsuarios();
        if (usuarios.isEmpty()) {
            System.out.println("Nenhum usuário cadastrado.");
            return;
        }
        for (Usuario u : usuarios) {
            String situacao = "";
            if (u.estaBloqueado()) {
                situacao = " [BLOQUEADO]";
            }
            System.out.println("Login: " + u.getLogin() + " | " + u.getPessoa().getNome() + " | CPF " + u.getPessoa().getCpf()
                    + " | " + u.getPerfil() + " (id " + u.getPessoa().getId() + ")" + situacao);
        }
    }

    private void listarAlunos() {
        List<Aluno> alunos = usuarioCtrl.listarAlunos();
        if (alunos.isEmpty()) {
            System.out.println("Nenhum aluno cadastrado.");
            return;
        }
        for (Aluno a : alunos) {
            System.out.println("ID " + a.getId() + " | " + a.getNome() + " | CPF " + a.getCpf() + " | Tel " + a.getTelefone());
        }
    }

    private void alterarDados() {
        String login = in.lerTexto("Login do usuário");
        String nome = in.lerTexto("Novo nome");
        String telefone = in.lerTexto("Novo telefone");
        System.out.println(usuarioCtrl.alterarDadosPessoa(login, nome, telefone));
    }

    private void removerUsuario() {
        String login = in.lerTexto("Login do usuário");
        if (login.equals(logado.getLogin())) {
            throw new RegraNegocioException("Você não pode remover o usuário com o qual está logado.");
        }
        System.out.println(usuarioCtrl.removerUsuario(login));
    }

    // cada funcionário calcula o salário do seu jeito: o menu só chama calcularSalario()
    private void folhaDePagamento() {
        List<Funcionario> funcionarios = usuarioCtrl.listarFuncionarios();
        if (funcionarios.isEmpty()) {
            System.out.println("Nenhum funcionário cadastrado.");
            return;
        }
        System.out.println("--- Folha de pagamento ---");
        for (Funcionario f : funcionarios) {
            System.out.println(f.getClass().getSimpleName() + " | " + f.getNome() + " | base " + reais(f.getSalarioBase())
                    + " | salário " + reais(f.calcularSalario()));
        }
        System.out.println("Total da folha: " + reais(usuarioCtrl.calcularTotalFolha()));
    }

    private void cadastrarUsuario() {
        cadastrarPessoa(in.lerEnum("Tipo de usuário", Perfil.values()));
    }

    // mesma conta do Aluno.ehMenorDeIdade(), feita antes de criar o aluno
    // só para decidir se o menu precisa perguntar o responsável
    private boolean ehMenorDeIdade(LocalDate nascimento) {
        return Period.between(nascimento, LocalDate.now()).getYears() < 18;
    }

    private void cadastrarPessoa(Perfil tipo) {
        int id = usuarioCtrl.proximoId(tipo); // id automático: maior id existente + 1
        System.out.println("ID gerado automaticamente: " + id);
        String nome = in.lerTexto("Nome");
        String cpf = in.lerTexto("CPF (só números)");
        usuarioCtrl.validarCpfDisponivel(tipo, cpf); // se já existe, interrompe aqui
        LocalDate nasc = in.lerData("Data de nascimento");
        if (tipo != Perfil.ALUNO) {
            usuarioCtrl.validarIdadeFuncionario(nasc); // menor de 18 não pode ser funcionário
        }
        String tel = in.lerTexto("Telefone");

        double salario = 0;
        LocalDate admissao = null;
        if (tipo != Perfil.ALUNO) {
            salario = in.lerDouble("Salário base");
            admissao = in.lerData("Data de admissão");
        }
        String cref = "";
        if (tipo == Perfil.INSTRUTOR) {
            cref = in.lerTexto("CREF (obrigatório)"); // não aceita vazio
        }
        String login = in.lerTexto("Login");
        usuarioCtrl.validarLoginDisponivel(login); // se já existe, interrompe aqui
        String senha = in.lerTexto("Senha");
        usuarioCtrl.validarSenha(senha);

        switch (tipo) {
            case ALUNO:
                String resp = "";
                if (ehMenorDeIdade(nasc)) {
                    System.out.println("Aluno menor de 18 anos: é obrigatório informar o responsável.");
                    resp = in.lerTexto("Nome do responsável");
                }
                System.out.println(usuarioCtrl.cadastrarAluno(id, nome, cpf, nasc, tel, resp, login, senha));
                break;
            case INSTRUTOR:
                System.out.println(usuarioCtrl.cadastrarInstrutor(id, nome, cpf, nasc, tel, salario, admissao,
                        cref, in.lerInt("Carga horária semanal"), login, senha));
                break;
            case RECEPCIONISTA:
                Turno turno = in.lerEnum("Turno", Turno.values());
                System.out.println(usuarioCtrl.cadastrarRecepcionista(id, nome, cpf, nasc, tel, salario, admissao,
                        turno, in.lerInt("Meta de matrículas"), login, senha));
                break;
            case ADMINISTRATIVO:
                System.out.println(usuarioCtrl.cadastrarAdmin(id, nome, cpf, nasc, tel, salario, admissao,
                        in.lerTexto("Cargo"), login, senha));
                break;
        }
    }
}
