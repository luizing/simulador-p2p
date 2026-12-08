package br.com.p2psimulator.application;

import br.com.p2psimulator.config.NetworkConfigurationReader;
import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchAlgorithm;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;
import br.com.p2psimulator.search.FloodingSearch;
import br.com.p2psimulator.search.InformedFloodingSearch;
import br.com.p2psimulator.search.InformedRandomWalkSearch;
import br.com.p2psimulator.search.RandomWalkSearch;
import br.com.p2psimulator.search.ResourceLocationCache;
import br.com.p2psimulator.search.SearchStrategy;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Random;

/** Serviço que carrega a rede e executa uma única busca. */
public final class SearchRunner {
    public SearchResult execute(Path configurationPath, String nodeId, String resourceId, int ttl,
                                SearchAlgorithm algorithm, Long seed) throws IOException {
        Network network = new NetworkConfigurationReader().read(configurationPath).getNetwork();
        return execute(network, new SearchRequest(nodeId, resourceId, ttl, algorithm), seed);
    }

    public SearchResult execute(Network network, SearchRequest request, Long seed) {
        Objects.requireNonNull(network, "network não pode ser nula");
        Objects.requireNonNull(request, "request não pode ser nula");
        if (seed != null && request.getAlgorithm() != SearchAlgorithm.RANDOM_WALK
                && request.getAlgorithm() != SearchAlgorithm.INFORMED_RANDOM_WALK) {
            throw new IllegalArgumentException("semente só pode ser usada com RANDOM_WALK ou INFORMED_RANDOM_WALK");
        }
        return createStrategy(request.getAlgorithm(), network, seed).search(network, request);
    }

    private SearchStrategy createStrategy(SearchAlgorithm algorithm, Network network, Long seed) {
        return switch (algorithm) {
            case FLOODING -> new FloodingSearch();
            case RANDOM_WALK -> seed == null ? new RandomWalkSearch() : new RandomWalkSearch(new Random(seed));
            case INFORMED_FLOODING -> new InformedFloodingSearch(new ResourceLocationCache(network));
            case INFORMED_RANDOM_WALK -> seed == null
                    ? new InformedRandomWalkSearch(new ResourceLocationCache(network))
                    : new InformedRandomWalkSearch(new ResourceLocationCache(network), new Random(seed));
        };
    }
}
