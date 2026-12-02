package br.unifor.missaomarte.aplicacao.servidor;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EnderecoDoServidorTest {
    @Test void removeBarrasDoFim() {
        assertEquals("http://localhost:8080", new EnderecoDoServidor(" http://localhost:8080/// ").valor());
    }

    @Test void aceitaHttpsEPorta() {
        assertEquals("https://ranking.exemplo.com:8443", new EnderecoDoServidor("https://ranking.exemplo.com:8443").valor());
    }

    @Test void rejeitaEnderecoSemEsquemaHttp() {
        assertThrows(IllegalArgumentException.class, () -> new EnderecoDoServidor("ftp://ranking.exemplo.com"));
    }

    @Test void rejeitaCredenciaisNaUrl() {
        assertThrows(IllegalArgumentException.class, () -> new EnderecoDoServidor("https://usuario:senha@ranking.exemplo.com"));
    }

    @Test void rejeitaEnderecoVazio() {
        assertThrows(IllegalArgumentException.class, () -> new EnderecoDoServidor("  "));
    }
}
