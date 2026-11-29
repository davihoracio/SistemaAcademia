package ui;

import controller.*;
import exception.AcessoNegadoException;
import exception.RegraNegocioException;
import model.Permissao;
import model.Usuario;

// Só cuida do login e da escolha da área. Cada área tem o seu menu (MenuPessoas,
// MenuFinanceiro, MenuTreinoAula), todos filhos de MenuBase.
public class MenuPrincipal {
    private final UsuarioController usuarioCtrl;
    private final Entrada in = new Entrada(); // um Scanner só para o programa inteiro
    private final MenuPessoas menuPessoas;
    private final MenuFinanceiro menuFinanceiro;
    private final MenuTreinoAula menuTreinoAula;

    private Usuario logado;

    public MenuPrincipal(UsuarioController usuarioCtrl, FinanceiroController financeiroCtrl,
                         AulaColetivaController aulaCtrl, EquipamentoController equipamentoCtrl,
                         TreinoController treinoCtrl) {
        this.usuarioCtrl = usuarioCtrl;
        this.menuPessoas = new MenuPessoas(in, usuarioCtrl);
        this.menuFinanceiro = new MenuFinanceiro(in, financeiroCtrl);
        this.menuTreinoAula = new MenuTreinoAula(in, aulaCtrl, equipamentoCtrl, treinoCtrl);
    }

    public void iniciar() {
        while (true) {
            logado = fazerLogin();
            if (logado == null) {
                System.out.println("Sistema encerrado.");
                return;
            }
            System.out.println("\nBem-vindo(a), " + logado.getPessoa().getNome() + " (" + logado.getPerfil() + ")");
            menuDeAreas();
        }
    }

    private Usuario fazerLogin() {
        while (true) {
            System.out.println("\n=== GERENCIADOR DE ACADEMIA - LOGIN ===");
            System.out.println("(digite 'sair' no login para encerrar)");
            String login = in.lerTexto("Login");
            if (login.equalsIgnoreCase("sair")) {
                return null;
            }
            String senha = in.lerTexto("Senha");
            try {
                Usuario u = usuarioCtrl.login(login, senha);
                if (u != null) {
                    return u;
                }
                if (usuarioCtrl.estaBloqueado(login)) {
                    System.out.println("Usuário bloqueado por 3 tentativas erradas. Procure um administrativo.");
                } else if (usuarioCtrl.tentativasRestantes(login) < 3) {
                    System.out.println("Login ou senha incorretos. Tentativas restantes: "
                            + usuarioCtrl.tentativasRestantes(login));
                } else {
                    System.out.println("Login ou senha incorretos.");
                }
            } catch (AcessoNegadoException e) {
                System.out.println(e.getMessage());
            }
        }
    }

    private void menuDeAreas() {
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n===== MENU PRINCIPAL (" + logado.getPerfil() + ") =====");
            if (podePessoas()) {
                System.out.println("  1 - Pessoas e usuários");
            }
            if (podeFinanceiro()) {
                if (logado.temPermissao(Permissao.GERENCIAR_MATRICULAS)) {
                    System.out.println("  2 - Financeiro (planos, matrículas e pagamentos)");
                } else {
                    System.out.println("  2 - Minha matrícula");
                }
            }
            System.out.println("  3 - Aulas, equipamentos e treinos");
            System.out.println("  4 - Alterar minha senha");
            System.out.println("  0 - Sair (logout)");

            int op = in.lerInt("Opção");
            if (op == 0) {
                continuar = false;
            } else {
                try {
                    abrirArea(op);
                } catch (AcessoNegadoException e) {
                    System.out.println("ACESSO NEGADO: " + e.getMessage());
                } catch (RegraNegocioException e) {
                    System.out.println("Erro: " + e.getMessage());
                } catch (RuntimeException e) {
                    System.out.println("Erro inesperado: " + e.getMessage());
                }
            }
        }
        System.out.println("Sessão encerrada.");
        logado = null;
    }

    private void abrirArea(int op) {
        if (op == 1) {
            if (!podePessoas()) {
                throw new AcessoNegadoException("O perfil " + logado.getPerfil() + " não tem acesso à área Pessoas e usuários.");
            }
            menuPessoas.abrir(logado);
        } else if (op == 2) {
            if (!podeFinanceiro()) {
                throw new AcessoNegadoException("O perfil " + logado.getPerfil() + " não tem acesso à área Financeiro.");
            }
            menuFinanceiro.abrir(logado);
        } else if (op == 3) {
            menuTreinoAula.abrir(logado);
        } else if (op == 4) {
            String atual = in.lerTexto("Senha atual");
            String nova = in.lerTexto("Nova senha");
            System.out.println(usuarioCtrl.alterarSenha(logado, atual, nova));
        } else {
            System.out.println("Opção inválida.");
        }
    }

    private boolean podePessoas() {
        return logado.temPermissao(Permissao.GERENCIAR_PESSOAS)
                || logado.temPermissao(Permissao.CADASTRAR_ALUNOS);
    }

    private boolean podeFinanceiro() {
        return logado.temPermissao(Permissao.GERENCIAR_PLANOS)
                || logado.temPermissao(Permissao.GERENCIAR_MATRICULAS)
                || logado.temPermissao(Permissao.REGISTRAR_PAGAMENTOS)
                || logado.temPermissao(Permissao.VER_RELATORIOS)
                || logado.temPermissao(Permissao.SOLICITAR_MATRICULA);
    }
}
