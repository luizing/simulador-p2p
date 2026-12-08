package br.com.p2psimulator.model;

import java.util.Objects;

/** Configuração validada usada para criar uma simulação de rede. */
public final class NetworkConfiguration {
    private final Network network;
    private final int minNeighbors;
    private final int maxNeighbors;

    public NetworkConfiguration(Network network, int minNeighbors, int maxNeighbors) {
        this.network = Objects.requireNonNull(network, "network não pode ser nula");
        if (minNeighbors < 0 || maxNeighbors < minNeighbors) {
            throw new IllegalArgumentException("limites de vizinhos inválidos");
        }
        this.minNeighbors = minNeighbors;
        this.maxNeighbors = maxNeighbors;
    }

    public Network getNetwork() {
        return network;
    }

    public int getMinNeighbors() {
        return minNeighbors;
    }

    public int getMaxNeighbors() {
        return maxNeighbors;
    }
}
