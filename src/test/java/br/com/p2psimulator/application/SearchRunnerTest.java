package br.com.p2psimulator.application;

import br.com.p2psimulator.model.SearchAlgorithm;
import br.com.p2psimulator.model.SearchResult;

import java.nio.file.Path;

/** Teste executável da lógica compartilhada por CLI e interface gráfica. */
public final class SearchRunnerTest {
    private SearchRunnerTest() {
    }

    public static void main(String[] args) throws Exception {
        SearchResult result = new SearchRunner().execute(Path.of("examples/rede-valida.json"),
                "N1", "R4", 2, SearchAlgorithm.FLOODING, null);
        if (!result.isFound() || result.getMessageCount() != 2) {
            throw new AssertionError("SearchRunner não retornou o resultado esperado");
        }
        System.out.println("SearchRunnerTest: OK");
    }
}
