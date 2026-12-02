package br.unifor.missaomarte.servidor.partida;

import java.time.LocalDateTime;

public record PartidaResposta(Long id, Dificuldade dificuldade, Resultado resultado, Integer pontuacao,
                              Long duracaoSegundos, Integer movimentos, Integer passageirosResgatados,
                              LocalDateTime criadaEm) { }
