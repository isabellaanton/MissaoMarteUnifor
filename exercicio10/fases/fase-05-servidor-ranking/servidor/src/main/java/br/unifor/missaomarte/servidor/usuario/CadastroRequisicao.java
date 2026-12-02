package br.unifor.missaomarte.servidor.usuario;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CadastroRequisicao(
        @NotBlank @Size(min = 3, max = 20) @Pattern(regexp = "^[A-Za-z0-9_-]{3,20}$") String nome,
        @NotBlank @Size(min = 8, max = 72) String senha) {
    @Override public String toString() { return "CadastroRequisicao[nome=" + nome + ", senha=[PROTEGIDA]]"; }
}
