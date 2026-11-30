# Sistema de Gerenciamento de Academia

Atividade Unidade 03 — Linguagem de Programação II — Prof. Jerffeson Gomes Dutra

Aplicação para gerenciamento de uma academia: pessoas (alunos e funcionários), planos, matrículas, pagamentos, aulas coletivas, equipamentos, treinos e avaliações físicas, com login por perfil e dados salvos em arquivo.

## Integrantes

| Nome completo | Matrícula |
|---|---|
| Davi Horacio de Souza | 20250059934 |
| José Ricardo Pereira Leiros Cunha | 20250029407 |
| Laíse Medeiros Bernardo | 20240036355 |
| Luiz Henrique Freire de França | 20250032190 |

Repositório: https://github.com/luizfranca52-hub/SistemaAcademia

## Como rodar

Requisitos: **Java 17 ou mais novo** (o código usa `Stream.toList()`). O `-encoding UTF-8` garante que os acentos saiam certos mesmo no Java 17 do Windows, que não usa UTF-8 por padrão.

```
git clone https://github.com/luizfranca52-hub/SistemaAcademia.git
cd SistemaAcademia
javac -encoding UTF-8 -d out $(find src -name "*.java")      # Windows PowerShell: javac -encoding UTF-8 -d out (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp out Main
```

Também é possível abrir a pasta no VS Code e executar `src/Main.java`.

Os dados ficam na pasta `data/`, criada automaticamente na primeira execução (um `.txt` por entidade). Para recomeçar do zero, apague a pasta `data/`. Se um `.txt` tiver uma linha inválida (editada à mão, por exemplo), o sistema avisa, ignora a linha e guarda uma cópia do arquivo original em `.bak`.

### Logins de teste (criados no primeiro uso)

| Perfil | Login | Senha |
|---|---|---|
| Administrativo | `admin` | `admin123` |
| Recepcionista | `recep` | `recep123` |
| Instrutor | `instrutor` | `instrutor123` |
| Aluno | `aluno` | `aluno123` |

Digite `sair` na tela de login para encerrar. Três senhas erradas bloqueiam o usuário; só o administrativo desbloqueia (Pessoas → Desbloquear usuário).

## Arquitetura

```
src/
  Main.java        carrega os arquivos na ordem certa e inicia o menu
  model/           entidades e regras de cada objeto
  repository/      guarda os objetos em memória e salva/carrega os .txt
  controller/      regras que envolvem várias classes
  exception/       exceções próprias
  ui/              menus de terminal
```

Fluxo: `ui` chama `controller`, que usa `repository` e `model`. Os menus de cada área (`MenuPessoas`, `MenuFinanceiro` e `MenuTreinoAula`) herdam de `MenuBase`, que fecha o loop do menu, confere a permissão e captura qualquer exceção para o programa nunca fechar com erro.

### Heranças e polimorfismo

- `Pessoa` → `Aluno`, `Funcionario` → `Instrutor`, `Recepcionista`, `Administrativo`
- `Pagamento` → `PagamentoPix`, `PagamentoCartao`, `PagamentoDinheiro`

Polimorfismo 1 — `Funcionario.calcularSalario()` (abstrato), cada filha calcula do seu jeito:
- `Instrutor`: acima de 20 h semanais, R$ 30,00 por hora extra.
- `Recepcionista`: 15% a mais no turno da noite e R$ 300,00 se bater a meta de matrículas.
- `Administrativo`: salário base × 1,20.

Usado em `UsuarioController.calcularTotalFolha()` e no menu Pessoas → Folha de pagamento (`MenuPessoas.folhaDePagamento()`), que percorre uma lista de `Funcionario` sem saber o tipo de cada um.

Polimorfismo 2 — `Pagamento.calcularValorFinal()` (abstrato):
- `PagamentoPix`: desconto percentual (5%).
- `PagamentoCartao`: crédito acima de 3 parcelas tem 10% de juros.
- `PagamentoDinheiro`: sem desconto nem juros.

Usado em `FinanceiroController.registrarPagamentoPix/Cartao/Dinheiro()`. Cada filha também tem membro próprio (`calcularTroco()`, `calcularValorParcela()`, `getPercentualDesconto()`).

### Classe com estado dinâmico

`Matricula` tem os estados PENDENTE, ATIVA, TRANCADA, VENCIDA e CANCELADA. O status só muda pelos métodos de transição (`confirmarAssinatura`, `trancar`, `reativar`, `cancelar`, `vencer`, `renovar`); não existe `setStatus` público.

## Regras de negócio implementadas

