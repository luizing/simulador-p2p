package br.com.p2psimulator.search;

import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

/** Contrato comum para os algoritmos de busca da rede P2P. */
@FunctionalInterface
public interface SearchStrategy {
    SearchResult search(Network network, SearchRequest request);
}
