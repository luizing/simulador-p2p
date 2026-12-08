package br.com.p2psimulator.search;

import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Queue;
import java.util.Set;

/** Busca por inundação (flooding) com supressão de consultas já processadas. */
public final class FloodingSearch implements SearchStrategy {
    @Override
    public SearchResult search(Network network, SearchRequest request) {
        SearchExecution execution = new SearchExecution(network, request);
        SearchMessage initialMessage = execution.start();

        Queue<Transmission> pending = new ArrayDeque<>();
        pending.add(new Transmission(initialMessage, null));
        Set<String> processedNodes = new HashSet<>();

        while (!pending.isEmpty()) {
            Transmission transmission = pending.remove();
            SearchMessage message = transmission.message();
            String currentNodeId = message.getCurrentNodeId();

            // Uma mensagem duplicada chegou ao nó; ela é contabilizada, mas não é retransmitida.
            if (!processedNodes.add(currentNodeId)) {
                continue;
            }
            if (execution.currentNodeHasResource(message)) {
                return execution.foundAt(currentNodeId);
            }
            if (!message.canBeForwarded()) {
                continue;
            }

            for (String neighborId : network.getNeighbors(currentNodeId)) {
                // A consulta recebida não volta imediatamente ao nó que a encaminhou.
                if (!neighborId.equals(transmission.previousNodeId())) {
                    SearchMessage forwarded = execution.forward(message, neighborId);
                    pending.add(new Transmission(forwarded, currentNodeId));
                }
            }
        }
        return execution.notFound();
    }

    private record Transmission(SearchMessage message, String previousNodeId) {
    }
}
