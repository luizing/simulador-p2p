package br.com.p2psimulator.search;

import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/** Passeio aleatório que consulta o cache local antes de escolher o próximo vizinho. */
public final class InformedRandomWalkSearch implements SearchStrategy {
    private final ResourceLocationCache cache;
    private final Random random;

    public InformedRandomWalkSearch(ResourceLocationCache cache) {
        this(cache, new Random());
    }

    public InformedRandomWalkSearch(ResourceLocationCache cache, Random random) {
        this.cache = Objects.requireNonNull(cache, "cache não pode ser nulo");
        this.random = Objects.requireNonNull(random, "random não pode ser nulo");
    }

    @Override
    public SearchResult search(Network network, SearchRequest request) {
        SearchExecution execution = new SearchExecution(network, request);
        SearchMessage message = execution.start();

        while (true) {
            String currentNodeId = message.getCurrentNodeId();
            if (execution.currentNodeHasResource(message)) {
                return finish(execution.foundAt(currentNodeId));
            }
            Optional<String> cachedLocation = cache.findLocation(currentNodeId, request.getResourceId());
            if (cachedLocation.isPresent()) {
                return finish(execution.foundAtKnownLocation(cachedLocation.get()));
            }
            if (!message.canBeForwarded()) {
                return execution.notFound();
            }

            List<String> neighbors = new ArrayList<>(network.getNeighbors(currentNodeId));
            if (neighbors.isEmpty()) {
                return execution.notFound();
            }
            message = execution.forward(message, neighbors.get(random.nextInt(neighbors.size())));
        }
    }

    private SearchResult finish(SearchResult result) {
        cache.learnFrom(result);
        return result;
    }
}
