package repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

// linha que não dá pra converter é pulada com aviso, em vez de impedir o sistema de abrir.
// Como a próxima gravação reescreve o arquivo sem ela, antes guarda uma cópia do original em .bak
public class LinhaInvalida {

    public static void avisar(Path arquivo, int numeroLinha, RuntimeException erro) {
        System.out.println("Aviso: linha " + numeroLinha + " de " + arquivo + " ignorada (" + erro.getMessage() + ").");
    }

    public static void guardarCopia(Path arquivo) {
        Path copia = Paths.get(arquivo + ".bak");
        try {
            Files.copy(arquivo, copia, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("Uma cópia do arquivo original foi salva em " + copia + ".");
        } catch (IOException e) {
            System.out.println("Não foi possível salvar a cópia de " + arquivo + ": " + e.getMessage());
        }
    }
}
