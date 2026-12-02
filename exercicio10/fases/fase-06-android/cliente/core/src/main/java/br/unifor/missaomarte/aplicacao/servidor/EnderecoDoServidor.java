package br.unifor.missaomarte.aplicacao.servidor;

import java.net.URI;

/** Endereço validado da API, normalizado sem barra no final. */
public record EnderecoDoServidor(String valor) {
    public EnderecoDoServidor {
        if (valor == null || valor.trim().isEmpty()) throw new IllegalArgumentException("Informe o endereço do servidor.");
        String normalizado = valor.trim().replaceAll("/+$", "");
        URI uri;
        try { uri = URI.create(normalizado); }
        catch (IllegalArgumentException e) { throw new IllegalArgumentException("O endereço não é uma URL válida."); }
        if (!("http".equalsIgnoreCase(uri.getScheme()) || "https".equalsIgnoreCase(uri.getScheme()))
                || uri.getHost() == null || uri.getUserInfo() != null || uri.getQuery() != null || uri.getFragment() != null) {
            throw new IllegalArgumentException("Use um endereço HTTP ou HTTPS sem usuário ou senha.");
        }
        valor = normalizado;
    }

    public boolean seguro() { return valor.startsWith("https://"); }
}
