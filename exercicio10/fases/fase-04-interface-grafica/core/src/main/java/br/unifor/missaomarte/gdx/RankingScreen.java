package br.unifor.missaomarte.gdx;

import br.unifor.missaomarte.dominio.EntradaRanking;
import br.unifor.missaomarte.dominio.Ranking;
import br.unifor.missaomarte.dominio.ResumoPartida;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;

public final class RankingScreen extends TelaBase {
    private final ResumoPartida resumo;
    private Ranking ranking;
    public RankingScreen(MissaoMarteGame jogo, ResumoPartida resumo) { super(jogo); this.resumo = resumo; }

    @Override public void show() {
        super.show(); ranking = jogo.repositorio().carregar();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ENTER || keycode == Input.Keys.ESCAPE) { jogo.setScreen(new MenuScreen(jogo)); return true; }
                return false;
            }
        });
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0.035f, 0.07f, 0.13f, 1f); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); prepararQuadro();
        jogo.batch().begin(); jogo.fonte().setColor(Color.CYAN); jogo.fonte().draw(jogo.batch(), "RANKING TOP 5", 300, 540);
        jogo.fonte().setColor(Color.WHITE);
        int y = 480, pos = 1;
        for (EntradaRanking entrada : ranking.getEntradas()) {
            jogo.fonte().draw(jogo.batch(), pos + ". " + entrada.nome() + " - " + entrada.pontuacao() + " pts (" + entrada.dificuldade().getRotulo() + ")", 180, y);
            y -= 34; pos++;
        }
        if (pos == 1) jogo.fonte().draw(jogo.batch(), "Ainda nao ha pontuacoes.", 285, y);
        if (resumo != null) {
            y -= 35; jogo.fonte().setColor(Color.GOLD);
            jogo.fonte().draw(jogo.batch(), "Missao concluida: " + resumo.pontuacao() + " pontos, " + resumo.movimentos() + " movimentos, " + resumo.tempoSegundos() + " s", 105, y);
        }
        jogo.fonte().setColor(Color.LIGHT_GRAY); jogo.fonte().draw(jogo.batch(), "Enter ou Esc: menu", 310, 70);
        jogo.batch().end();
    }
}
