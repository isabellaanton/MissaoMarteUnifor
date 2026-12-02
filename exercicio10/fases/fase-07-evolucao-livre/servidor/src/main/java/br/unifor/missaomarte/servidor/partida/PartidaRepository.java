package br.unifor.missaomarte.servidor.partida;

import br.unifor.missaomarte.servidor.ranking.RankingResposta;
import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PartidaRepository extends JpaRepository<Partida, Long> {
    List<Partida> findAllByUsuarioIdOrderByCriadoEmDescIdDesc(Long usuarioId, Pageable pageable);
    long countByUsuarioId(Long usuarioId);

    @Query("""
        select new br.unifor.missaomarte.servidor.ranking.RankingResposta(
            p.usuario.id, p.usuario.nome, p.pontuacao, p.duracaoSegundos, p.dificuldade, p.criadoEm)
        from Partida p
        where p.resultado = :resultado and p.pontuacao > 0
          and not exists (
            select m.id from Partida m
            where m.usuario.id = p.usuario.id and m.resultado = :resultado and m.pontuacao > 0
              and (m.pontuacao > p.pontuacao
                or (m.pontuacao = p.pontuacao and m.duracaoSegundos < p.duracaoSegundos)
                or (m.pontuacao = p.pontuacao and m.duracaoSegundos = p.duracaoSegundos and m.criadoEm < p.criadoEm)
                or (m.pontuacao = p.pontuacao and m.duracaoSegundos = p.duracaoSegundos and m.criadoEm = p.criadoEm and m.id < p.id))
          )
        order by p.pontuacao desc, p.duracaoSegundos asc, p.criadoEm asc, p.id asc
        """)
    List<RankingResposta> buscarMelhoresVitorias(@Param("resultado") Resultado resultado, Pageable pageable);
}
