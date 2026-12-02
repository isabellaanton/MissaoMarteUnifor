package br.unifor.missaomarte.servidor.erro;

public final class UsuarioNaoEncontradoException extends RuntimeException {
    public UsuarioNaoEncontradoException() { super("A conta não está mais disponível."); }
}
