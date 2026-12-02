package br.unifor.missaomarte.servidor.auth;

import br.unifor.missaomarte.servidor.erro.CredenciaisInvalidasException;
import br.unifor.missaomarte.servidor.seguranca.TokenService;
import br.unifor.missaomarte.servidor.usuario.Usuario;
import br.unifor.missaomarte.servidor.usuario.UsuarioRepository;
import br.unifor.missaomarte.servidor.usuario.UsuarioResposta;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AutenticacaoService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;
    private final TokenService tokens;
    private final String hashFalso;

    public AutenticacaoService(UsuarioRepository usuarios, PasswordEncoder senhas, TokenService tokens) {
        this.usuarios = usuarios;
        this.senhas = senhas;
        this.tokens = tokens;
        this.hashFalso = senhas.encode(UUID.randomUUID().toString());
    }

    @Transactional(readOnly = true)
    public TokenResposta entrar(LoginRequisicao requisicao) {
        String nomeNormalizado = requisicao.nome().trim().toLowerCase(Locale.ROOT);
        Usuario usuario = usuarios.findByNomeNormalizado(nomeNormalizado).orElse(null);
        String hash = usuario == null ? hashFalso : usuario.getSenhaHash();
        String senha = requisicao.senha();
        boolean tamanhoPermitido = senha.getBytes(StandardCharsets.UTF_8).length <= 72;
        boolean confere = tamanhoPermitido && senhas.matches(senha, hash);
        if (usuario == null || !confere) throw new CredenciaisInvalidasException();
        return new TokenResposta(tokens.emitir(usuario), "Bearer", tokens.expiraEmSegundos(),
                new UsuarioResposta(usuario.getId(), usuario.getNome()));
    }
}
