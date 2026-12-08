package br.com.p2psimulator.model;

import java.util.Objects;

/** Parâmetros de uma execução de busca. */
public final class SearchRequest {
    private final String originNodeId;
    private final String resourceId;
    private final int ttl;
    private final SearchAlgorithm algorithm;

    public SearchRequest(String originNodeId, String resourceId, int ttl, SearchAlgorithm algorithm) {
        this.originNodeId = Node.requireIdentifier(originNodeId, "id do nó de origem");
        this.resourceId = Node.requireIdentifier(resourceId, "id do recurso");
        if (ttl < 0) {
            throw new IllegalArgumentException("ttl não pode ser negativo");
        }
        this.ttl = ttl;
        this.algorithm = Objects.requireNonNull(algorithm, "algorithm não pode ser nulo");
    }

    public String getOriginNodeId() { return originNodeId; }
    public String getResourceId() { return resourceId; }
    public int getTtl() { return ttl; }
    public SearchAlgorithm getAlgorithm() { return algorithm; }
}
