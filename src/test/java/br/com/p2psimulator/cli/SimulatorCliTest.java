package br.com.p2psimulator.cli;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Teste executável da interface de linha de comando. */
public final class SimulatorCliTest {
    private SimulatorCliTest() {
    }

    public static void main(String[] args) {
        ByteArrayOutputStream outputBuffer = new ByteArrayOutputStream();
        ByteArrayOutputStream errorBuffer = new ByteArrayOutputStream();
        int exitCode = SimulatorCli.run(new String[]{
                        "--config", "examples/rede-valida.json",
                        "--node", "N1",
                        "--resource", "R4",
                        "--ttl", "2",
                        "--algo", "FLOODING"
                },
                new PrintStream(outputBuffer, true, StandardCharsets.UTF_8),
                new PrintStream(errorBuffer, true, StandardCharsets.UTF_8));

        String output = outputBuffer.toString(StandardCharsets.UTF_8);
        assertEquals(0, exitCode, "código de saída");
        assertContains(output, "Resultado: ENCONTRADO");
        assertContains(output, "Nó com o recurso: N3");
        assertContains(output, "Mensagens trocadas: 2");
        assertEquals("", errorBuffer.toString(StandardCharsets.UTF_8), "saída de erro");
        System.out.println("SimulatorCliTest: OK");
    }

    private static void assertContains(String text, String expected) {
        if (!text.contains(expected)) {
            throw new AssertionError("texto esperado ausente: " + expected + "\nSaída: " + text);
        }
    }

    private static void assertEquals(Object expected, Object actual, String description) {
        if (!expected.equals(actual)) {
            throw new AssertionError(description + ": esperado " + expected + ", recebido " + actual);
        }
    }
}
