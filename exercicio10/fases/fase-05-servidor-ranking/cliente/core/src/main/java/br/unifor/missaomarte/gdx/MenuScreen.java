package br.unifor.missaomarte.gdx;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import br.unifor.missaomarte.gdx.recursos.Imagem;

public final class MenuScreen extends TelaBase {
    private String aviso = "";
    public MenuScreen(MissaoMarteGame jogo) { super(jogo); }

    @Override public void show() {
        super.show();
        jogo.sons().retomar();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.M) { jogo.sons().alternarMudo(); return true; }
                switch (keycode) {
                    case Input.Keys.NUM_1: case Input.Keys.NUMPAD_1: jogo.setScreen(new NovaPartidaScreen(jogo)); return true;
                    case Input.Keys.NUM_2: case Input.Keys.NUMPAD_2:
                        jogo.setScreen(jogo.sessao() == null ? new RankingScreen(jogo, null) : new RankingScreen(jogo, null, false)); return true;
                    case Input.Keys.NUM_3: case Input.Keys.NUMPAD_3:
                        if (jogo.sessao() != null) { jogo.setScreen(new RankingScreen(jogo, null, true)); return true; }
                        try { jogo.repositorio().limpar(); aviso = "Ranking limpo."; }
                        catch (RuntimeException e) { aviso = "Nao foi possivel limpar o ranking."; }
                        return true;
                    case Input.Keys.NUM_4: case Input.Keys.NUMPAD_4:
                        if (jogo.sessao() == null) jogo.setScreen(new ContaScreen(jogo));
                        else { jogo.sessao(null); aviso = "Sessao encerrada."; }
                        return true;
                    case Input.Keys.NUM_5: case Input.Keys.NUMPAD_5:
                        Gdx.app.exit();
                        return true;
                    default: return false;
                }
            }
        });
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0.024f, 0.071f, 0.129f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        prepararQuadro();
        SpriteBatch batch = jogo.batch(); batch.begin();
        batch.draw(jogo.recursos().quadro(Imagem.FUNDO), 0, 75, 800, 450);
        jogo.fonte().setColor(new Color(0, 0, 0, 0.72f));
        jogo.fonte().draw(batch, "MISSAO MARTE", 282, 480);
        jogo.fonte().getData().setScale(1.5f);
        jogo.fonte().setColor(Color.CYAN);
        jogo.fonte().draw(batch, "MISSAO MARTE", 285, 475);
        jogo.fonte().getData().setScale(1f); jogo.fonte().setColor(Color.WHITE);
        boolean autenticado = jogo.sessao() != null;
        jogo.fonte().draw(batch, "1  Nova partida", 320, 390);
        jogo.fonte().draw(batch, autenticado ? "2  Ranking global" : "2  Ranking local", 320, 350);
        jogo.fonte().draw(batch, autenticado ? "3  Historico de partidas" : "3  Limpar ranking local", 320, 310);
        if (autenticado) jogo.fonte().draw(batch, "4  Sair da conta", 320, 270);
        else jogo.fonte().draw(batch, "4  Entrar / criar conta", 320, 270);
        jogo.fonte().draw(batch, autenticado ? "5  Sair do jogo" : "5  Sair", 320, 230);
        jogo.fonte().setColor(Color.LIGHT_GRAY);
        jogo.fonte().draw(batch, aviso, 320, 190);
        jogo.fonte().draw(batch, "M  Som: " + (jogo.sons().mudo() ? "desligado" : "ligado"), 320, 180);
        batch.end();
    }
}
