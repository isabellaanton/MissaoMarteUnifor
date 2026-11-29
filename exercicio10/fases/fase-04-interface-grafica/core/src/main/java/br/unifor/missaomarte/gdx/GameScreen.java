package br.unifor.missaomarte.gdx;

import br.unifor.missaomarte.dominio.*;
import br.unifor.missaomarte.gdx.recursos.Imagem;
import br.unifor.missaomarte.gdx.recursos.Som;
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
    private float tempoVisual;
    private float explosaoRestante;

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
        jogo.sons().retomar();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean keyDown(int keycode) {
                if (keycode == Input.Keys.M) { jogo.sons().alternarMudo(); return true; }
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
                List<Evento> eventos = partida.processar(comando.get());
                for (Evento evento : eventos) {
                    mensagens.add(texto(evento));
                    tocarSom(evento);
                    if (evento.tipo() == TipoEvento.COLISAO || evento.tipo() == TipoEvento.NAVE_DESTRUIDA) explosaoRestante = 0.42f;
                }
                if (partida.getEstado() == EstadoPartida.ABORTADA) jogo.setScreen(new MenuScreen(jogo));
                else if (partida.getEstado() == EstadoPartida.VITORIA) { registrarVitoria(); jogo.sons().tocar(Som.VITORIA); }
                else if (partida.getEstado() == EstadoPartida.DERROTA) jogo.sons().tocar(Som.DERROTA);
                return true;
            }
        });
    }

    private void tocarSom(Evento evento) {
        switch (evento.tipo()) {
            case PASSAGEIRO_EMBARCADO: jogo.sons().tocar(Som.EMBARCAR); break;
            case COLISAO: case NAVE_DESTRUIDA: jogo.sons().tocar(Som.COLISAO); break;
            case MISSAO_CUMPRIDA: jogo.sons().tocar(Som.ENTREGAR); break;
            case SEM_PASSAGEIRO_NA_POSICAO: case NAVE_CHEIA: jogo.sons().tocar(Som.SELECIONAR); break;
            default: jogo.sons().tocar(Som.MOVER);
        }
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
        tempoVisual += delta;
        explosaoRestante = Math.max(0f, explosaoRestante - delta);
        Gdx.gl.glClearColor(0.024f, 0.071f, 0.129f, 1f); Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT); prepararQuadro();
        jogo.batch().begin();
        jogo.batch().draw(jogo.recursos().quadro(Imagem.FUNDO), 0, 75, 800, 450);
        jogo.batch().end();
        desenharMapa();
        jogo.batch().begin(); jogo.fonte().setColor(Color.WHITE);
        Missao m = partida.getMissao(); Nave n = m.getNave();
        String estado = partida.getEstado() == EstadoPartida.VITORIA ? "VITORIA" : partida.getEstado() == EstadoPartida.DERROTA ? "GAME OVER" : "EM ANDAMENTO";
        int x = 440, y = 555, passo = 25;
        texto(x, y, "MISSAO MARTE"); y -= passo * 2;
        texto(x, y, "Piloto: " + piloto); y -= passo;
        texto(x, y, "Dificuldade: " + dificuldade.getRotulo()); y -= passo;
        texto(x, y, "VIDAS");
        for (int i = 0; i < 3; i++) jogo.batch().draw(jogo.recursos().quadro(i < n.getVidas() ? Imagem.VIDA : Imagem.VIDA_VAZIA), x + 67 + i * 27, y - 18, 22, 22);
        y -= passo;
        texto(x, y, "Pontos: " + partida.getPontuacao()); y -= passo;
        texto(x, y, "A BORDO");
        for (int i = 0; i < n.getCapacidade(); i++) jogo.batch().draw(jogo.recursos().quadro(i < n.getPassageiros().size() ? Imagem.PASSAGEIRO : Imagem.VAGA), x + 74 + i * 27, y - 18, 22, 22);
        texto(x + 180, y, n.getPassageiros().size() + "/" + n.getCapacidade()); y -= passo;
        texto(x, y, "Entregues: " + n.getPassageiros().size() + "/" + dificuldade.getQuantidadePassageiros()); y -= passo;
        texto(x, y, "No mapa: " + m.passageirosRestantes()); y -= passo;
        texto(x, y, "Movimentos: " + partida.getMovimentos()); y -= passo * 2;
        texto(x, y, "Estado: " + estado); y -= passo * 2;
        for (String msg : mensagens) { texto(x, y, msg); y -= passo; }
        y -= passo;
        jogo.fonte().setColor(Color.LIGHT_GRAY);
        texto(x, y, "WASD/setas mover | E embarcar"); y -= passo;
        texto(x, y, "Q/ESC sair | M som: " + (jogo.sons().mudo() ? "desligado" : "ligado"));
        if (!partida.emAndamento()) {
            jogo.fonte().setColor(Color.GOLD);
            texto(440, 75, partida.getEstado() == EstadoPartida.VITORIA ? "Enter: ranking" : "Enter: menu");
        }
        jogo.batch().end();
    }

    private void desenharMapa() {
        float c = geometria.tamanhoCelula(); Missao m = partida.getMissao(); Nave nave = m.getNave();
        jogo.batch().begin();
        for (int y = limites.minY(); y <= limites.maxY(); y++) for (int x = limites.minX(); x <= limites.maxX(); x++) {
            float px = geometria.xCanto(x), py = geometria.yCanto(y);
            jogo.batch().draw(jogo.recursos().quadro(Imagem.TERRENO), px, py, c, c);
        }
        jogo.batch().draw(jogo.recursos().quadro(Imagem.BASE, tempoVisual, 0.2f), geometria.xCanto(Missao.POUSO_X), geometria.yCanto(Missao.POUSO_Y), c, c);
        jogo.batch().draw(jogo.recursos().quadro(Imagem.BRILHO, tempoVisual, 0.22f), geometria.xCanto(Missao.POUSO_X), geometria.yCanto(Missao.POUSO_Y), c, c);
        for (Asteroide a : m.getAsteroides()) desenhar(Imagem.ASTEROIDE, a.getX(), a.getY(), c);
        for (Inimigo i : m.getInimigos()) jogo.batch().draw(jogo.recursos().quadro(Imagem.INIMIGO, tempoVisual, 0.35f), geometria.xCanto(i.getX()), geometria.yCanto(i.getY()), c, c);
        for (Passageiro p : m.getPassageiros()) desenhar(imagemPassageiro(p.getTipo()), p.getX(), p.getY(), c);
        float px = geometria.xCanto(nave.getX()), py = geometria.yCanto(nave.getY());
        jogo.batch().draw(jogo.recursos().quadro(Imagem.PROPULSOR, tempoVisual, 0.15f), px, py - 4, c, c);
        jogo.batch().draw(jogo.recursos().quadro(Imagem.NAVE), px, py, c, c);
        if (explosaoRestante > 0f) jogo.batch().draw(jogo.recursos().quadro(Imagem.EXPLOSAO, 0.42f - explosaoRestante, 0.07f), px - 7, py - 7, c + 14, c + 14);
        jogo.batch().end();
        ShapeRenderer formas = jogo.formas(); formas.begin(ShapeRenderer.ShapeType.Line); formas.setColor(new Color(0.18f, 0.12f, 0.1f, 0.55f));
        for (int y = limites.minY(); y <= limites.maxY(); y++) for (int x = limites.minX(); x <= limites.maxX(); x++) formas.rect(geometria.xCanto(x), geometria.yCanto(y), c, c);
        formas.end();
    }

    private Imagem imagemPassageiro(TipoPassageiro tipo) { switch (tipo) { case ENGENHEIRO: return Imagem.ENGENHEIRO; case ASTRONAUTA: return Imagem.ASTRONAUTA; default: return Imagem.PROFESSOR; } }
    private void desenhar(Imagem imagem, int x, int y, float tamanho) { jogo.batch().draw(jogo.recursos().quadro(imagem), geometria.xCanto(x), geometria.yCanto(y), tamanho, tamanho); }

    private char simboloEm(Missao m, int x, int y) {
        if (m.getNave().estaEm(x, y)) return '@';
        for (Passageiro p : m.getPassageiros()) if (p.estaEm(x, y)) return p.getTipo() == TipoPassageiro.ENGENHEIRO ? 'E' : p.getTipo() == TipoPassageiro.ASTRONAUTA ? 'T' : 'P';
        for (Asteroide a : m.getAsteroides()) if (a.estaEm(x, y)) return '#';
        for (Inimigo i : m.getInimigos()) if (i.estaEm(x, y)) return 'X';
        if (x == Missao.POUSO_X && y == Missao.POUSO_Y) return 'L';
        return '.';
    }
    private void texto(float x, float y, String valor) { jogo.fonte().draw(jogo.batch(), valor, x, y); }
}

