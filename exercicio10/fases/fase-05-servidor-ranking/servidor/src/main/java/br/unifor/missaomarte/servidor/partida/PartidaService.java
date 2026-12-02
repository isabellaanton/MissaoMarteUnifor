package br.unifor.missaomarte.servidor.partida;

import br.unifor.missaomarte.servidor.erro.UsuarioNaoEncontradoException;
import br.unifor.missaomarte.servidor.usuario.Usuario;
import br.unifor.missaomarte.servidor.usuario.UsuarioRepository;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PartidaService {
    private final PartidaRepository partidas;
    private final UsuarioRepository usuarios;

    public PartidaService(PartidaRepository partidas, UsuarioRepository usuarios) {
        this.partidas = partidas;
        this.usuarios = usuarios;
    }

    @Transactional
    public PartidaResposta registrar(Long usuarioId, PartidaRequisicao requisicao) {
        Usuario usuario = usuarios.findById(usuarioId).orElseThrow(UsuarioNaoEncontradoException::new);
        Partida partida = partidas.save(new Partida(usuario, requisicao.dificuldade(), requisicao.resultado(),
                requisicao.pontuacao(), requisicao.duracaoSegundos(), requisicao.movimentos(), requisicao.passageirosResgatados()));
        return resposta(partida);
    }

    @Transactional(readOnly = true)
    public HistoricoResposta historico(Long usuarioId, int pagina, int tamanho) {
        if (pagina < 0) throw new IllegalArgumentException("A página deve ser zero ou maior.");
        if (tamanho < 1 || tamanho > 50) throw new IllegalArgumentException("O tamanho deve ficar entre 1 e 50.");
        List<PartidaResposta> itens = partidas.findAllByUsuarioIdOrderByCriadoEmDescIdDesc(usuarioId, PageRequest.of(pagina, tamanho))
                .stream().map(PartidaService::resposta).toList();
        long total = partidas.countByUsuarioId(usuarioId);
        int paginas = (int) ((total + tamanho - 1) / tamanho);
        return new HistoricoResposta(itens, pagina, tamanho, total, paginas);
    }

    static PartidaResposta resposta(Partida partida) {
        return new PartidaResposta(partida.getId(), partida.getDificuldade(), partida.getResultado(), partida.getPontuacao(),
                partida.getDuracaoSegundos(), partida.getMovimentos(), partida.getPassageirosResgatados(), partida.getCriadoEm());
    }
}
