package repository;

import model.Administrativo;
import model.Plano;
import model.StatusPlano;
import model.TipoPlano;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

public class PlanoArquivo extends PlanoRepository{
    private final Path arquivo;

    public PlanoArquivo(String caminho) {
        this.arquivo = Paths.get(caminho);
        carregar();
    }

    private void carregar() {
        if (!Files.exists(arquivo)) {
            return;}

        try {
            int numeroLinha = 0;
            int ignoradas = 0;
            for (String linha : Files.readAllLines(arquivo)) {
                numeroLinha++;
                if (linha.isBlank()) {
                    continue;
                }
                try {
                    super.salvar(paraPlano(linha));
                } catch (RuntimeException e) {
                    ignoradas++;
                    LinhaInvalida.avisar(arquivo, numeroLinha, e);
                }
            }
            if (ignoradas > 0) {
                LinhaInvalida.guardarCopia(arquivo);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao ler " + arquivo, e);
        }}
    @Override
    public void salvar(Plano plano) {
        super.salvar(plano);
        gravar();
    }

    @Override
    public void remover(Integer id) {
        super.remover(id);
        gravar();
    }

    private void gravar() {
        List<String> linhas = listarTodos().stream().map(this::paraLinha).toList();

        try {
            Files.write(arquivo, linhas);

        } catch (IOException e) {
            throw new UncheckedIOException("Erro ao gravar " + arquivo, e);
        }
    }

    // formato: id;nome;valor;tipo;status
    private String paraLinha(Plano p) {

        return String.join(";",
                String.valueOf(p.getId()),
                p.getNome(),
                String.valueOf(p.getValor()),
                p.getTipo().name(),
                p.getStatus().name()
        );
    }

    private Plano paraPlano(String linha) {

        String[] p = linha.split(";", -1);

        // aceita o formato antigo (4, sem status) e o novo (5)
        if (p.length != 4 && p.length != 5) {
            throw new IllegalArgumentException("Linha inválida no arquivo: " + linha);
        }

        StatusPlano status = StatusPlano.ATIVO;
        if (p.length == 5) {
            status = StatusPlano.valueOf(p[4]);
        }

        return new Plano(Integer.parseInt(p[0]), p[1], Double.parseDouble(p[2]), TipoPlano.valueOf(p[3]), status);
    }
}
