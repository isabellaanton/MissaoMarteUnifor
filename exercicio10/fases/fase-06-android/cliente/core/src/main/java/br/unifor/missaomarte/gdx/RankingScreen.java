package br.unifor.missaomarte.gdx;

import br.unifor.missaomarte.dominio.EntradaRanking;
import br.unifor.missaomarte.dominio.Ranking;
import br.unifor.missaomarte.dominio.ResumoPartida;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import java.util.ArrayList;
import java.util.List;

/** Exibe ranking local de visitante ou dados globais/histórico autenticados. */
public final class RankingScreen extends TelaBase {
    private final ResumoPartida resumo;
    private final boolean historico;
    private Ranking rankingLocal;
    private final List<String> linhas = new ArrayList<>();
    private String aviso = "";

    public RankingScreen(MissaoMarteGame jogo, ResumoPartida resumo) { this(jogo, resumo, false); }
    public RankingScreen(MissaoMarteGame jogo, ResumoPartida resumo, boolean historico) {
        super(jogo); this.resumo = resumo; this.historico = historico;
    }

    @Override public void show() {
        super.show();
        if (jogo.sessao() == null) rankingLocal = jogo.repositorio().carregar();
        else carregarRemoto();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.ENTER || keycode == Input.Keys.ESCAPE) { jogo.setScreen(new MenuScreen(jogo)); return true; }
                return false;
            }
            @Override public boolean touchDown(int x, int y, int pointer, int button) { return keyDown(Input.Keys.ESCAPE); }
        });
    }

    private void carregarRemoto() {
        aviso = "Carregando...";
        if (historico) jogo.servidor().historico(jogo.sessao().token(), this::receberHistorico);
        else jogo.servidor().ranking(jogo.sessao().token(), this::receberRanking);
    }

    private void receberRanking(boolean ok, String corpo) {
        Gdx.app.postRunnable(() -> {
            if (!ok) { aviso = detalhe(corpo, "Não foi possível carregar o ranking global."); return; }
            try {
                linhas.clear(); JsonValue dados = new JsonReader().parse(corpo);
                int posicao = 1;
                for (JsonValue item : dados) {
                    linhas.add(posicao++ + ". " + item.getString("nome") + " — " + item.getInt("pontuacao")
                            + " pts | " + item.getLong("duracaoSegundos") + " s | " + item.getString("dificuldade"));
                }
                aviso = linhas.isEmpty() ? "Ainda não há vitórias registradas." : "";
            } catch (RuntimeException e) { aviso = "Resposta inválida do servidor."; }
        });
    }

    private void receberHistorico(boolean ok, String corpo) {
        Gdx.app.postRunnable(() -> {
            if (!ok) { aviso = detalhe(corpo, "Não foi possível carregar seu histórico."); return; }
            try {
                linhas.clear(); JsonValue dados = new JsonReader().parse(corpo).get("partidas");
                for (JsonValue item : dados) {
                    linhas.add(item.getString("criadaEm") + " | " + item.getString("resultado") + " | "
                            + item.getInt("pontuacao") + " pts | " + item.getString("dificuldade"));
                }
                aviso = linhas.isEmpty() ? "Você ainda não tem partidas registradas." : "";
            } catch (RuntimeException e) { aviso = "Resposta inválida do servidor."; }
        });
    }

    private String detalhe(String corpo, String padrao) {
        try { return new JsonReader().parse(corpo).getString("detail", padrao); }
        catch (RuntimeException e) { return padrao; }
    }

    @Override public void render(float delta) {
        fundoEspacial(); painel(70, 55, 660, 500);
        jogo.batch().begin(); jogo.fonte().setColor(Color.CYAN);
        String titulo = jogo.sessao() == null ? "RANKING LOCAL TOP 5" : historico ? "MEU HISTÓRICO" : "RANKING GLOBAL TOP 10";
        jogo.fonte().getData().setScale(1.65f);
        jogo.fonte().draw(jogo.batch(), titulo, 205, 510); jogo.fonte().getData().setScale(1f);
        jogo.fonte().setColor(new Color(0.55f, 0.76f, 0.90f, 1f));
        jogo.fonte().draw(jogo.batch(), "POSICAO     PILOTO / RESULTADO", 135, 465);
        jogo.fonte().setColor(Color.WHITE);
        int y = 425, pos = 1;
        if (jogo.sessao() == null && rankingLocal != null) {
            for (EntradaRanking entrada : rankingLocal.getEntradas()) {
                jogo.fonte().setColor(new Color(0.73f, 0.48f, 1f, 1f));
                jogo.fonte().draw(jogo.batch(), String.format("%02d", pos++), 140, y);
                jogo.fonte().setColor(Color.WHITE);
                jogo.fonte().draw(jogo.batch(), entrada.nome() + "   |   " + entrada.pontuacao() + " PTS   |   " + entrada.dificuldade().getRotulo(), 205, y); y -= 48;
            }
        } else {
            for (String linha : linhas) {
                jogo.fonte().setColor(new Color(0.73f, 0.48f, 1f, 1f)); jogo.fonte().draw(jogo.batch(), String.format("%02d", pos++), 140, y);
                jogo.fonte().setColor(Color.WHITE); jogo.fonte().draw(jogo.batch(), linha, 205, y); y -= 48;
            }
        }
        if (pos == 1 && linhas.isEmpty()) { jogo.fonte().setColor(Color.LIGHT_GRAY); jogo.fonte().draw(jogo.batch(), aviso, 160, y); }
        if (resumo != null) { y -= 30; jogo.fonte().setColor(Color.GOLD); jogo.fonte().draw(jogo.batch(), "Missão concluída: " + resumo.pontuacao() + " pontos, " + resumo.movimentos() + " movimentos, " + resumo.tempoSegundos() + " s", 105, y); }
        jogo.fonte().setColor(new Color(0.55f, 0.76f, 0.90f, 1f)); jogo.fonte().draw(jogo.batch(), "ENTER / ESC  VOLTAR AO MENU", 265, 82); jogo.batch().end();
    }
}
