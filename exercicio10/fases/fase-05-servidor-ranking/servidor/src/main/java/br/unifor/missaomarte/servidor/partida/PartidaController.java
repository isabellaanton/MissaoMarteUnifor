package br.unifor.missaomarte.servidor.partida;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/partidas")
public class PartidaController {
    private final PartidaService partidas;
    public PartidaController(PartidaService partidas) { this.partidas = partidas; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PartidaResposta registrar(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody PartidaRequisicao requisicao) {
        return partidas.registrar(Long.valueOf(jwt.getSubject()), requisicao);
    }

    @GetMapping("/minhas")
    public HistoricoResposta minhas(@AuthenticationPrincipal Jwt jwt,
                                    @RequestParam(defaultValue = "0") int pagina,
                                    @RequestParam(defaultValue = "20") int tamanho) {
        return partidas.historico(Long.valueOf(jwt.getSubject()), pagina, tamanho);
    }
}
