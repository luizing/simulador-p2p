package br.com.p2psimulator.search;

import br.com.p2psimulator.config.NetworkConfigurationReader;
import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchAlgorithm;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.nio.file.Path;
import java.util.Random;

/** Teste executável do passeio aleatório com escolhas determinísticas. */
public final class RandomWalkSearchTest {
    private RandomWalkSearchTest() {
    }

    public static void main(String[] args) throws Exception {
        Network network = new NetworkConfigurationReader()
                .read(Path.of("examples/rede-valida.json"))
                .getNetwork();

        RandomWalkSearch search = new RandomWalkSearch(new FixedRandom(0, 1, 1));
        SearchResult found = search.search(network,
                new SearchRequest("N1", "R5", 3, SearchAlgorithm.RANDOM_WALK));
        assertTrue(found.isFound(), "R5 deve ser encontrado");
        assertEquals("N4", found.getFoundAtNodeId().orElseThrow(), "nó do recurso");
        assertEquals(3, found.getMessageCount(), "mensagens até encontrar R5");

        RandomWalkSearch limitedSearch = new RandomWalkSearch(new FixedRandom(0, 1));
        SearchResult ttlExpired = limitedSearch.search(network,
                new SearchRequest("N1", "R5", 2, SearchAlgorithm.RANDOM_WALK));
        assertTrue(!ttlExpired.isFound(), "R5 não deve ser encontrado com TTL 2");
        assertEquals(2, ttlExpired.getMessageCount(), "mensagens antes do TTL expirar");
        System.out.println("RandomWalkSearchTest: OK");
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

    private static final class FixedRandom extends Random {
        private final int[] values;
        private int index;

        private FixedRandom(int... values) {
            this.values = values;
        }

        @Override
        public int nextInt(int bound) {
            if (index >= values.length) {
                throw new AssertionError("foram solicitadas mais escolhas aleatórias que o esperado");
            }
            return Math.floorMod(values[index++], bound);
        }
    }
}
