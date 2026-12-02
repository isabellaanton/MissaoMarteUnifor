package br.unifor.missaomarte.servidor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import br.unifor.missaomarte.servidor.erro.NomeJaExisteException;
import br.unifor.missaomarte.servidor.usuario.CadastroRequisicao;
import br.unifor.missaomarte.servidor.usuario.Usuario;
import br.unifor.missaomarte.servidor.usuario.UsuarioRepository;
import br.unifor.missaomarte.servidor.usuario.UsuarioService;
import java.lang.reflect.Proxy;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class UsuarioServiceTest {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(4);

    @Test void normalizaNomeEArmazenaSomenteHashDaSenha() {
        AtomicInteger persistencias = new AtomicInteger();
        UsuarioService servico = servico(false, persistencias);

        var resposta = servico.cadastrar(new CadastroRequisicao("Piloto", "senha-segura"));

        assertEquals("Piloto", resposta.nome());
        Usuario salvo = capturado;
        String hash = salvo.getSenhaHash();
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(encoder.matches("senha-segura", hash));
        assertEquals("piloto", salvo.getNomeNormalizado());
        assertEquals(1, persistencias.get());
    }

    @Test void impedeNomeDuplicadoSemPersistir() {
        AtomicInteger persistencias = new AtomicInteger();

        assertThrows(NomeJaExisteException.class, () -> servico(true, persistencias).cadastrar(new CadastroRequisicao("PILOTO", "senha-segura")));
        assertEquals(0, persistencias.get());
    }

    private Usuario capturado;

    private UsuarioService servico(boolean existe, AtomicInteger persistencias) {
        UsuarioRepository repositorio = (UsuarioRepository) Proxy.newProxyInstance(UsuarioRepository.class.getClassLoader(),
                new Class<?>[]{UsuarioRepository.class}, (proxy, metodo, argumentos) -> {
                    if (metodo.getName().equals("existsByNomeNormalizado")) return existe;
                    if (metodo.getName().equals("saveAndFlush")) { persistencias.incrementAndGet(); capturado = (Usuario) argumentos[0]; return argumentos[0]; }
                    Class<?> tipo = metodo.getReturnType();
                    if (tipo == boolean.class) return false;
                    if (tipo == long.class) return 0L;
                    if (tipo == int.class) return 0;
                    return null;
                });
        return new UsuarioService(repositorio, encoder);
    }
}
