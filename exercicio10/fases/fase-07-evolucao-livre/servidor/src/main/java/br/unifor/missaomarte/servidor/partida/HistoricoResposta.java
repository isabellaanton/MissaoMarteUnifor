package br.unifor.missaomarte.servidor.partida;

import java.util.List;

public record HistoricoResposta(List<PartidaResposta> partidas, int pagina, int tamanho,
                                long totalElementos, int totalPaginas) { }
