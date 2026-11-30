package ch.teko.vibe.repository;

import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/**
 * Reads JSON files bundled on the classpath into typed objects.
 */
final class JsonResource {

    private JsonResource() {
    }

    static <T> T read(String path, Class<T> type) {
        try (InputStream in = JsonResource.class.getResourceAsStream(path);
             Jsonb jsonb = JsonbBuilder.create()) {
            if (in == null) {
                throw new IllegalStateException("Missing classpath resource: " + path);
            }
            return jsonb.fromJson(in, type);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to read " + path, e);
        }
    }
}
