package br.unifor.missaomarte.servidor.erro;

public final class NomeJaExisteException extends RuntimeException {
    public NomeJaExisteException() { super("Este nome de jogador já está cadastrado."); }
}
