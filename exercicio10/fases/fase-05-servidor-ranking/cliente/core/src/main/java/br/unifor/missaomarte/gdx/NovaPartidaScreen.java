package br.unifor.missaomarte.gdx;

import br.unifor.missaomarte.dominio.Dificuldade;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;

public final class NovaPartidaScreen extends TelaBase {
    private final StringBuilder piloto = new StringBuilder();
    private final Dificuldade[] niveis = Dificuldade.values();
    private int nivel = 1;
    private String aviso = "Digite o nome e pressione Enter";

    public NovaPartidaScreen(MissaoMarteGame jogo) {
        super(jogo);
        if (jogo.sessao() != null) { piloto.append(jogo.sessao().nome()); aviso = "Conta: " + jogo.sessao().nome(); }
    }

    @Override public void show() {
        super.show();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ESCAPE) { jogo.setScreen(new MenuScreen(jogo)); return true; }
                if (keycode == Input.Keys.LEFT || keycode == Input.Keys.RIGHT) {
                    nivel = Math.floorMod(nivel + (keycode == Input.Keys.RIGHT ? 1 : -1), niveis.length); return true;
                }
                if (jogo.sessao() == null && keycode == Input.Keys.BACKSPACE && piloto.length() > 0) { piloto.deleteCharAt(piloto.length() - 1); return true; }
                if (keycode == Input.Keys.ENTER) {
                    String nome = piloto.toString().trim();
                    if (nome.isEmpty()) nome = "Piloto Anonimo";
                    jogo.setScreen(new GameScreen(jogo, nome, niveis[nivel])); return true;
                }
                return false;
            }
            @Override public boolean keyTyped(char character) {
                if (jogo.sessao() == null && (Character.isLetterOrDigit(character) || character == ' ')) {
                    if (piloto.length() < 24) piloto.append(character);
                    return true;
                }
                return false;
            }
        });
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0.035f, 0.07f, 0.13f, 1f); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); prepararQuadro();
        jogo.batch().begin(); jogo.fonte().setColor(Color.WHITE);
        jogo.fonte().draw(jogo.batch(), "NOVA PARTIDA", 310, 455);
        jogo.fonte().draw(jogo.batch(), jogo.sessao() == null ? "Piloto: " + piloto + "_" : "Conta: " + piloto, 245, 380);
        jogo.fonte().draw(jogo.batch(), "Dificuldade: <  " + niveis[nivel].getRotulo() + "  >", 270, 320);
        jogo.fonte().setColor(Color.LIGHT_GRAY); jogo.fonte().draw(jogo.batch(), aviso, 260, 250);
        jogo.fonte().draw(jogo.batch(), "Setas mudam a dificuldade | Enter inicia | Esc volta", 170, 170);
        jogo.batch().end();
    }
}
