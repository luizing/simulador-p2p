package br.com.p2psimulator.search;

import br.com.p2psimulator.config.NetworkConfigurationReader;
import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchAlgorithm;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.nio.file.Path;

/** Teste executável da busca por inundação. */
public final class FloodingSearchTest {
    private FloodingSearchTest() {
    }

    public static void main(String[] args) throws Exception {
        Network network = new NetworkConfigurationReader()
                .read(Path.of("examples/rede-valida.json"))
                .getNetwork();
        FloodingSearch search = new FloodingSearch();

        SearchResult found = search.search(network,
                new SearchRequest("N1", "R4", 3, SearchAlgorithm.FLOODING));
        assertTrue(found.isFound(), "R4 deve ser encontrado");
        assertEquals("N3", found.getFoundAtNodeId().orElseThrow(), "nó do recurso");
        assertEquals(2, found.getMessageCount(), "mensagens até encontrar R4");
        assertEquals(3, found.getInvolvedNodeCount(), "nós envolvidos até encontrar R4");

        SearchResult ttlExpired = search.search(network,
                new SearchRequest("N1", "R5", 2, SearchAlgorithm.FLOODING));
        assertTrue(!ttlExpired.isFound(), "R5 não deve ser encontrado com TTL 2");
        assertEquals(2, ttlExpired.getMessageCount(), "mensagens antes do TTL expirar");

        SearchResult local = search.search(network,
                new SearchRequest("N1", "R1", 0, SearchAlgorithm.FLOODING));
        assertTrue(local.isFound(), "recurso local deve ser encontrado");
        assertEquals(0, local.getMessageCount(), "recurso local não envia mensagens");
        System.out.println("FloodingSearchTest: OK");
    }

    private static void assertTrue(boolean condition, String description) {
        if (!condition) {
            throw new AssertionError(description);
        }
    }

    private static void assertEquals(Object expected, Object actual, String description) {
        if (!expected.equals(actual)) {
            throw new AssertionError(description + ": esperado " + expected + ", recebido " + actual);
        }
    }
}
