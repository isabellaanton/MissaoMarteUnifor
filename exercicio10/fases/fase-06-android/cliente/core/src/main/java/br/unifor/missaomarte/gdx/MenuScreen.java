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
                    case Input.Keys.NUM_6: case Input.Keys.NUMPAD_6:
                        jogo.setScreen(new ConfigServidorScreen(jogo)); return true;
                    default: return false;
                }
            }
            @Override public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                com.badlogic.gdx.math.Vector2 p = jogo.viewport().unproject(new com.badlogic.gdx.math.Vector2(screenX, screenY));
                if (p.y > 383) return keyDown(Input.Keys.NUM_1);
                if (p.y > 329) return keyDown(Input.Keys.NUM_2);
                if (p.y > 275) return keyDown(Input.Keys.NUM_3);
                if (p.y > 221) return keyDown(Input.Keys.NUM_4);
                if (p.y > 167) return keyDown(Input.Keys.NUM_5);
                if (p.y > 105) return keyDown(Input.Keys.NUM_6);
                if (p.y < 85) return keyDown(Input.Keys.M);
                return false;
            }
        });
    }

    @Override public void render(float delta) {
        fundoEspacial(); painel(190, 48, 420, 500);
        SpriteBatch batch = jogo.batch(); batch.begin();
        jogo.fonte().getData().setScale(2.2f);
        jogo.fonte().setColor(new Color(0.35f, 0.94f, 1f, 1f));
        jogo.fonte().draw(batch, "MARTE // 2049", 265, 495);
        jogo.fonte().getData().setScale(1f);
        jogo.fonte().setColor(new Color(0.58f, 0.72f, 0.88f, 1f));
        jogo.fonte().draw(batch, "CENTRO DE COMANDO  •  UNIFOR", 273, 462);
        boolean autenticado = jogo.sessao() != null;
        String[] opcoes = {"NOVA MISSAO", autenticado ? "RANKING GLOBAL" : "RANKING LOCAL",
                autenticado ? "HISTORICO DE VOOS" : "LIMPAR RANKING LOCAL",
                autenticado ? "SAIR DA CONTA" : "ENTRAR / CRIAR CONTA", "ENCERRAR JOGO", "CONFIGURAR SERVIDOR"};
        int[] teclas = {1, 2, 3, 4, 5, 6};
        for (int i = 0; i < opcoes.length; i++) {
            float y = 410 - i * 54;
            jogo.fonte().setColor(i == 0 ? new Color(0.30f, 0.94f, 1f, 1f) : Color.WHITE);
            jogo.fonte().draw(batch, "0" + teclas[i], 265, y);
            jogo.fonte().setColor(new Color(0.08f, 0.65f, 0.84f, 1f));
            jogo.fonte().draw(batch, ">", 305, y);
            jogo.fonte().setColor(Color.WHITE);
            jogo.fonte().draw(batch, opcoes[i], 330, y);
        }
        jogo.fonte().setColor(new Color(0.70f, 0.47f, 1f, 1f));
        jogo.fonte().draw(batch, aviso, 245, 90);
        jogo.fonte().setColor(new Color(0.59f, 0.72f, 0.84f, 1f));
        jogo.fonte().draw(batch, "M  AUDIO " + (jogo.sons().mudo() ? "OFF" : "ON"), 330, 65);
        batch.end();
    }
}
