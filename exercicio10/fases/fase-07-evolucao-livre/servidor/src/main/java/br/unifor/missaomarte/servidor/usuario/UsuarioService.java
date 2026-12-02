package br.unifor.missaomarte.servidor.usuario;

import br.unifor.missaomarte.servidor.erro.NomeJaExisteException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder senhas;

    public UsuarioService(UsuarioRepository usuarios, PasswordEncoder senhas) {
        this.usuarios = usuarios;
        this.senhas = senhas;
    }

    @Transactional
    public UsuarioResposta cadastrar(CadastroRequisicao requisicao) {
        String nome = requisicao.nome().trim();
        String normalizado = nome.toLowerCase(Locale.ROOT);
        if (requisicao.senha().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("A senha deve ter no máximo 72 bytes UTF-8.");
        }
        if (usuarios.existsByNomeNormalizado(normalizado)) throw new NomeJaExisteException();
        try {
            Usuario usuario = usuarios.saveAndFlush(new Usuario(nome, normalizado, senhas.encode(requisicao.senha())));
            return new UsuarioResposta(usuario.getId(), usuario.getNome());
        } catch (DataIntegrityViolationException ex) {
            throw new NomeJaExisteException();
        }
    }
}
