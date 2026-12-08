package br.com.p2psimulator.model;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/** Resultado e métricas produzidos por uma busca. */
public final class SearchResult {
    private final String resourceId;
    private final String foundAtNodeId;
    private final int messageCount;
    private final Set<String> involvedNodeIds;
    private final List<String> path;

    private SearchResult(String resourceId, String foundAtNodeId, int messageCount,
                         Set<String> involvedNodeIds, List<String> path) {
        this.resourceId = Node.requireIdentifier(resourceId, "id do recurso");
        if (messageCount < 0) {
            throw new IllegalArgumentException("messageCount não pode ser negativo");
        }
        this.foundAtNodeId = foundAtNodeId;
        this.messageCount = messageCount;
        this.involvedNodeIds = Set.copyOf(new LinkedHashSet<>(Objects.requireNonNull(involvedNodeIds)));
        this.path = List.copyOf(Objects.requireNonNull(path));
    }

    public static SearchResult found(String resourceId, String foundAtNodeId, int messageCount,
                                     Set<String> involvedNodeIds, List<String> path) {
        return new SearchResult(resourceId, Node.requireIdentifier(foundAtNodeId, "id do nó encontrado"),
                messageCount, involvedNodeIds, path);
    }

    public static SearchResult notFound(String resourceId, int messageCount,
                                        Set<String> involvedNodeIds, List<String> path) {
        return new SearchResult(resourceId, null, messageCount, involvedNodeIds, path);
    }

    public String getResourceId() { return resourceId; }
    public boolean isFound() { return foundAtNodeId != null; }
    public Optional<String> getFoundAtNodeId() { return Optional.ofNullable(foundAtNodeId); }
    public int getMessageCount() { return messageCount; }
    public Set<String> getInvolvedNodeIds() { return involvedNodeIds; }
    public int getInvolvedNodeCount() { return involvedNodeIds.size(); }
    public List<String> getPath() { return path; }
}
