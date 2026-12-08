package br.com.p2psimulator.cli;

import br.com.p2psimulator.application.SearchRunner;
import br.com.p2psimulator.model.SearchAlgorithm;
import br.com.p2psimulator.model.SearchRequest;
import br.com.p2psimulator.model.SearchResult;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Ponto de entrada de linha de comando para executar uma busca na rede P2P. */
public final class SimulatorCli {
    private static final String USAGE = """
            Uso:
              java br.com.p2psimulator.cli.SimulatorCli \\
                --config <rede.json> --node <N1> --resource <R1> --ttl <n> \\
                --algo <FLOODING|INFORMED_FLOODING|RANDOM_WALK|INFORMED_RANDOM_WALK> [--seed <n>]
            """;

    private SimulatorCli() {
    }

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    static int run(String[] args, PrintStream out, PrintStream err) {
        try {
            Map<String, String> options = parseArguments(args);
            if (options.containsKey("help")) {
                out.println(USAGE);
                return 0;
            }

            Path configPath = Path.of(requiredOption(options, "config"));
            String nodeId = requiredOption(options, "node");
            String resourceId = requiredOption(options, "resource");
            int ttl = parseInteger(requiredOption(options, "ttl"), "--ttl");
            SearchAlgorithm algorithm = parseAlgorithm(requiredOption(options, "algo"));
            Long seed = options.containsKey("seed") ? parseLong(options.get("seed"), "--seed") : null;

            SearchRequest request = new SearchRequest(nodeId, resourceId, ttl, algorithm);
            SearchResult result = new SearchRunner().execute(configPath, request.getOriginNodeId(),
                    request.getResourceId(), request.getTtl(), request.getAlgorithm(), seed);
            printResult(result, out);
            return 0;
        } catch (IOException | IllegalArgumentException exception) {
            err.println("Erro: " + exception.getMessage());
            err.println(USAGE);
            return 2;
        }
    }

    private static void printResult(SearchResult result, PrintStream out) {
        out.println("Resultado: " + (result.isFound() ? "ENCONTRADO" : "NÃO ENCONTRADO"));
        out.println("Recurso: " + result.getResourceId());
        out.println("Nó com o recurso: " + result.getFoundAtNodeId().orElse("-"));
        out.println("Mensagens trocadas: " + result.getMessageCount());
        out.println("Nós envolvidos: " + result.getInvolvedNodeCount());
        out.println("Rastro de transmissões: " + String.join(" -> ", result.getPath()));
    }

    private static Map<String, String> parseArguments(String[] args) {
        Map<String, String> options = new HashMap<>();
        for (int index = 0; index < args.length; index++) {
            String option = args[index];
            if ("--help".equals(option)) {
                options.put("help", "true");
                continue;
            }
            if (!option.startsWith("--")) {
                throw new IllegalArgumentException("argumento inválido: " + option);
            }
            String name = option.substring(2);
            if (!name.matches("config|node|resource|ttl|algo|seed")) {
                throw new IllegalArgumentException("opção desconhecida: " + option);
            }
            if (index + 1 >= args.length || args[index + 1].startsWith("--")) {
                throw new IllegalArgumentException("valor ausente para " + option);
            }
            if (options.put(name, args[++index]) != null) {
                throw new IllegalArgumentException("opção repetida: " + option);
            }
        }
        return options;
    }

    private static String requiredOption(Map<String, String> options, String name) {
        String value = options.get(name);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("opção obrigatória ausente: --" + name);
        }
        return value;
    }

    private static int parseInteger(String value, String option) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(option + " deve ser um número inteiro");
        }
    }

    private static long parseLong(String value, String option) {
        try {
            return Long.parseLong(value);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(option + " deve ser um número inteiro");
        }
    }

    private static SearchAlgorithm parseAlgorithm(String value) {
        try {
            return SearchAlgorithm.valueOf(value.toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException("algoritmo inválido: " + value);
        }
    }
}
