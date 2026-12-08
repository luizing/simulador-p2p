package br.com.p2psimulator.config;

import br.com.p2psimulator.model.NetworkConfiguration;

import java.nio.file.Path;

/** Teste executável sem dependências externas. */
public final class NetworkConfigurationReaderTest {
    private NetworkConfigurationReaderTest() {
    }

    public static void main(String[] args) throws Exception {
        NetworkConfiguration configuration = new NetworkConfigurationReader()
                .read(Path.of("examples/rede-valida.json"));

        assertEquals(4, configuration.getNetwork().getNodes().size(), "quantidade de nós");
        assertEquals(2, configuration.getNetwork().getNeighbors("N2").size(), "vizinhos de N2");
        assertEquals(1, configuration.getMinNeighbors(), "mínimo de vizinhos");
        assertEquals(2, configuration.getMaxNeighbors(), "máximo de vizinhos");
        System.out.println("NetworkConfigurationReaderTest: OK");
    }

    private static void assertEquals(int expected, int actual, String description) {
        if (expected != actual) {
            throw new AssertionError(description + ": esperado " + expected + ", recebido " + actual);
        }
    }
}
