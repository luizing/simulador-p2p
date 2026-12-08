package br.com.p2psimulator.comparison;

import java.nio.file.Path;
import java.util.Objects;

/** Parâmetros de um experimento comparativo entre algoritmos. */
public record ComparisonScenario(Path configurationPath, String originNodeId, String resourceId,
                                 int ttl, int randomWalkTrials, long seed) {
    public ComparisonScenario {
        Objects.requireNonNull(configurationPath, "configurationPath não pode ser nulo");
        if (originNodeId == null || originNodeId.isBlank()) throw new IllegalArgumentException("originNodeId é obrigatório");
        if (resourceId == null || resourceId.isBlank()) throw new IllegalArgumentException("resourceId é obrigatório");
        if (ttl < 0) throw new IllegalArgumentException("ttl não pode ser negativo");
        if (randomWalkTrials <= 0) throw new IllegalArgumentException("randomWalkTrials deve ser maior que zero");
    }
}
