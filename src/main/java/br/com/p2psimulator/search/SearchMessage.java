package br.com.p2psimulator.search;

import br.com.p2psimulator.model.SearchRequest;

import java.util.Objects;

/** Consulta em trânsito entre nós da rede. O TTL indica os saltos ainda permitidos. */
public final class SearchMessage {
    private final String originNodeId;
    private final String currentNodeId;
    private final String resourceId;
    private final int remainingTtl;

    private SearchMessage(String originNodeId, String currentNodeId, String resourceId, int remainingTtl) {
        this.originNodeId = Objects.requireNonNull(originNodeId, "originNodeId não pode ser nulo");
        this.currentNodeId = Objects.requireNonNull(currentNodeId, "currentNodeId não pode ser nulo");
        this.resourceId = Objects.requireNonNull(resourceId, "resourceId não pode ser nulo");
        if (remainingTtl < 0) {
            throw new IllegalArgumentException("remainingTtl não pode ser negativo");
        }
        this.remainingTtl = remainingTtl;
    }

    public static SearchMessage initial(SearchRequest request) {
        Objects.requireNonNull(request, "request não pode ser nulo");
        return new SearchMessage(request.getOriginNodeId(), request.getOriginNodeId(),
                request.getResourceId(), request.getTtl());
    }

    SearchMessage forwardedTo(String destinationNodeId) {
        if (remainingTtl == 0) {
            throw new IllegalStateException("não é possível encaminhar uma mensagem com TTL zero");
        }
        return new SearchMessage(originNodeId, destinationNodeId, resourceId, remainingTtl - 1);
    }

    public String getOriginNodeId() {
        return originNodeId;
    }

    public String getCurrentNodeId() {
        return currentNodeId;
    }

    public String getResourceId() {
        return resourceId;
    }

    public int getRemainingTtl() {
        return remainingTtl;
    }

    public boolean canBeForwarded() {
        return remainingTtl > 0;
    }
}
