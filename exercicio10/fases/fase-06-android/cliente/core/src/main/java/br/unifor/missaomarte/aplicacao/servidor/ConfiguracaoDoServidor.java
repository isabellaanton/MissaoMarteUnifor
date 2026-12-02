package br.unifor.missaomarte.aplicacao.servidor;

public record ConfiguracaoDoServidor(EnderecoDoServidor endereco, String padrao) {
    public ConfiguracaoDoServidor {
        if (endereco == null || padrao == null || padrao.trim().isEmpty()) throw new IllegalArgumentException("Configuração do servidor inválida.");
    }
}
