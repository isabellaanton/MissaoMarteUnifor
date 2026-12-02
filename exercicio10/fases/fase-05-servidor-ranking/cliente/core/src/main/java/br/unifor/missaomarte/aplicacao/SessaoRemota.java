package br.unifor.missaomarte.aplicacao;

/** Sessão autenticada mantida apenas enquanto o jogo está aberto. */
public record SessaoRemota(String token, String nome) { }
