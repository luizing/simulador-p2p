package br.com.p2psimulator.search;

import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/** Busca que encaminha a consulta para um único vizinho escolhido aleatoriamente. */
public final class RandomWalkSearch implements SearchStrategy {
    private final Random random;

    /** Cria uma busca com fonte de aleatoriedade não determinística. */
    public RandomWalkSearch() {
        this(new Random());
    }

    /** Cria uma busca com fonte aleatória definida pelo chamador, por exemplo, com uma semente fixa. */
    public RandomWalkSearch(Random random) {
        this.random = Objects.requireNonNull(random, "random não pode ser nulo");
    }

    @Override
    public SearchResult search(Network network, SearchRequest request) {
        SearchExecution execution = new SearchExecution(network, request);
        SearchMessage message = execution.start();

        while (true) {
            if (execution.currentNodeHasResource(message)) {
                return execution.foundAt(message.getCurrentNodeId());
            }
            if (!message.canBeForwarded()) {
                return execution.notFound();
            }

            List<String> neighbors = new ArrayList<>(network.getNeighbors(message.getCurrentNodeId()));
            if (neighbors.isEmpty()) {
                return execution.notFound();
            }
            String destination = neighbors.get(random.nextInt(neighbors.size()));
            message = execution.forward(message, destination);
        }
    }
}
