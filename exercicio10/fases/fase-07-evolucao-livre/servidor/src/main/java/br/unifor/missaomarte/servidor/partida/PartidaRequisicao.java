package br.unifor.missaomarte.servidor.partida;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record PartidaRequisicao(
        @NotNull Dificuldade dificuldade,
        @NotNull Resultado resultado,
        @NotNull @Min(-100000) @Max(100000) Integer pontuacao,
        @NotNull @Min(0) @Max(86400) Long duracaoSegundos,
        @NotNull @Min(0) @Max(100000) Integer movimentos,
        @NotNull @Min(0) @Max(100) Integer passageirosResgatados) { }
