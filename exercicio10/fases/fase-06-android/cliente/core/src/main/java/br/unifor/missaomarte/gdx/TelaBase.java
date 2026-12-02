package br.unifor.missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import br.unifor.missaomarte.gdx.recursos.Imagem;

/** Centraliza o registro do ciclo de vida das telas. */
abstract class TelaBase extends ScreenAdapter {
    protected final MissaoMarteGame jogo;
    protected TelaBase(MissaoMarteGame jogo) { this.jogo = jogo; }
    private void log(String evento) { if (Gdx.app != null) Gdx.app.log(getClass().getSimpleName(), evento); }
    @Override public void show() { log("show()"); }
    @Override public void resize(int width, int height) { log("resize(" + width + ", " + height + ")"); jogo.viewport().update(width, height, true); }
    @Override public void pause() { log("pause()"); }
    @Override public void resume() { log("resume()"); }
    @Override public void hide() { log("hide()"); if (Gdx.input != null) Gdx.input.setInputProcessor(null); }
    @Override public void dispose() { log("dispose()"); }
    protected void prepararQuadro() { jogo.prepararQuadro(); }

    /** Fundo espacial e molduras compartilhadas pelas telas do jogo. */
    protected void fundoEspacial() {
        Gdx.gl.glClearColor(0.012f, 0.025f, 0.055f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        prepararQuadro();
        jogo.batch().begin();
        jogo.batch().setColor(0.58f, 0.70f, 0.88f, 1f);
        jogo.batch().draw(jogo.recursos().quadro(Imagem.FUNDO), 0, 0, 800, 600);
        jogo.batch().setColor(Color.WHITE);
        jogo.batch().end();
    }

    protected void painel(float x, float y, float largura, float altura) {
        com.badlogic.gdx.graphics.glutils.ShapeRenderer formas = jogo.formas();
        formas.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Filled);
        formas.setColor(0.012f, 0.035f, 0.075f, 0.94f);
        formas.rect(x, y, largura, altura);
        formas.setColor(0.12f, 0.78f, 0.95f, 0.95f);
        formas.rect(x, y + altura - 3, largura, 3);
        formas.setColor(0.49f, 0.24f, 0.95f, 0.9f);
        formas.rect(x, y, largura, 2);
        formas.end();
        formas.begin(com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType.Line);
        formas.setColor(0.18f, 0.68f, 0.88f, 0.72f);
        formas.rect(x, y, largura, altura);
        formas.end();
    }

    protected void titulo(String principal, String subtitulo) {
        jogo.batch().begin();
        jogo.fonte().getData().setScale(2.0f);
        jogo.fonte().setColor(0.28f, 0.92f, 1f, 1f);
        jogo.fonte().draw(jogo.batch(), principal, 245, 505);
        jogo.fonte().getData().setScale(1f);
        jogo.fonte().setColor(0.63f, 0.76f, 0.91f, 1f);
        jogo.fonte().draw(jogo.batch(), subtitulo, 250, 475);
        jogo.batch().end();
    }
}
