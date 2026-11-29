package ui;

import exception.AcessoNegadoException;
import exception.RegraNegocioException;
import model.Perfil;
import model.Permissao;
import model.Usuario;

// Base de todos os menus por área: o loop, o try/catch e a checagem de permissão ficam aqui.
// Cada menu filho só diz o título, quais opções mostra e o que cada uma faz.
public abstract class MenuBase {
    protected final Entrada in;
    protected Usuario logado;
    private String secaoPendente;

    protected MenuBase(Entrada in) {
        this.in = in;
    }

    protected abstract String titulo();

    protected abstract void mostrarOpcoes();

    protected abstract void executar(int opcao);

    public void abrir(Usuario usuario) {
        this.logado = usuario;
        boolean continuar = true;
        while (continuar) {
            System.out.println("\n===== " + titulo() + " =====");
            secaoPendente = null;
            mostrarOpcoes();
            System.out.println("  0 - Voltar");
            int op = in.lerInt("Opção");
            if (op == 0) {
                continuar = false;
            } else {
                // nenhuma exceção pode fechar o programa
                try {
                    executar(op);
                } catch (AcessoNegadoException e) {
                    System.out.println("ACESSO NEGADO: " + e.getMessage());
                } catch (RegraNegocioException e) {
                    System.out.println("Erro: " + e.getMessage());
                } catch (RuntimeException e) {
                    System.out.println("Erro inesperado: " + e.getMessage());
                }
                in.pausar();
            }
        }
    }

    // título de um grupo de opções. Só aparece se o perfil enxergar alguma opção do grupo
    protected void secao(String nome) {
        secaoPendente = nome;
    }

    // só mostra a opção se o perfil tiver a permissão
    protected void item(int numero, String texto, Permissao permissao) {
        if (logado.temPermissao(permissao)) {
            if (secaoPendente != null) {
                System.out.println(" [" + secaoPendente + "]");
                secaoPendente = null;
            }
            System.out.println("  " + numero + " - " + texto);
        }
    }

    protected String reais(double valor) {
        return "R$ " + String.format("%.2f", valor);
    }

    // lança AcessoNegadoException se o perfil não puder
    protected void exigir(Permissao permissao) {
        logado.verificarPermissao(permissao);
    }

    // aluno logado usa o próprio id; os outros perfis informam
    protected int idDoAluno() {
        if (logado.getPerfil() == Perfil.ALUNO) {
            return logado.getPessoa().getId();
        }
        return in.lerInt("ID do aluno");
    }

    protected int idDoInstrutor() {
        if (logado.getPerfil() == Perfil.INSTRUTOR) {
            return logado.getPessoa().getId();
        }
        return in.lerInt("ID do instrutor");
    }
}