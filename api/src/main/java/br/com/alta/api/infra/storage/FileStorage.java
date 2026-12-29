package br.com.alta.api.infra.storage;

import java.io.InputStream;

public interface FileStorage {

    void store(String key, InputStream content, long size, String contentType);

    InputStream open(String key);

    void delete(String key);
}
