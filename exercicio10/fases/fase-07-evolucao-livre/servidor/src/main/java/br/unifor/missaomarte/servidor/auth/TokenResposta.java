package br.unifor.missaomarte.servidor.auth;

import br.unifor.missaomarte.servidor.usuario.UsuarioResposta;

public record TokenResposta(String token, String tipo, long expiraEmSegundos, UsuarioResposta usuario) { }
