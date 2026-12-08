package br.com.p2psimulator.comparison;

import java.nio.file.Path;

/** Teste executável da agregação das métricas comparativas. */
public final class ComparisonRunnerTest {
    private ComparisonRunnerTest() {
    }

    public static void main(String[] args) throws Exception {
        ComparisonScenario scenario = new ComparisonScenario(Path.of("examples/topologies/linha.json"),
                "N1", "TARGET", 4, 5, 10L);
        ComparisonReport report = new ComparisonRunner().run(scenario);

        assertEquals(4, report.metrics().size(), "quantidade de algoritmos");
        AlgorithmMetrics flooding = report.metrics().get(0);
        assertEquals(1, flooding.executions(), "execuções de flooding");
        assertEquals(1, flooding.foundCount(), "sucesso de flooding");
        AlgorithmMetrics randomWalk = report.metrics().get(2);
        assertEquals(5, randomWalk.executions(), "execuções de random walk");
        System.out.println("ComparisonRunnerTest: OK");
    }

    private static void assertEquals(int expected, int actual, String description) {
        if (expected != actual) {
            throw new AssertionError(description + ": esperado " + expected + ", recebido " + actual);
        }
    }
}
