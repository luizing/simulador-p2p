package br.com.p2psimulator.config;

import br.com.p2psimulator.model.Network;
import br.com.p2psimulator.model.NetworkConfiguration;
import br.com.p2psimulator.model.Node;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Lê e valida o arquivo JSON que descreve uma rede P2P. */
public final class NetworkConfigurationReader {
    public NetworkConfiguration read(Path path) throws IOException {
        if (path == null) {
            throw new IllegalArgumentException("caminho do arquivo não pode ser nulo");
        }

        Object parsed = new JsonParser(Files.readString(path)).parse();
        if (!(parsed instanceof Map<?, ?> root)) {
            throw new ConfigurationValidationException("a raiz do JSON deve ser um objeto");
        }

        int nodeCount = requiredInteger(root, "NUM_NODES");
        int minNeighbors = requiredInteger(root, "MIN_NEIGHBORS");
        int maxNeighbors = requiredInteger(root, "MAX_NEIGHBORS");
        if (nodeCount <= 0) {
            throw new ConfigurationValidationException("NUM_NODES deve ser maior que zero");
        }
        if (minNeighbors < 0 || maxNeighbors < minNeighbors) {
            throw new ConfigurationValidationException("MIN_NEIGHBORS e MAX_NEIGHBORS são inválidos");
        }
        if (maxNeighbors >= nodeCount) {
            throw new ConfigurationValidationException("MAX_NEIGHBORS deve ser menor que NUM_NODES");
        }

        Map<String, Node> nodes = readNodes(requiredObject(root, "RESOURCES"));
        if (nodes.size() != nodeCount) {
            throw new ConfigurationValidationException(
                    "NUM_NODES (" + nodeCount + ") difere da quantidade de nós em RESOURCES (" + nodes.size() + ")");
        }

        Map<String, Set<String>> neighbors = emptyNeighbors(nodes.keySet());
        readEdges(requiredArray(root, "EDGES"), nodes.keySet(), neighbors);
        validateDegrees(neighbors, minNeighbors, maxNeighbors);
        validateConnectivity(neighbors);

        return new NetworkConfiguration(new Network(nodes, neighbors), minNeighbors, maxNeighbors);
    }

