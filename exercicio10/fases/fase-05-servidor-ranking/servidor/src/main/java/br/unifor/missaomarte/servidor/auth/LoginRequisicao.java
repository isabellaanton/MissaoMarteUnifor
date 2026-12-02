package br.unifor.missaomarte.servidor.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record LoginRequisicao(@NotBlank @Size(max = 20) String nome,
                              @NotBlank @Size(max = 72) String senha) {
    @Override public String toString() { return "LoginRequisicao[nome=" + nome + ", senha=[PROTEGIDA]]"; }
}
