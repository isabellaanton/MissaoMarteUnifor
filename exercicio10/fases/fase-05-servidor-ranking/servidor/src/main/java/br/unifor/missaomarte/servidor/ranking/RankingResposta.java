package br.unifor.missaomarte.servidor.ranking;

import br.unifor.missaomarte.servidor.partida.Dificuldade;
import java.time.LocalDateTime;

public record RankingResposta(Long usuarioId, String nome, Integer pontuacao, Long duracaoSegundos,
                              Dificuldade dificuldade, LocalDateTime criadaEm) { }
