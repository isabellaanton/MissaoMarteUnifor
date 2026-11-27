package br.unifor.missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;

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
}