    private Map<String, Node> readNodes(Map<?, ?> resources) {
        Map<String, Node> nodes = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : resources.entrySet()) {
            if (!(entry.getKey() instanceof String nodeId) || nodeId.isBlank()) {
                throw new ConfigurationValidationException("RESOURCES contém um id de nó inválido");
            }
            if (!(entry.getValue() instanceof List<?> rawResources) || rawResources.isEmpty()) {
                throw new ConfigurationValidationException("o nó " + nodeId + " deve possuir ao menos um recurso");
            }

            Set<String> resourceIds = new LinkedHashSet<>();
            for (Object rawResource : rawResources) {
                if (!(rawResource instanceof String resourceId) || resourceId.isBlank()) {
                    throw new ConfigurationValidationException("o nó " + nodeId + " contém um recurso inválido");
                }
                if (!resourceIds.add(resourceId)) {
                    throw new ConfigurationValidationException("recurso duplicado no nó " + nodeId + ": " + resourceId);
                }
            }
            nodes.put(nodeId, new Node(nodeId, resourceIds));
        }
        return nodes;
    }

    private Map<String, Set<String>> emptyNeighbors(Set<String> nodeIds) {
        Map<String, Set<String>> neighbors = new LinkedHashMap<>();
        for (String nodeId : nodeIds) {
            neighbors.put(nodeId, new LinkedHashSet<>());
        }
        return neighbors;
    }

    private void readEdges(List<?> edges, Set<String> nodeIds, Map<String, Set<String>> neighbors) {
        Set<String> seenEdges = new LinkedHashSet<>();
        for (Object rawEdge : edges) {
            if (!(rawEdge instanceof List<?> edge) || edge.size() != 2
                    || !(edge.get(0) instanceof String source) || !(edge.get(1) instanceof String destination)) {
                throw new ConfigurationValidationException("cada item de EDGES deve ser um par de ids de nós");
            }
            if (!nodeIds.contains(source) || !nodeIds.contains(destination)) {
                throw new ConfigurationValidationException("aresta referencia nó inexistente: " + source + ", " + destination);
            }
            if (source.equals(destination)) {
                throw new ConfigurationValidationException("não são permitidas arestas de um nó para ele mesmo: " + source);
            }

            String edgeId = source.compareTo(destination) < 0 ? source + "\u0000" + destination : destination + "\u0000" + source;
            if (!seenEdges.add(edgeId)) {
                throw new ConfigurationValidationException("aresta duplicada: " + source + ", " + destination);
            }
            neighbors.get(source).add(destination);
            neighbors.get(destination).add(source);
        }
    }

    private void validateDegrees(Map<String, Set<String>> neighbors, int minNeighbors, int maxNeighbors) {
        for (Map.Entry<String, Set<String>> entry : neighbors.entrySet()) {
            int degree = entry.getValue().size();
            if (degree < minNeighbors || degree > maxNeighbors) {
                throw new ConfigurationValidationException("o nó " + entry.getKey() + " possui " + degree
                        + " vizinho(s); o intervalo permitido é [" + minNeighbors + ", " + maxNeighbors + "]");
            }
        }
    }

    private void validateConnectivity(Map<String, Set<String>> neighbors) {
        String initialNode = neighbors.keySet().iterator().next();
        Set<String> visited = new LinkedHashSet<>();
        ArrayDeque<String> pending = new ArrayDeque<>();
        pending.add(initialNode);
        while (!pending.isEmpty()) {
            String node = pending.removeFirst();
            if (visited.add(node)) {
                pending.addAll(neighbors.get(node));
            }
        }
        if (visited.size() != neighbors.size()) {
            throw new ConfigurationValidationException("a rede não pode estar particionada");
        }
    }

    private int requiredInteger(Map<?, ?> root, String field) {
        Object value = required(root, field);
        if (!(value instanceof Long number) || number < Integer.MIN_VALUE || number > Integer.MAX_VALUE) {
            throw new ConfigurationValidationException(field + " deve ser um número inteiro");
        }
        return number.intValue();
    }

    private Map<?, ?> requiredObject(Map<?, ?> root, String field) {
        Object value = required(root, field);
        if (!(value instanceof Map<?, ?> object)) {
            throw new ConfigurationValidationException(field + " deve ser um objeto JSON");
        }
        return object;
    }

    private List<?> requiredArray(Map<?, ?> root, String field) {
        Object value = required(root, field);
        if (!(value instanceof List<?> array)) {
            throw new ConfigurationValidationException(field + " deve ser uma lista JSON");
        }
        return array;
    }

    private Object required(Map<?, ?> root, String field) {
        if (!root.containsKey(field)) {
            throw new ConfigurationValidationException("campo obrigatório ausente: " + field);
        }
        return root.get(field);
    }

    /** Parser JSON pequeno para evitar uma dependência externa no projeto inicial. */
    private static final class JsonParser {
        private final String input;
        private int index;

        private JsonParser(String input) {
            this.input = input;
        }

        Object parse() {
            skipWhitespace();
            Object value = parseValue();
            skipWhitespace();
            if (index != input.length()) {
                throw error("conteúdo inesperado após o fim do JSON");
            }
            return value;
        }

        private Object parseValue() {
            skipWhitespace();
            if (index >= input.length()) throw error("valor esperado");
            return switch (input.charAt(index)) {
                case '{' -> parseObject();
                case '[' -> parseArray();
                case '"' -> parseString();
                case 't' -> parseLiteral("true", Boolean.TRUE);
                case 'f' -> parseLiteral("false", Boolean.FALSE);
                case 'n' -> parseLiteral("null", null);
                default -> parseNumber();
            };
        }

        private Map<String, Object> parseObject() {
            expect('{');
            Map<String, Object> object = new LinkedHashMap<>();
            skipWhitespace();
            if (consume('}')) return object;
            do {
                skipWhitespace();
                if (index >= input.length() || input.charAt(index) != '"') throw error("chave JSON esperada");
                String key = parseString();
                if (object.containsKey(key)) throw error("chave JSON duplicada: " + key);
                skipWhitespace();
                expect(':');
                object.put(key, parseValue());
                skipWhitespace();
            } while (consume(','));
            expect('}');
            return object;
        }

        private List<Object> parseArray() {
            expect('[');
            List<Object> array = new ArrayList<>();
            skipWhitespace();
            if (consume(']')) return array;
            do {
                array.add(parseValue());
                skipWhitespace();
            } while (consume(','));
            expect(']');
            return array;
        }

        private String parseString() {
            expect('"');
            StringBuilder value = new StringBuilder();
            while (index < input.length()) {
                char character = input.charAt(index++);
                if (character == '"') return value.toString();
                if (character == '\\') {
                    if (index >= input.length()) throw error("escape incompleto");
                    char escaped = input.charAt(index++);
                    switch (escaped) {
                        case '"', '\\', '/' -> value.append(escaped);
                        case 'b' -> value.append('\b');
                        case 'f' -> value.append('\f');
                        case 'n' -> value.append('\n');
                        case 'r' -> value.append('\r');
                        case 't' -> value.append('\t');
                        case 'u' -> value.append(parseUnicode());
                        default -> throw error("escape inválido");
                    }
                } else {
                    if (character < 0x20) throw error("caractere de controle em string");
                    value.append(character);
                }
            }
            throw error("string não terminada");
        }

        private char parseUnicode() {
            if (index + 4 > input.length()) throw error("escape unicode incompleto");
            String hexadecimal = input.substring(index, index + 4);
            index += 4;
            try {
                return (char) Integer.parseInt(hexadecimal, 16);
            } catch (NumberFormatException exception) {
                throw error("escape unicode inválido");
            }
        }

        private Object parseLiteral(String literal, Object value) {
            if (!input.startsWith(literal, index)) throw error("literal JSON inválido");
            index += literal.length();
            return value;
        }

        private Long parseNumber() {
            int start = index;
            if (consume('-')) { /* sinal lido */ }
            if (index >= input.length() || !Character.isDigit(input.charAt(index))) throw error("número inválido");
            if (input.charAt(index) == '0') index++;
            else while (index < input.length() && Character.isDigit(input.charAt(index))) index++;
            if (index < input.length() && (input.charAt(index) == '.' || input.charAt(index) == 'e' || input.charAt(index) == 'E')) {
                throw error("somente números inteiros são aceitos");
            }
            try {
                return Long.parseLong(input.substring(start, index));
            } catch (NumberFormatException exception) {
                throw error("número fora do intervalo suportado");
            }
        }

        private boolean consume(char expected) {
            if (index < input.length() && input.charAt(index) == expected) {
                index++;
                return true;
            }
            return false;
        }

        private void expect(char expected) {
            skipWhitespace();
            if (!consume(expected)) throw error("esperado '" + expected + "'");
        }

        private void skipWhitespace() {
            while (index < input.length() && Character.isWhitespace(input.charAt(index))) index++;
        }

        private ConfigurationValidationException error(String message) {
            return new ConfigurationValidationException("JSON inválido na posição " + index + ": " + message);
        }
    }
}
