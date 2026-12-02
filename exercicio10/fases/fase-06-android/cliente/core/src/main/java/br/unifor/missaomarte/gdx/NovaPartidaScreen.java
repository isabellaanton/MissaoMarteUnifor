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
            @Override public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                com.badlogic.gdx.math.Vector2 p = jogo.viewport().unproject(new com.badlogic.gdx.math.Vector2(screenX, screenY));
                if (p.y > 315 && p.y < 370 && jogo.sessao() == null) {
                    Gdx.input.getTextInput(new Input.TextInputListener() {
                        @Override public void input(String texto) { piloto.setLength(0); piloto.append(texto, 0, Math.min(texto.length(), 24)); }
                        @Override public void canceled() { }
                    }, "Piloto", piloto.toString(), "Nome do jogador"); return true;
                }
                if (p.y > 225 && p.y < 280) return keyDown(p.x < 400 ? Input.Keys.LEFT : Input.Keys.RIGHT);
                if (p.y < 180 && p.y > 125) return keyDown(Input.Keys.ENTER);
                if (p.y < 125) return keyDown(Input.Keys.ESCAPE);
                return false;
            }
        });
    }

    @Override public void render(float delta) {
        fundoEspacial(); painel(150, 105, 500, 405);
        jogo.batch().begin(); jogo.fonte().setColor(new Color(0.35f, 0.94f, 1f, 1f));
        jogo.fonte().getData().setScale(1.8f);
        jogo.fonte().draw(jogo.batch(), "PREPARAR MISSAO", 270, 455);
        jogo.fonte().getData().setScale(1f);
        jogo.fonte().setColor(new Color(0.60f, 0.78f, 0.92f, 1f));
        jogo.fonte().draw(jogo.batch(), "PILOTO", 220, 375);
        jogo.fonte().setColor(Color.WHITE);
        jogo.fonte().draw(jogo.batch(), jogo.sessao() == null ? "[ " + piloto + "_ ]" : "[ " + piloto + " ]", 220, 345);
        jogo.fonte().setColor(new Color(0.60f, 0.78f, 0.92f, 1f));
        jogo.fonte().draw(jogo.batch(), "NIVEL DE RISCO", 220, 290);
        jogo.fonte().setColor(new Color(0.73f, 0.48f, 1f, 1f));
        jogo.fonte().draw(jogo.batch(), "<   " + niveis[nivel].getRotulo().toUpperCase() + "   >", 220, 258);
        jogo.fonte().setColor(Color.LIGHT_GRAY); jogo.fonte().draw(jogo.batch(), aviso, 220, 205);
        jogo.fonte().draw(jogo.batch(), "← / → selecionar     ENTER iniciar     ESC voltar", 175, 145);
        jogo.batch().end();
    }
}
