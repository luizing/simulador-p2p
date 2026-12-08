package br.com.p2psimulator.search;

import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

/** Busca por inundação que consulta o cache local antes de propagar a requisição. */
public final class InformedFloodingSearch implements SearchStrategy {
    private final ResourceLocationCache cache;

    public InformedFloodingSearch(ResourceLocationCache cache) {
        this.cache = Objects.requireNonNull(cache, "cache não pode ser nulo");
    }

    @Override
    public SearchResult search(Network network, SearchRequest request) {
        SearchExecution execution = new SearchExecution(network, request);
        Queue<Transmission> pending = new ArrayDeque<>();
        pending.add(new Transmission(execution.start(), null));
        Set<String> processedNodes = new HashSet<>();

        while (!pending.isEmpty()) {
            Transmission transmission = pending.remove();
            SearchMessage message = transmission.message();
            String currentNodeId = message.getCurrentNodeId();
            if (!processedNodes.add(currentNodeId)) {
                continue;
            }

            if (execution.currentNodeHasResource(message)) {
                return finish(execution.foundAt(currentNodeId));
            }
            Optional<String> cachedLocation = cache.findLocation(currentNodeId, request.getResourceId());
            if (cachedLocation.isPresent()) {
                return finish(execution.foundAtKnownLocation(cachedLocation.get()));
            }
            if (!message.canBeForwarded()) {
                continue;
            }
            for (String neighborId : network.getNeighbors(currentNodeId)) {
                if (!neighborId.equals(transmission.previousNodeId())) {
                    pending.add(new Transmission(execution.forward(message, neighborId), currentNodeId));
                }
            }
        }
        return execution.notFound();
    }

    private SearchResult finish(SearchResult result) {
        cache.learnFrom(result);
        return result;
    }

    private record Transmission(SearchMessage message, String previousNodeId) {
    }
}
