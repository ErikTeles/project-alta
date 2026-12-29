package br.com.alta.api.infra.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Component
public class LocalFileStorage implements FileStorage {

    private final Path root;

    public LocalFileStorage(
            @Value("${app.storage.occupational-records-dir:./storage/occupational-records}") String directory
    ) {
        this.root = Paths.get(directory).toAbsolutePath().normalize();
    }

    @Override
    public void store(String key, InputStream content, long size, String contentType) {
        Path target = resolve(key);
        Path temporaryFile = null;

        try {
            Files.createDirectories(target.getParent());
            temporaryFile = Files.createTempFile(target.getParent(), "upload-", ".tmp");
            Files.copy(content, temporaryFile, StandardCopyOption.REPLACE_EXISTING);
            move(temporaryFile, target);
        } catch (IOException e) {
            deleteQuietly(temporaryFile);
            throw new IllegalStateException("Não foi possível armazenar o arquivo.", e);
        }
    }

    @Override
    public InputStream open(String key) {
        try {
            return Files.newInputStream(resolve(key));
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível abrir o arquivo.", e);
        }
    }

    @Override
    public void delete(String key) {
        try {
            Files.deleteIfExists(resolve(key));
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível excluir o arquivo.", e);
        }
    }

    private void move(Path source, Path target) throws IOException {
        try {
            Files.move(source, target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private Path resolve(String key) {
        if (key == null || key.isBlank()) {
            throw new IllegalArgumentException("Chave de arquivo inválida.");
        }

        Path resolved = root.resolve(key).normalize();
        if (!resolved.startsWith(root)) {
            throw new IllegalArgumentException("Chave de arquivo inválida.");
        }
        return resolved;
    }

    private void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Limpeza de arquivo temporário: falha não deve mascarar o erro original.
        }
    }
}
