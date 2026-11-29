package view;

import controller.*;
import model.Usuario;
import java.util.Scanner;

public class MenuPrincipalView {
    private Scanner sc = new Scanner(System.in);
    private UsuarioController usuarioCtrl;
    private FinanceiroController financeiroCtrl;
    private TreinoController treinoCtrl;
    private AulaColetivaController aulaCtrl;
    private EquipamentoController equipCtrl;

    public MenuPrincipalView(UsuarioController usuarioCtrl, FinanceiroController financeiroCtrl, TreinoController treinoCtrl, AulaColetivaController aulaCtrl, EquipamentoController equipCtrl) {
        this.usuarioCtrl = usuarioCtrl;
        this.financeiroCtrl = financeiroCtrl;
        this.treinoCtrl = treinoCtrl;
        this.aulaCtrl = aulaCtrl;
        this.equipCtrl = equipCtrl;
    }

    public void iniciar() {
        while (true) {
            System.out.println("\nSISTEMA DE ACADEMIA!!!");
            System.out.println("1. Entrar (Login)");
            System.out.println("0. Sair");
            System.out.print("Opção: ");
            int opcao = Integer.parseInt(sc.nextLine());

            if (opcao == 0) break;
            if (opcao == 1) realizarLogin();
        }
    }

    private void realizarLogin() {
        System.out.print("Login: ");
        String login = sc.nextLine();

        if (usuarioCtrl.estaBloqueado(login)) {
            System.out.println("Conta bloqueada por excesso de tentativas.");
            return;
        }

        System.out.print("Senha: ");
        String senha = sc.nextLine();

        Usuario logado = usuarioCtrl.login(login, senha);
        if (logado == null) {
            if (usuarioCtrl.estaBloqueado(login)) {
                System.out.println("Senha incorreta. Conta bloqueada!");
            } else {
                System.out.println("Credenciais inválidas. Tentativas restantes: " + usuarioCtrl.tentativasRestantes(login));
            }
            return;
        }

        // Roteamento por Perfil usando o objeto retornado pelo Controller
        switch (logado.getPerfil()) {
            case ADMINISTRATIVO -> new MenuAdminView(sc, logado, usuarioCtrl, financeiroCtrl, equipCtrl).exibir();
            case RECEPCIONISTA -> new MenuRecepcionistaView(sc, logado, usuarioCtrl, financeiroCtrl).exibir();
            case INSTRUTOR -> new MenuInstrutorView(sc, logado, treinoCtrl, aulaCtrl).exibir();
            case ALUNO -> new MenuAlunoView(sc, logado, treinoCtrl, aulaCtrl).exibir();
        }
    }
}