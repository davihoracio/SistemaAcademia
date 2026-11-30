package repository;

import model.Recepcionista;
import model.Turno;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

public class RecepcionistaArquivo extends RecepcionistaRepository {
    private final Path arquivo;

    public RecepcionistaArquivo(String caminho) {
        this.arquivo = Paths.get(caminho);
        carregar();
    }

    private void carregar() {
        if (!Files.exists(arquivo)) {
            return;
        }

        try {
            int numeroLinha = 0;
            int ignoradas = 0;
            for (String linha : Files.readAllLines(arquivo)) {
                numeroLinha++;
                if (linha.isBlank()) {
                    continue;
                }
                try {
                    super.salvar(paraRecepcionista(linha));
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
        }
    }

    @Override
    public void salvar(Recepcionista recepcionista) {
        super.salvar(recepcionista);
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

    // formato: id;nome;cpf;dataNascimento;telefone;salarioBase;dataAdmissao;turno;metaMatriculas;matriculasRealizadas
    private String paraLinha(Recepcionista r) {

        return String.join(";",
                String.valueOf(r.getId()),
                r.getNome(),
                r.getCpf(),
                r.getDataNascimento().toString(),
                r.getTelefone(),
                String.valueOf(r.getSalarioBase()),
                r.getDataAdmissao().toString(),
                r.getTurno().name(),
                String.valueOf(r.getMetaMatriculas()),
                String.valueOf(r.getMatriculasRealizadas())
        );
    }

    private Recepcionista paraRecepcionista(String linha) {

        String[] p = linha.split(";", -1);

        if (p.length != 10) {
            throw new IllegalArgumentException("Linha inválida no arquivo: " + linha);
        }

        return new Recepcionista(Integer.parseInt(p[0]), p[1], p[2], LocalDate.parse(p[3]), p[4],
                Double.parseDouble(p[5]), LocalDate.parse(p[6]),
                Turno.valueOf(p[7]), Integer.parseInt(p[8]), Integer.parseInt(p[9]));
    }
}
