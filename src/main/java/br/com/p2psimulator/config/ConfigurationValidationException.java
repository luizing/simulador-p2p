package br.com.p2psimulator.config;

/** Indica que o arquivo JSON não atende às regras da rede P2P. */
public final class ConfigurationValidationException extends IllegalArgumentException {
    public ConfigurationValidationException(String message) {
        super(message);
    }
}
