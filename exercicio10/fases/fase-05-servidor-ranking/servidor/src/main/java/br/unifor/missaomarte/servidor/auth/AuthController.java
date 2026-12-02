package br.unifor.missaomarte.servidor.auth;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AutenticacaoService autenticacao;
    public AuthController(AutenticacaoService autenticacao) { this.autenticacao = autenticacao; }

    @PostMapping("/login")
    public TokenResposta entrar(@Valid @RequestBody LoginRequisicao requisicao) {
        return autenticacao.entrar(requisicao);
    }
}