| # | Regra | Classe e método |
|---|---|---|
| 1 | Matrícula nasce PENDENTE e só vira ATIVA com a confirmação da assinatura pela recepção | `Matricula.confirmarAssinatura()`; `FinanceiroController.confirmarAssinatura()` e `solicitarMatricula()` |
| 2 | Só matrícula ATIVA pode ser trancada, por 1 a 30 dias e uma única vez; o trancamento estende o vencimento | `Matricula.trancar()` |
| 3 | Só matrícula TRANCADA pode ser reativada; cancelada nunca volta | `Matricula.reativar()`, `Matricula.cancelar()` |
| 4 | Um aluno só pode ter uma matrícula aberta (PENDENTE, ATIVA ou TRANCADA) | `FinanceiroController.realizarMatricula()` e `solicitarMatricula()` |
| 5 | Plano descontinuado não aceita matrícula nova nem renovação | `Plano.aceitaNovaMatricula()`; `FinanceiroController.descontinuarPlano()`; `Matricula.renovar()` lança `PlanoDescontinuadoException` |
| 6 | Plano com matrícula vinculada não pode ser removido, só descontinuado | `FinanceiroController.removerPlano()` |
| 7 | Pagamento não entra em matrícula cancelada ou pendente; pagar matrícula vencida renova | `FinanceiroController.validarMatriculaParaPagamento()` e `concluirPagamento()` |
| 8 | Cartão: parcelas de 1 até os meses do plano; débito só à vista; crédito acima de 3x tem 10% de juros | `PagamentoCartao` (construtor e `calcularValorFinal()`) |
| 9 | Dinheiro: valor recebido não pode ser menor que o valor a pagar; pix tem 5% de desconto | `PagamentoDinheiro` (construtor); `PagamentoPix.calcularValorFinal()` |
| 10 | Valor de pagamento maior que zero | `Pagamento` (construtor) |
| 11 | Matrículas ATIVAS com a data fim vencida viram VENCIDAS ao abrir o sistema e ao gerar o relatório de inadimplentes | `FinanceiroController.atualizarVencidas()`, chamado em `Main` |
| 12 | Inscrição em aula exige matrícula ativa | `AulaColetivaController.inscreverAlunoNaAula()` lança `MatriculaInativaException` |
| 13 | Aula lotada não aceita inscrição e o aluno não se inscreve duas vezes | `AulaColetiva.inscreverAluno()` lança `AulaLotadaException` |
| 14 | O instrutor não pode ter duas aulas no mesmo dia e horário | `AulaColetivaController.criarAula()` + `AulaColetiva.conflitaCom()`, lança `ConflitoHorarioException` |
| 15 | Aula com alunos inscritos não pode ser removida e as vagas não podem ficar abaixo dos inscritos | `AulaColetivaController.removerAula()` e `alterarVagas()` |
| 16 | Equipamento em manutenção ou inativo não entra em treino | `Equipamento.verificarDisponivel()`; `TreinoController.adicionarExercicioNoTreino()`; `EquipamentoIndisponivelException` |
| 17 | Avaliação física só com intervalo mínimo de 30 dias para a mesma pessoa | `TreinoController.registrarAvaliacao()` |
| 18 | Login bloqueia com 3 senhas erradas; só o administrativo desbloqueia; o último administrativo ativo nunca fica bloqueado, senão ninguém mais conseguiria desbloquear usuários | `Usuario.autenticar()`; `UsuarioController.login()`, `protegerUltimoAdministrativo()` e `desbloquearUsuario()` |
| 19 | CPF único por vínculo (aluno ou funcionário) e login único | `UsuarioController.validarCpfDisponivel()` e `validarLoginDisponivel()` |
| 20 | Aluno menor de 18 anos só cadastra com responsável; funcionário só maior de 18; instrutor exige CREF | `Aluno` (construtor), `Funcionario` (construtor), `Instrutor` (construtor) |
| 21 | Exercício que está em algum treino não pode ser removido | `TreinoController.removerExercicio()` |

Outras validações de dados (todas com exceção): nome obrigatório, CPF com 11 números, senha com ao menos 4 caracteres, valores positivos, vagas ≥ 1, carga horária positiva, ids repetidos recusados.

## Regras que NÃO foram implementadas

- Atestado médico obrigatório na matrícula.
- Multa e juros por atraso de pagamento.
- Plano família com desconto.
- Controle de frequência (catraca).
- Aviso de vencimento por WhatsApp.
- Pessoa com vários papéis (aluno que também é funcionário usa dois cadastros). Hoje é permitido o mesmo CPF em um aluno e em um funcionário (CPF único por vínculo). Um cadastro único com vários papéis seria uma melhoria futura.
- Remoção de usuário confere matrícula ativa, aula ou treino da pessoa: hoje apaga só o login.
- Gravação atômica dos arquivos (escrever em temporário e trocar).

## Funcionalidades

CRUD: usuários e funcionários · alunos · planos · equipamentos · exercícios · treinos · aulas coletivas.

Além do CRUD (mais de 7):
1. Login por perfil, com bloqueio e desbloqueio
2. Matricular aluno (presencial e online) com confirmação de assinatura na recepção
3. Trancar, reativar e cancelar matrícula
4. Verificação automática de matrículas vencidas
5. Pagamento por cartão, dinheiro e pix, com cálculo de juros, desconto e troco
6. Inscrever e cancelar inscrição em aula coletiva
7. Alterar status de equipamento (manutenção, liberação, inativação)
8. Montar treino e adicionar ou remover exercício
9. Registrar avaliação física com histórico (IMC)
10. Relatório de inadimplentes
11. Folha de pagamento
12. Alterar a própria senha
13. Descontinuar e reativar plano

