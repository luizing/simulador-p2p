package br.com.p2psimulator.search;

import br.com.p2psimulator.config.NetworkConfigurationReader;
import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchAlgorithm;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.nio.file.Path;
import java.util.Random;

/** Teste executável do aprendizado de cache e das buscas informadas. */
public final class InformedSearchTest {
    private InformedSearchTest() {
    }

    public static void main(String[] args) throws Exception {
        Network network = new NetworkConfigurationReader()
                .read(Path.of("examples/rede-valida.json"))
                .getNetwork();
        ResourceLocationCache cache = new ResourceLocationCache(network);
        InformedFloodingSearch flooding = new InformedFloodingSearch(cache);

        SearchResult firstSearch = flooding.search(network,
                new SearchRequest("N1", "R4", 2, SearchAlgorithm.INFORMED_FLOODING));
        assertTrue(firstSearch.isFound(), "a primeira busca deve localizar R4");
        assertEquals(2, firstSearch.getMessageCount(), "mensagens da primeira busca");

        SearchResult cachedSearch = flooding.search(network,
                new SearchRequest("N1", "R4", 0, SearchAlgorithm.INFORMED_FLOODING));
        assertTrue(cachedSearch.isFound(), "o cache deve localizar R4");
        assertEquals("N3", cachedSearch.getFoundAtNodeId().orElseThrow(), "localização em cache");
        assertEquals(0, cachedSearch.getMessageCount(), "a consulta em cache não envia mensagens");

        InformedRandomWalkSearch randomWalk = new InformedRandomWalkSearch(cache, new Random(7));
        SearchResult randomCachedSearch = randomWalk.search(network,
                new SearchRequest("N1", "R4", 0, SearchAlgorithm.INFORMED_RANDOM_WALK));
        assertTrue(randomCachedSearch.isFound(), "o passeio informado deve consultar o cache");
        assertEquals(0, randomCachedSearch.getMessageCount(), "o cache evita o passeio");
        System.out.println("InformedSearchTest: OK");
    }

    private static void assertTrue(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }

    private static void assertEquals(Object expected, Object actual, String description) {
        if (!expected.equals(actual)) {
            throw new AssertionError(description + ": esperado " + expected + ", recebido " + actual);
        }
    }
}
