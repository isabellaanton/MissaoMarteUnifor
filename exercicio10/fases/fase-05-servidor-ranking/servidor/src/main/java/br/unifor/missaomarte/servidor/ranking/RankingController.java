package br.unifor.missaomarte.servidor.ranking;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ranking")
public class RankingController {
    private final RankingService ranking;
    public RankingController(RankingService ranking) { this.ranking = ranking; }

    @GetMapping
    public List<RankingResposta> top10() { return ranking.top10(); }
}