## Cinco situações de risco

**1. Plano sai de venda e alguém tenta apagá-lo**
- Situação: a academia para de vender um plano e o administrativo o remove.
- Problema: as matrículas antigas continuam apontando para o plano. Ao carregar `MatriculaArquivo`, o plano não é encontrado e o sistema não abre.
- Impacto: perda de acesso a todos os dados na próxima execução.
- Mitigação: `FinanceiroController.descontinuarPlano()` tira o plano de venda sem apagar, e `FinanceiroController.removerPlano()` recusa remover plano com matrícula (`buscarPorPlano`).
- Classes: `Plano`, `Matricula`, `MatriculaArquivo`, `FinanceiroController`.

**2. Dois cadastros com o mesmo id**
- Situação: duas pessoas cadastradas com o mesmo id, ou um id digitado à mão que já existe.
- Problema: `RepositoryGeral.salvar()` sobrescreve o registro sem avisar.
- Impacto: um aluno ou funcionário some e os vínculos passam a apontar para a pessoa errada.
- Mitigação: ids automáticos (`UsuarioController.proximoId()`, `proximoIdPlano()` etc.) e `UsuarioController.validarIdDisponivel()` recusa id repetido.
- Classes: `RepositoryGeral`, `UsuarioController`, `FinanceiroController`.

**3. Usuário digita ";" num nome**
- Situação: um nome como "Silva; Maria" é cadastrado.
- Problema: os arquivos usam ";" como separador, então `paraLinha()` junta os campos e a linha volta com colunas a mais.
- Impacto: dados deslocados ou erro ao carregar.
- Mitigação: `Entrada.lerTexto()` recusa texto com ";".
- Classes: `Entrada` e os repositórios de arquivo (`AlunoArquivo`, `PlanoArquivo` etc.).

**4. Arquivo de usuários vaza**
- Situação: alguém abre ou copia `data/usuarios.txt`.
- Problema: se a senha estivesse em texto puro, todas as contas estariam expostas.
- Impacto: acesso indevido com qualquer perfil, inclusive administrativo.
- Mitigação: `Usuario.gerarHash()` grava só o hash SHA-256 e `Usuario.autenticar()` compara hashes.
- Classes: `Usuario`, `UsuarioArquivo`.

**5. Matrícula passa do vencimento e ninguém atualiza**
- Situação: o aluno não renova e continua com a matrícula ATIVA no arquivo.
- Problema: `Matricula.estaAtiva()` olha só o status; o aluno vencido continuaria se inscrevendo em aula.
- Impacto: uso das aulas sem pagar e relatório de inadimplentes incorreto.
- Mitigação: `FinanceiroController.atualizarVencidas()` roda ao abrir o sistema e antes do relatório de inadimplentes; `AulaColetivaController.inscreverAlunoNaAula()` exige matrícula ativa.
- Classes: `Matricula`, `FinanceiroController`, `AulaColetivaController`.

### Outro risco tratado

**Arquivo `.txt` editado à mão ou com linha quebrada**
- Situação: alguém abre `data/alunos.txt` num editor e apaga um campo, ou digita a data em outro formato.
- Problema: os métodos `paraAluno()`, `paraMatricula()` e equivalentes lançam erro ao converter a linha.
- Impacto: sem tratamento, o sistema inteiro deixava de abrir por causa de uma linha.
- Mitigação: o `carregar()` de cada `*Arquivo` captura o erro da linha, mostra um aviso com o número da linha e segue a carga (`LinhaInvalida.avisar()`). Antes da próxima gravação apagar a linha, `LinhaInvalida.guardarCopia()` salva o arquivo original em `.bak`. Registros que dependem da linha ignorada (por exemplo, a matrícula de um aluno que não carregou) também são ignorados com aviso.
- Classes: `LinhaInvalida` e todos os `*Arquivo` do pacote `repository`.

### Riscos conhecidos e não tratados

- **Programa fecha durante a gravação.** `gravar()` reescreve o arquivo inteiro; uma interrupção deixa o arquivo pela metade. Mitigação futura: gravar em arquivo temporário e renomear.
- **Tentativas ilimitadas no último administrativo.** Para o sistema não ficar sem ninguém que desbloqueie usuários, `UsuarioController.protegerUltimoAdministrativo()` não deixa o último administrativo ativo ser bloqueado, então a senha dele pode ser tentada sem limite. Mitigação futura: um tempo de espera entre as tentativas, em vez do bloqueio.

## Diagrama de classes

![Diagrama de classes](docs/diagrama-de-classes.png)

O arquivo fonte, editável no draw.io, está em `docs/diagrama-de-classes.drawio`.
