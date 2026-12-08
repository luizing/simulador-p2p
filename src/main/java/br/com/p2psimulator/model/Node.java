package br.com.p2psimulator.model;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/** Nó da rede e os recursos que ele mantém localmente. */
public final class Node {
    private final String id;
    private final Set<String> resources;

    public Node(String id, Set<String> resources) {
        this.id = requireIdentifier(id, "id do nó");
        Objects.requireNonNull(resources, "resources não pode ser nulo");

        LinkedHashSet<String> copiedResources = new LinkedHashSet<>();
        for (String resource : resources) {
            copiedResources.add(requireIdentifier(resource, "id do recurso"));
        }
        this.resources = Set.copyOf(copiedResources);
    }

    public String getId() {
        return id;
    }

    public Set<String> getResources() {
        return resources;
    }

    public boolean hasResource(String resourceId) {
        return resources.contains(resourceId);
    }

    static String requireIdentifier(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " não pode ser vazio");
        }
        return value;
    }
}
