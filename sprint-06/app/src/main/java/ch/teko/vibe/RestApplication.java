package ch.teko.vibe;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;

/**
 * Activates JAX-RS and mounts all resources below /vibe-1.0.0/rest.
 */
@ApplicationPath("/rest")
public class RestApplication extends Application {
}
