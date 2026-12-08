package br.com.p2psimulator.search;

import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.Node;
import br.com.p2psimulator.model.SearchResult;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Cache de localizações de recursos conhecido por cada nó da rede. */
public final class ResourceLocationCache {
    private final Network network;
    private final Map<String, Map<String, String>> locationsByNode = new LinkedHashMap<>();

    public ResourceLocationCache(Network network) {
        this.network = Objects.requireNonNull(network, "network não pode ser nula");
        for (Node node : network.getNodes().values()) {
            Map<String, String> locations = new LinkedHashMap<>();
            for (String resourceId : node.getResources()) {
                locations.put(resourceId, node.getId());
            }
            locationsByNode.put(node.getId(), locations);
        }
    }

    public Optional<String> findLocation(String nodeId, String resourceId) {
        requireNode(nodeId);
        return Optional.ofNullable(locationsByNode.get(nodeId).get(resourceId));
    }

    public void recordLocation(String nodeId, String resourceId, String resourceNodeId) {
        requireNode(nodeId);
        requireNode(resourceNodeId);
        if (resourceId == null || resourceId.isBlank()) {
            throw new IllegalArgumentException("resourceId não pode ser vazio");
        }
        locationsByNode.get(nodeId).put(resourceId, resourceNodeId);
    }

    /** Registra uma descoberta para todos os nós que participaram daquela busca. */
    public void learnFrom(SearchResult result) {
        Objects.requireNonNull(result, "result não pode ser nulo");
        if (!result.isFound()) {
            return;
        }
        String resourceNodeId = result.getFoundAtNodeId().orElseThrow();
        for (String nodeId : result.getInvolvedNodeIds()) {
            recordLocation(nodeId, result.getResourceId(), resourceNodeId);
        }
    }

    private void requireNode(String nodeId) {
        if (!network.containsNode(nodeId)) {
            throw new IllegalArgumentException("nó inexistente: " + nodeId);
        }
    }
}
