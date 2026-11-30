package controller;

import exception.EntidadeNaoEncontradaException;
import exception.RegraNegocioException;
import model.*;
import repository.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class UsuarioController {
    private static final int MAX_TENTATIVAS = 3;

    private UsuarioRepository usuarioRepo;
    private AlunoRepository alunoRepo;
    private InstrutorRepository instrutorRepo;
    private AdministrativoRepository adminRepo;
    private RecepcionistaRepository recepcionistaRepo;

    public UsuarioController(UsuarioRepository usuarioRepo, AlunoRepository alunoRepo, InstrutorRepository instrutorRepo, AdministrativoRepository adminRepo, RecepcionistaRepository recepcionistaRepo) {
        this.usuarioRepo = usuarioRepo;
        this.alunoRepo = alunoRepo;
        this.instrutorRepo = instrutorRepo;
        this.adminRepo = adminRepo;
        this.recepcionistaRepo = recepcionistaRepo;
    }

    // Quem conta as tentativas é o próprio Usuario (tentativasErradas).
    // O usuário é salvo depois de CADA tentativa, então o bloqueio vale mesmo depois de reabrir o programa.
    // Se já estiver bloqueado, Usuario.autenticar() lança AcessoNegadoException.
    public Usuario login(String login, String senhaDigitada) {
        Usuario usuario = usuarioRepo.buscarPorLogin(login).orElse(null);
        if (usuario == null) {
            return null;
        }
        protegerUltimoAdministrativo(usuario);
        boolean autenticou;
        try {
            autenticou = usuario.autenticar(senhaDigitada);
            protegerUltimoAdministrativo(usuario);
        } finally {
            usuarioRepo.salvar(usuario); // grava o contador de tentativas
        }
        if (autenticou) {
            return usuario;
        }
        return null;
    }

    // só administrativo desbloqueia usuário, então o último administrativo ativo não pode ficar bloqueado,
    // senão ninguém mais consegue administrar o sistema
    private void protegerUltimoAdministrativo(Usuario usuario) {
        if (usuario.getPerfil() != Perfil.ADMINISTRATIVO || !usuario.estaBloqueado()) {
            return;
        }
        for (Usuario outro : usuarioRepo.listarTodos()) {
            if (outro != usuario && outro.getPerfil() == Perfil.ADMINISTRATIVO && !outro.estaBloqueado()) {
                return;
            }
        }
        usuario.desbloquear();
    }

    //--------------------------------------------------------------------------------------metodos extra
    public boolean estaBloqueado(String login) {
        Usuario usuario = usuarioRepo.buscarPorLogin(login).orElse(null);
        return usuario != null && usuario.estaBloqueado();
    }

    public int tentativasRestantes(String login) {
        Usuario usuario = usuarioRepo.buscarPorLogin(login).orElse(null);
        if (usuario == null) {
            return MAX_TENTATIVAS;
        }
        int restantes = MAX_TENTATIVAS - usuario.getTentativasErradas();
        if (restantes < 0) {
            return 0;
        }
        return restantes;
    }

    // só quem tem GERENCIAR_PESSOAS chega aqui (conferido no menu)
    public String desbloquearUsuario(String login) {
        Usuario usuario = usuarioRepo.buscarPorLogin(login).orElse(null);
        if (usuario == null) {
            return "Erro: Usuário não encontrado.";
        }
        usuario.desbloquear();
        usuarioRepo.salvar(usuario);
        return "Usuário desbloqueado com sucesso!";
    }

    //---------------------------------------------------------------------------------------------------------
    public String cadastrarAluno(int id, String nome, String cpf, LocalDate dataNascimento, String telefone, String responsavel, String login, String senha) {
        try {
            validarCadastro(Perfil.ALUNO, nome, cpf, login, senha);
            if (alunoRepo.existePorId(id)) {
                throw new RegraNegocioException("Já existe um aluno com o id " + id + ".");
            }
            Aluno aluno = new Aluno(id, nome, cpf, dataNascimento, telefone, responsavel);
            alunoRepo.salvar(aluno);
            Usuario usuario = new Usuario(login, senha, Perfil.ALUNO, aluno);
            usuarioRepo.salvar(usuario);
            return "Aluno cadastrado com sucesso!";
        } catch (RegraNegocioException e) {
            return "Erro no cadastro: " + e.getMessage();
        }
    }


    public String cadastrarInstrutor(int id, String nome, String cpf, LocalDate dataNascimento, String telefone, double salarioBase, LocalDate dataAdmissao, String cref, int cargaHorariaSemanal, String login, String senha) {
        try {
            validarCadastro(Perfil.INSTRUTOR, nome, cpf, login, senha);
            validarFuncionario(salarioBase);
            if (cargaHorariaSemanal <= 0) {
                throw new RegraNegocioException("A carga horária semanal precisa ser maior que zero.");
            }
            if (instrutorRepo.existePorId(id)) {
                throw new RegraNegocioException("Já existe um instrutor com o id " + id + ".");
            }
            Instrutor instrutor = new Instrutor(id, nome, cpf, dataNascimento, telefone, salarioBase, dataAdmissao, cref, cargaHorariaSemanal);
            instrutorRepo.salvar(instrutor);
            Usuario usuario = new Usuario(login, senha, Perfil.INSTRUTOR, instrutor);
            usuarioRepo.salvar(usuario);
            return "Instrutor cadastrado com sucesso!";
        } catch (RegraNegocioException e) {
            return "Erro no cadastro: " + e.getMessage();
        }
    }



    public String cadastrarAdmin(int id, String nome, String cpf, LocalDate dataNascimento, String telefone, double salarioBase, LocalDate dataAdmissao, String cargo, String login, String senha) {
        try {
            validarCadastro(Perfil.ADMINISTRATIVO, nome, cpf, login, senha);
            validarFuncionario(salarioBase);
            if (adminRepo.existePorId(id)) {
                throw new RegraNegocioException("Já existe um administrativo com o id " + id + ".");
            }
            Administrativo admin = new Administrativo(id, nome, cpf, dataNascimento, telefone, salarioBase, dataAdmissao, cargo);
            adminRepo.salvar(admin);
            Usuario usuario = new Usuario(login, senha, Perfil.ADMINISTRATIVO, admin);
            usuarioRepo.salvar(usuario);
            return "Administrativo cadastrado com sucesso!";
        } catch (RegraNegocioException e) {
            return "Erro no cadastro: " + e.getMessage();
        }
    }

    public String cadastrarRecepcionista(int id, String nome, String cpf, LocalDate dataNascimento, String telefone, double salarioBase, LocalDate dataAdmissao, Turno turno, int metaMatriculas, String login, String senha) {
        try {
            validarCadastro(Perfil.RECEPCIONISTA, nome, cpf, login, senha);
            validarFuncionario(salarioBase);
            if (metaMatriculas < 0) {
                throw new RegraNegocioException("A meta de matrículas não pode ser negativa.");
            }
            if (recepcionistaRepo.existePorId(id)) {
                throw new RegraNegocioException("Já existe uma recepcionista com o id " + id + ".");
            }
            Recepcionista recep = new Recepcionista(id, nome, cpf, dataNascimento, telefone, salarioBase, dataAdmissao, turno, metaMatriculas, 0);
            recepcionistaRepo.salvar(recep);
            Usuario usuario = new Usuario(login, senha, Perfil.RECEPCIONISTA, recep);
            usuarioRepo.salvar(usuario);
            return "Recepcionista cadastrado com sucesso!";
        } catch (RegraNegocioException e) {
            return "Erro no cadastro: " + e.getMessage();
        }
    }




    public List<Usuario> listarUsuarios() {
        return usuarioRepo.listarTodos();
    }

    public List<Aluno> listarAlunos() {
        return alunoRepo.listarTodos();
    }

    // todos os funcionários numa lista só (instrutor, administrativo e recepcionista são Funcionario)
    public List<Funcionario> listarFuncionarios() {
        List<Funcionario> funcionarios = new ArrayList<>();
        funcionarios.addAll(instrutorRepo.listarTodos());
        funcionarios.addAll(adminRepo.listarTodos());
        funcionarios.addAll(recepcionistaRepo.listarTodos());
        return funcionarios;
    }

    // folha de pagamento: cada funcionário calcula o salário do seu jeito (polimorfismo)
    public double calcularTotalFolha() {
        double total = 0;
        for (Funcionario f : listarFuncionarios()) {
            total = total + f.calcularSalario();
        }
        return total;
    }

    // alteração de cadastro: nome e telefone de quem é dono do login
    public String alterarDadosPessoa(String login, String novoNome, String novoTelefone) {
        Usuario usuario = usuarioRepo.buscarPorLogin(login).orElse(null);
        if (usuario == null) {
            throw new EntidadeNaoEncontradaException("Usuário " + login + " não encontrado.");
        }
        if (novoNome == null || novoNome.isBlank()) {
            throw new RegraNegocioException("O nome é obrigatório.");
        }
        Pessoa pessoa = usuario.getPessoa();
        pessoa.setNome(novoNome);
        pessoa.setTelefone(novoTelefone);
        salvarPessoa(pessoa);
        return "Dados de " + pessoa.getNome() + " atualizados!";
    }

    // cada tipo de pessoa fica num arquivo, então salva no repositório certo
    private void salvarPessoa(Pessoa pessoa) {
        if (pessoa instanceof Aluno) {
            alunoRepo.salvar((Aluno) pessoa);
        } else if (pessoa instanceof Instrutor) {
            instrutorRepo.salvar((Instrutor) pessoa);
        } else if (pessoa instanceof Administrativo) {
            adminRepo.salvar((Administrativo) pessoa);
        } else if (pessoa instanceof Recepcionista) {
            recepcionistaRepo.salvar((Recepcionista) pessoa);
        }
    }

    public String alterarSenha(Usuario usuario, String senhaAtual, String novaSenha) {
        if (!usuario.getSenhaHash().equals(Usuario.gerarHash(senhaAtual))) {
            throw new RegraNegocioException("A senha atual não confere.");
        }
        validarSenha(novaSenha);
        usuario.alterarSenha(novaSenha);
        usuarioRepo.salvar(usuario);
        return "Senha alterada com sucesso!";
    }

    // id automático: maior id já existente daquele tipo + 1 (começa em 1).
    // Os ids se repetem entre os tipos de pessoa (aluno 1 e instrutor 1), por isso é por tipo.
    public int proximoId(Perfil tipo) {
        int maior = 0;
        if (tipo == Perfil.ALUNO) {
            for (Aluno a : alunoRepo.listarTodos()) {
                if (a.getId() > maior) {
                    maior = a.getId();
                }
            }
        } else if (tipo == Perfil.INSTRUTOR) {
            for (Instrutor i : instrutorRepo.listarTodos()) {
                if (i.getId() > maior) {
                    maior = i.getId();
                }
            }
        } else if (tipo == Perfil.ADMINISTRATIVO) {
            for (Administrativo a : adminRepo.listarTodos()) {
                if (a.getId() > maior) {
                    maior = a.getId();
                }
            }
        } else if (tipo == Perfil.RECEPCIONISTA) {
            for (Recepcionista r : recepcionistaRepo.listarTodos()) {
                if (r.getId() > maior) {
                    maior = r.getId();
                }
            }
        }
        return maior + 1;
    }


    public Pessoa buscarPorCpf(String cpf) {
        for (Usuario u : usuarioRepo.listarTodos()) {
            if (u.getPessoa().getCpf().equals(cpf)) {
                return u.getPessoa();
            }
        }
        return null;
    }

    public String removerUsuario(String login) {
        Usuario usuario = usuarioRepo.buscarPorLogin(login).orElse(null);
        if (usuario == null) {
            return "Erro: Usuário não encontrado.";
        }
        usuarioRepo.remover(login);
        return "Usuário removido com sucesso!";
    }

    //------------------------------------------------------------------------------------------ validações
    // validação de dados com exceção (item f.ii) + login único e CPF único
    private void validarCadastro(Perfil tipo, String nome, String cpf, String login, String senha) {
        if (nome == null || nome.isBlank()) {
            throw new RegraNegocioException("O nome é obrigatório.");
        }
        validarCpfDisponivel(tipo, cpf);
        validarLoginDisponivel(login);
        validarSenha(senha);
    }

    // Os 4 métodos abaixo são públicos para o menu conferir cada campo LOGO DEPOIS de digitado,
    // interrompendo o cadastro na hora. O cadastrar...() chama de novo no final como garantia.
    public void validarIdDisponivel(Perfil tipo, int id) {
        boolean existe = false;
        if (tipo == Perfil.ALUNO) {
            existe = alunoRepo.existePorId(id);
        } else if (tipo == Perfil.INSTRUTOR) {
            existe = instrutorRepo.existePorId(id);
        } else if (tipo == Perfil.ADMINISTRATIVO) {
            existe = adminRepo.existePorId(id);
        } else if (tipo == Perfil.RECEPCIONISTA) {
            existe = recepcionistaRepo.existePorId(id);
        }
        if (existe) {
            throw new RegraNegocioException("Já existe uma pessoa do tipo " + tipo + " com o id " + id + ".");
        }
    }

    // funcionário só maior de idade (a regra mesma está no construtor de Funcionario)
    public void validarIdadeFuncionario(LocalDate nascimento) {
        if (!Funcionario.ehMaiorDeIdade(nascimento)) {
            throw new RegraNegocioException("Funcionário precisa ter 18 anos ou mais.");
        }
    }

    public void validarCpfDisponivel(Perfil tipo, String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}")) {
            throw new RegraNegocioException("O CPF precisa ter 11 números.");
        }
        if (cpfJaCadastrado(tipo, cpf)) {
            if (tipo == Perfil.ALUNO) {
                throw new RegraNegocioException("Já existe um aluno cadastrado com esse CPF.");
            }
            throw new RegraNegocioException("Já existe um funcionário cadastrado com esse CPF.");
        }
    }

    public void validarLoginDisponivel(String login) {
        if (login == null || login.isBlank()) {
            throw new RegraNegocioException("O login é obrigatório.");
        }
        if (usuarioRepo.existePorLogin(login)) {
            throw new RegraNegocioException("Já existe um usuário com o login " + login + ".");
        }
    }

    public void validarSenha(String senha) {
        if (senha == null || senha.length() < 4) {
            throw new RegraNegocioException("A senha precisa ter pelo menos 4 caracteres.");
        }
    }

    private void validarFuncionario(double salarioBase) {
        if (salarioBase < 0) {
            throw new RegraNegocioException("O salário base não pode ser negativo.");
        }
    }

    // O CPF é único DENTRO de cada vínculo: um aluno não repete o CPF de outro aluno, e um
    // funcionário (instrutor, recepcionista ou administrativo) não repete o de outro funcionário.
    // A mesma pessoa pode ter os dois vínculos (aluno e funcionário) com o mesmo CPF.
    private boolean cpfJaCadastrado(Perfil tipo, String cpf) {
        if (tipo == Perfil.ALUNO) {
            for (Aluno a : alunoRepo.listarTodos()) {
                if (a.getCpf().equals(cpf)) {
                    return true;
                }
            }
            return false;
        }
        for (Instrutor i : instrutorRepo.listarTodos()) {
            if (i.getCpf().equals(cpf)) {
                return true;
            }
        }
        for (Administrativo a : adminRepo.listarTodos()) {
            if (a.getCpf().equals(cpf)) {
                return true;
            }
        }
        for (Recepcionista r : recepcionistaRepo.listarTodos()) {
            if (r.getCpf().equals(cpf)) {
                return true;
            }
        }
        return false;
    }
}
