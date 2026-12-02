package br.unifor.missaomarte.servidor.ranking;

import br.unifor.missaomarte.servidor.partida.PartidaRepository;
import br.unifor.missaomarte.servidor.partida.Resultado;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RankingService {
    private final PartidaRepository partidas;
    public RankingService(PartidaRepository partidas) { this.partidas = partidas; }

    @Transactional(readOnly = true)
    public List<RankingResposta> top10() {
        return partidas.buscarMelhoresVitorias(Resultado.VITORIA, PageRequest.of(0, 10));
    }
}
