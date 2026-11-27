package br.unifor.missaomarte.gdx;

import br.unifor.missaomarte.dominio.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Tela gráfica por turnos; a partida continua sendo controlada pelo domínio da Fase 2. */
public final class GameScreen extends TelaBase {
    private static final int RAIO = 5;
    private static final float CELULA = 33f;
    private static final DateTimeFormatter DATA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private final String piloto;
    private final Dificuldade dificuldade;
    private final Limites limites = Limites.quadrado(RAIO);
    private final Partida partida;
    private final MapaGeometria geometria = new MapaGeometria(35, 75, CELULA, -RAIO, RAIO);
    private final List<String> mensagens = new ArrayList<>();
    private ResumoPartida resumo;
    private boolean vitoriaRegistrada;

    public GameScreen(MissaoMarteGame jogo, String piloto, Dificuldade dificuldade) {
        super(jogo);
        this.piloto = piloto;
        this.dificuldade = dificuldade;
        Missao missao = jogo.novoGerador().gerar(limites, dificuldade);
        this.partida = new Partida(piloto, dificuldade, missao, limites, jogo.random(), java.time.Clock.systemDefaultZone());
        mensagens.add("WASD/setas movem; E embarca; Q aborta.");
    }

    @Override public void show() {
        super.show();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (!partida.emAndamento()) {
                    if (keycode == Input.Keys.ENTER) {
                        if (partida.getEstado() == EstadoPartida.VITORIA) jogo.setScreen(new RankingScreen(jogo, resumo));
                        else jogo.setScreen(new MenuScreen(jogo));
                        return true;
                    }
                    if (keycode == Input.Keys.ESCAPE) { jogo.setScreen(new MenuScreen(jogo)); return true; }
                    return false;
                }
                Optional<Comando> comando = TecladoParaComando.converter(keycode);
                if (comando.isEmpty()) return false;
                mensagens.clear();
                for (Evento evento : partida.processar(comando.get())) mensagens.add(texto(evento));
                if (partida.getEstado() == EstadoPartida.ABORTADA) jogo.setScreen(new MenuScreen(jogo));
                else if (partida.getEstado() == EstadoPartida.VITORIA) registrarVitoria();
                return true;
            }
        });
    }

    private void registrarVitoria() {
        if (vitoriaRegistrada) return;
        vitoriaRegistrada = true;
        Ranking atual = jogo.repositorio().carregar();
        int resgatados = partida.getMissao().getNave().getPassageiros().size();
        resumo = new ResumoPartida(partida.getPontuacao(), partida.getMovimentos(), partida.getTempoDeJogoSegundos(), resgatados, atual.lider());
        if (partida.getPontuacao() > 0 && atual.qualificaParaTop(partida.getPontuacao())) {
            EntradaRanking entrada = new EntradaRanking(piloto, partida.getPontuacao(), dificuldade, resgatados,
                    LocalDateTime.now().format(DATA), partida.getTempoDeJogoSegundos());
            try { jogo.repositorio().salvar(atual.comNovaEntrada(entrada)); mensagens.add("Pontuacao adicionada ao ranking."); }
            catch (RuntimeException e) { mensagens.add("Nao foi possivel salvar o ranking."); }
        }
    }

    private String texto(Evento e) {
        switch (e.tipo()) {
            case PASSAGEIRO_EMBARCADO: return e.nome() + " embarcou: +" + e.valor() + " pontos.";
            case SEM_PASSAGEIRO_NA_POSICAO: return "Nao ha passageiro nesta celula.";
            case NAVE_CHEIA: return "A nave esta cheia.";
            case COLISAO: return "Colisao! Vidas restantes: " + e.valor();
            case NAVE_DESTRUIDA: return "Nave destruida! Game over.";
            case PONTUACAO_ZERADA: return "Pontuacao zerada! Game over.";
            case RETORNE_A_PLATAFORMA: return "Todos embarcados: retorne a plataforma L.";
            case MISSAO_CUMPRIDA: return "Missao cumprida! Pressione Enter para ver o ranking.";
            default: return "";
        }
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0.025f, 0.045f, 0.08f, 1f); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); prepararQuadro();
        desenharMapa();
        jogo.batch().begin(); jogo.fonte().setColor(Color.WHITE);
        Missao m = partida.getMissao(); Nave n = m.getNave();
        String estado = partida.getEstado() == EstadoPartida.VITORIA ? "VITORIA" : partida.getEstado() == EstadoPartida.DERROTA ? "GAME OVER" : "EM ANDAMENTO";
        int x = 440, y = 555, passo = 25;
        texto(x, y, "MISSAO MARTE"); y -= passo * 2;
        texto(x, y, "Piloto: " + piloto); y -= passo;
        texto(x, y, "Dificuldade: " + dificuldade.getRotulo()); y -= passo;
        texto(x, y, "Vidas: " + n.getVidas()); y -= passo;
        texto(x, y, "Pontos: " + partida.getPontuacao()); y -= passo;
        texto(x, y, "A bordo: " + n.getPassageiros().size() + "/" + n.getCapacidade()); y -= passo;
        texto(x, y, "Entregues: " + n.getPassageiros().size() + "/" + dificuldade.getQuantidadePassageiros()); y -= passo;
        texto(x, y, "Restantes no mapa: " + m.passageirosRestantes()); y -= passo;
        texto(x, y, "Movimentos: " + partida.getMovimentos()); y -= passo * 2;
        texto(x, y, "Estado: " + estado); y -= passo * 2;
        for (String msg : mensagens) { texto(x, y, msg); y -= passo; }
        y -= passo;
        jogo.fonte().setColor(Color.LIGHT_GRAY);
        texto(x, y, "Nave @  Passageiro P/E/T"); y -= passo;
        texto(x, y, "Asteroide #  Inimigo X  Base L");
        if (!partida.emAndamento()) {
            jogo.fonte().setColor(Color.GOLD);
            texto(440, 75, partida.getEstado() == EstadoPartida.VITORIA ? "Enter: ranking" : "Enter: menu");
        }
        jogo.batch().end();
    }

    private void desenharMapa() {
        ShapeRenderer s = jogo.formas(); float c = geometria.tamanhoCelula();
        s.begin(ShapeRenderer.ShapeType.Filled);
        for (int y = limites.minY(); y <= limites.maxY(); y++) for (int x = limites.minX(); x <= limites.maxX(); x++) {
            s.setColor(x == 0 && y == 0 ? new Color(0.12f, 0.25f, 0.22f, 1) : new Color(0.08f, 0.13f, 0.19f, 1));
            s.rect(geometria.xCanto(x), geometria.yCanto(y), c, c);
        }
        Missao m = partida.getMissao();
        for (Asteroide a : m.getAsteroides()) bloco(s, a.getX(), a.getY(), Color.GRAY);
        for (Inimigo i : m.getInimigos()) bloco(s, i.getX(), i.getY(), Color.RED);
        for (Passageiro p : m.getPassageiros()) bloco(s, p.getX(), p.getY(), cor(p.getTipo()));
        bloco(s, m.getNave().getX(), m.getNave().getY(), Color.CYAN);
        s.end();
        s.begin(ShapeRenderer.ShapeType.Line); s.setColor(new Color(0.28f, 0.38f, 0.48f, 1));
        for (int y = limites.minY(); y <= limites.maxY(); y++) for (int x = limites.minX(); x <= limites.maxX(); x++)
            s.rect(geometria.xCanto(x), geometria.yCanto(y), c, c);
        s.end();
        jogo.batch().begin();
        for (int y = limites.minY(); y <= limites.maxY(); y++) for (int x = limites.minX(); x <= limites.maxX(); x++) {
            char simbolo = simboloEm(m, x, y);
            if (simbolo != '.') jogo.fonte().draw(jogo.batch(), String.valueOf(simbolo), geometria.centroX(x)-4, geometria.centroY(y)+5);
        }
        jogo.batch().end();
    }

    private char simboloEm(Missao m, int x, int y) {
        if (m.getNave().estaEm(x, y)) return '@';
        for (Passageiro p : m.getPassageiros()) if (p.estaEm(x, y)) return p.getTipo() == TipoPassageiro.ENGENHEIRO ? 'E' : p.getTipo() == TipoPassageiro.ASTRONAUTA ? 'T' : 'P';
        for (Asteroide a : m.getAsteroides()) if (a.estaEm(x, y)) return '#';
        for (Inimigo i : m.getInimigos()) if (i.estaEm(x, y)) return 'X';
        if (x == Missao.POUSO_X && y == Missao.POUSO_Y) return 'L';
        return '.';
    }
    private void bloco(ShapeRenderer s, int x, int y, Color cor) { float c = geometria.tamanhoCelula(); s.setColor(cor); s.rect(geometria.xCanto(x)+3, geometria.yCanto(y)+3, c-6, c-6); }
    private Color cor(TipoPassageiro tipo) { switch (tipo) { case ENGENHEIRO: return Color.GREEN; case ASTRONAUTA: return Color.ORANGE; default: return Color.YELLOW; } }
    private void texto(float x, float y, String valor) { jogo.fonte().draw(jogo.batch(), valor, x, y); }
}

