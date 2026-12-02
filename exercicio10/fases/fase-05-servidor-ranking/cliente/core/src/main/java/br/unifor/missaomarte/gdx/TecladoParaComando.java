package br.unifor.missaomarte.gdx;

import br.unifor.missaomarte.dominio.Comando;
import com.badlogic.gdx.Input;
import java.util.Optional;

/** Converte teclas da interface em comandos do domínio, sem acoplar as regras ao libGDX. */
public final class TecladoParaComando {
    private TecladoParaComando() { }

    public static Optional<Comando> converter(int tecla) {
        switch (tecla) {
            case Input.Keys.W: case Input.Keys.UP: return Optional.of(Comando.MOVER_CIMA);
            case Input.Keys.S: case Input.Keys.DOWN: return Optional.of(Comando.MOVER_BAIXO);
            case Input.Keys.A: case Input.Keys.LEFT: return Optional.of(Comando.MOVER_ESQUERDA);
            case Input.Keys.D: case Input.Keys.RIGHT: return Optional.of(Comando.MOVER_DIREITA);
            case Input.Keys.E: case Input.Keys.C: return Optional.of(Comando.EMBARCAR);
            case Input.Keys.Q: case Input.Keys.ESCAPE: return Optional.of(Comando.ABORTAR);
            default: return Optional.empty();
        }
    }
}
