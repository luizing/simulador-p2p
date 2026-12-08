package br.com.p2psimulator.search;

import br.com.p2psimulator.config.NetworkConfigurationReader;
import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.SearchAlgorithm;
import br.com.p2psimulator.model.SearchRequest;

import java.nio.file.Path;

/** Teste executável das regras de TTL e das métricas de transmissão. */
public final class SearchExecutionTest {
    private SearchExecutionTest() {
    }

    public static void main(String[] args) throws Exception {
        Network network = new NetworkConfigurationReader()
                .read(Path.of("examples/rede-valida.json"))
                .getNetwork();
        SearchExecution execution = new SearchExecution(network,
                new SearchRequest("N1", "R4", 2, SearchAlgorithm.FLOODING));

        SearchMessage initial = execution.start();
        SearchMessage firstHop = execution.forward(initial, "N2");
        SearchMessage secondHop = execution.forward(firstHop, "N3");

        assertEquals(0, secondHop.getRemainingTtl(), "TTL após dois saltos");
        assertEquals(2, execution.getMessageCount(), "mensagens transmitidas");
        assertEquals(3, execution.getInvolvedNodeIds().size(), "nós envolvidos");
        if (secondHop.canBeForwarded()) {
            throw new AssertionError("uma mensagem com TTL zero não pode ser retransmitida");
        }
        System.out.println("SearchExecutionTest: OK");
    }

    private static void assertEquals(int expected, int actual, String description) {
        if (expected != actual) {
            throw new AssertionError(description + ": esperado " + expected + ", recebido " + actual);
        }
    }
}
