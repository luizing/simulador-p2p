package br.com.p2psimulator.search;

import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Estado mutável de uma única simulação. Centraliza as regras de transmissão e
 * as métricas comuns a todos os algoritmos.
 */
public final class SearchExecution {
    private final Network network;
    private final SearchRequest request;
    private final Set<String> involvedNodeIds = new LinkedHashSet<>();
    private final List<String> traversalTrace = new ArrayList<>();
    private int messageCount;

    public SearchExecution(Network network, SearchRequest request) {
        this.network = Objects.requireNonNull(network, "network não pode ser nula");
        this.request = Objects.requireNonNull(request, "request não pode ser nula");
        if (!network.containsNode(request.getOriginNodeId())) {
            throw new IllegalArgumentException("o nó de origem não existe na rede: " + request.getOriginNodeId());
        }
    }

    /** Inicia a busca e registra o nó de origem sem contabilizar uma mensagem. */
    public SearchMessage start() {
        registerNode(request.getOriginNodeId());
        return SearchMessage.initial(request);
    }

    /**
     * Encaminha uma mensagem a um vizinho. Cada chamada bem-sucedida representa
     * exatamente uma mensagem trocada e reduz o TTL em uma unidade.
     */
    public SearchMessage forward(SearchMessage message, String destinationNodeId) {
        Objects.requireNonNull(message, "message não pode ser nula");
        Objects.requireNonNull(destinationNodeId, "destinationNodeId não pode ser nulo");
        if (!network.containsNode(message.getCurrentNodeId())) {
            throw new IllegalArgumentException("a mensagem está em um nó inexistente: " + message.getCurrentNodeId());
        }
        if (!network.getNeighbors(message.getCurrentNodeId()).contains(destinationNodeId)) {
            throw new IllegalArgumentException("o destino " + destinationNodeId + " não é vizinho de "
                    + message.getCurrentNodeId());
        }

        SearchMessage forwarded = message.forwardedTo(destinationNodeId);
        messageCount++;
        registerNode(message.getCurrentNodeId());
        registerNode(destinationNodeId);
        return forwarded;
    }

    public boolean currentNodeHasResource(SearchMessage message) {
        Objects.requireNonNull(message, "message não pode ser nula");
        return network.getNode(message.getCurrentNodeId()).hasResource(request.getResourceId());
    }

    public SearchResult foundAt(String nodeId) {
        if (!network.containsNode(nodeId)) {
            throw new IllegalArgumentException("nó inexistente: " + nodeId);
        }
        registerNode(nodeId);
        return SearchResult.found(request.getResourceId(), nodeId, messageCount, involvedNodeIds, traversalTrace);
    }

    /** Finaliza a busca a partir de uma localização conhecida no cache do nó atual. */
    public SearchResult foundAtKnownLocation(String resourceNodeId) {
        if (!network.containsNode(resourceNodeId)) {
            throw new IllegalArgumentException("nó inexistente: " + resourceNodeId);
        }
        return SearchResult.found(request.getResourceId(), resourceNodeId, messageCount, involvedNodeIds, traversalTrace);
    }

    public SearchResult notFound() {
        return SearchResult.notFound(request.getResourceId(), messageCount, involvedNodeIds, traversalTrace);
    }

    public int getMessageCount() {
        return messageCount;
    }

    public Set<String> getInvolvedNodeIds() {
        return Set.copyOf(involvedNodeIds);
    }

    private void registerNode(String nodeId) {
        involvedNodeIds.add(nodeId);
        traversalTrace.add(nodeId);
    }
}
