package br.unifor.missaomarte.servidor.erro;

public final class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException() { super("Nome ou senha inválidos."); }
}
