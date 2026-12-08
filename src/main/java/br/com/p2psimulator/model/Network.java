package br.com.p2psimulator.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/** Representação imutável de uma rede P2P não direcionada. */
public final class Network {
    private final Map<String, Node> nodes;
    private final Map<String, Set<String>> neighbors;

    public Network(Map<String, Node> nodes, Map<String, Set<String>> neighbors) {
        Objects.requireNonNull(nodes, "nodes não pode ser nulo");
        Objects.requireNonNull(neighbors, "neighbors não pode ser nulo");

        Map<String, Node> copiedNodes = new LinkedHashMap<>();
        for (Map.Entry<String, Node> entry : nodes.entrySet()) {
            String nodeId = Node.requireIdentifier(entry.getKey(), "id do nó");
            Node node = Objects.requireNonNull(entry.getValue(), "nó não pode ser nulo");
            if (!nodeId.equals(node.getId())) {
                throw new IllegalArgumentException("a chave do nó deve coincidir com seu identificador: " + nodeId);
            }
            copiedNodes.put(nodeId, node);
        }

        Map<String, Set<String>> copiedNeighbors = new LinkedHashMap<>();
        for (String nodeId : copiedNodes.keySet()) {
            Set<String> nodeNeighbors = neighbors.getOrDefault(nodeId, Set.of());
            LinkedHashSet<String> copiedSet = new LinkedHashSet<>();
            for (String neighborId : nodeNeighbors) {
                if (!copiedNodes.containsKey(neighborId)) {
                    throw new IllegalArgumentException("vizinho inexistente: " + neighborId);
                }
                copiedSet.add(neighborId);
            }
            copiedNeighbors.put(nodeId, Collections.unmodifiableSet(copiedSet));
        }

        for (String declaredNode : neighbors.keySet()) {
            if (!copiedNodes.containsKey(declaredNode)) {
                throw new IllegalArgumentException("vizinhança declarada para nó inexistente: " + declaredNode);
            }
        }

        this.nodes = Collections.unmodifiableMap(copiedNodes);
        this.neighbors = Collections.unmodifiableMap(copiedNeighbors);
    }

    public Map<String, Node> getNodes() {
        return nodes;
    }

    public Node getNode(String nodeId) {
        Node node = nodes.get(nodeId);
        if (node == null) {
            throw new IllegalArgumentException("nó inexistente: " + nodeId);
        }
        return node;
    }

    public Set<String> getNeighbors(String nodeId) {
        getNode(nodeId);
        return neighbors.get(nodeId);
    }

    public boolean containsNode(String nodeId) {
        return nodes.containsKey(nodeId);
    }
}
