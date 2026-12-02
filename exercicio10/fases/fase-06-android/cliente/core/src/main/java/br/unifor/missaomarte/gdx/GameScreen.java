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
    private boolean partidaEnviando;
    private boolean partidaEnviada;
    private String avisoServidor = "";
    private final long inicioPartidaMillis = System.currentTimeMillis();
    private float tempoVisual;
    private float explosaoRestante;
    private Direcao direcaoNave = Direcao.CIMA;
    private int toqueX, toqueY;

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
                    if (keycode == Input.Keys.R && jogo.sessao() != null && !partidaEnviada && !partidaEnviando) { enviarPartida(); return true; }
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
                comando.get().direcao().ifPresent(direcao -> direcaoNave = direcao);
                mensagens.clear();
                List<Evento> eventos = partida.processar(comando.get());
                for (Evento evento : eventos) {
                    mensagens.add(texto(evento));
                    tocarSom(evento);
                    if (evento.tipo() == TipoEvento.COLISAO || evento.tipo() == TipoEvento.NAVE_DESTRUIDA) explosaoRestante = 0.42f;
                }
                if (partida.getEstado() == EstadoPartida.ABORTADA) jogo.setScreen(new MenuScreen(jogo));
                else if (partida.getEstado() == EstadoPartida.VITORIA) { registrarVitoria(); jogo.sons().tocar(Som.VITORIA); }
                else if (partida.getEstado() == EstadoPartida.DERROTA) { jogo.sons().tocar(Som.DERROTA); enviarPartida(); }
                return true;
            }
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                com.badlogic.gdx.math.Vector2 p = jogo.viewport().unproject(new com.badlogic.gdx.math.Vector2(x, y));
                toqueX = (int) p.x; toqueY = (int) p.y;
                if (!partida.emAndamento()) return keyDown(Input.Keys.ENTER);
                if (p.y < 85) {
                    if (p.x < 270) return keyDown(p.x < 70 ? Input.Keys.LEFT : p.x < 140 ? Input.Keys.UP : p.x < 205 ? Input.Keys.DOWN : Input.Keys.RIGHT);
                    if (p.x > 650) return keyDown(Input.Keys.E);
                    if (p.x > 500) return keyDown(Input.Keys.M);
                    return keyDown(Input.Keys.Q);
                }
                return true;
            }
            @Override public boolean touchUp(int x, int y, int pointer, int button) {
                com.badlogic.gdx.math.Vector2 p = jogo.viewport().unproject(new com.badlogic.gdx.math.Vector2(x, y));
                if (toqueY < 85) return true;
                float dx = p.x - toqueX, dy = p.y - toqueY;
                if (Math.max(Math.abs(dx), Math.abs(dy)) < 18) return false;
                return keyDown(Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? Input.Keys.RIGHT : Input.Keys.LEFT)
                        : (dy > 0 ? Input.Keys.UP : Input.Keys.DOWN));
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
        enviarPartida();
    }

    private void enviarPartida() {
        if (jogo.sessao() == null || partidaEnviada || partidaEnviando) return;
        partidaEnviando = true; avisoServidor = "Salvando partida no servidor...";
        long duracao = Math.max(0, (System.currentTimeMillis() - inicioPartidaMillis) / 1000);
        String resultado = partida.getEstado() == EstadoPartida.VITORIA ? "VITORIA" : "DERROTA";
        jogo.servidor().registrarPartida(jogo.sessao().token(), dificuldade.name(), resultado, partida.getPontuacao(),
                duracao, partida.getMovimentos(), partida.getMissao().getNave().getPassageiros().size(), (ok, corpo) -> {
                    Gdx.app.postRunnable(() -> {
                        partidaEnviando = false;
                        if (ok) { partidaEnviada = true; avisoServidor = "Partida salva no histórico global."; }
                        else avisoServidor = "Falha ao salvar. Pressione R para tentar novamente.";
                    });
                });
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
        fundoEspacial(); painel(418, 57, 365, 500);
        desenharMapa();
        jogo.batch().begin(); jogo.fonte().setColor(new Color(0.90f, 0.96f, 1f, 1f));
        Missao m = partida.getMissao(); Nave n = m.getNave();
        String estado = partida.getEstado() == EstadoPartida.VITORIA ? "VITORIA" : partida.getEstado() == EstadoPartida.DERROTA ? "GAME OVER" : "EM ANDAMENTO";
        int x = 440, y = 555, passo = 25;
        jogo.fonte().setColor(new Color(0.35f, 0.94f, 1f, 1f));
        texto(x, y, "FLIGHT DECK  //  MARS"); y -= passo * 2;
        jogo.fonte().setColor(new Color(0.63f, 0.77f, 0.91f, 1f));
        texto(x, y, "PILOTO  " + piloto); y -= passo;
        texto(x, y, "RISCO  " + dificuldade.getRotulo().toUpperCase()); y -= passo;
        texto(x, y, "VIDAS");
        for (int i = 0; i < 3; i++) jogo.batch().draw(jogo.recursos().quadro(i < n.getVidas() ? Imagem.VIDA : Imagem.VIDA_VAZIA), x + 67 + i * 27, y - 18, 22, 22);
        y -= passo;
        jogo.fonte().setColor(new Color(0.35f, 0.94f, 1f, 1f));
        texto(x, y, "PONTUACAO  " + partida.getPontuacao()); y -= passo;
        texto(x, y, "TRIPULACAO");
        for (int i = 0; i < n.getCapacidade(); i++) jogo.batch().draw(jogo.recursos().quadro(i < n.getPassageiros().size() ? Imagem.PASSAGEIRO : Imagem.VAGA), x + 74 + i * 27, y - 18, 22, 22);
        texto(x + 180, y, n.getPassageiros().size() + "/" + n.getCapacidade()); y -= passo;
        jogo.fonte().setColor(new Color(0.83f, 0.88f, 0.96f, 1f));
        texto(x, y, "RESGATADOS  " + n.getPassageiros().size() + "/" + dificuldade.getQuantidadePassageiros()); y -= passo;
        texto(x, y, "NO SETOR  " + m.passageirosRestantes()); y -= passo;
        texto(x, y, "MOVIMENTOS  " + partida.getMovimentos()); y -= passo * 2;
        jogo.fonte().setColor(partida.emAndamento() ? new Color(0.32f, 0.94f, 0.70f, 1f) : new Color(1f, 0.55f, 0.63f, 1f));
        texto(x, y, "STATUS  " + estado); y -= passo * 2;
        for (String msg : mensagens) { texto(x, y, msg); y -= passo; }
        if (!avisoServidor.isEmpty()) { jogo.fonte().setColor(Color.GOLD); texto(x, y, avisoServidor); y -= passo; }
        y -= passo;
        jogo.fonte().setColor(Color.LIGHT_GRAY);
        texto(x, y, "WASD / SETAS  mover   E  embarcar"); y -= passo;
        texto(x, y, jogo.sessao() != null && !partidaEnviada ? "R  reenviar resultado" : "Q / ESC  sair");
        texto(x, y - passo, "M  alternar audio");
        if (!partida.emAndamento()) {
            jogo.fonte().setColor(Color.GOLD);
            texto(440, 75, partida.getEstado() == EstadoPartida.VITORIA ? "Enter: ranking" : "Enter: menu");
        }
        jogo.batch().end();
        if (com.badlogic.gdx.Gdx.input.isPeripheralAvailable(com.badlogic.gdx.Input.Peripheral.MultitouchScreen)
                || Boolean.getBoolean("missaomarte.toque")) desenharIndicacoesToque();
    }

    private void desenharIndicacoesToque() {
        jogo.batch().begin();
        jogo.fonte().setColor(new Color(0.38f, 0.88f, 1f, 0.9f));
        jogo.fonte().draw(jogo.batch(), "◀   ▲   ▼   ▶", 42, 27);
        jogo.fonte().draw(jogo.batch(), "ABORTAR", 342, 27);
        jogo.fonte().draw(jogo.batch(), "SOM", 525, 27);
        jogo.fonte().draw(jogo.batch(), partida.emAndamento() ? "EMBARCAR" : "CONTINUAR", 654, 27);
        jogo.batch().end();
    }

    private void desenharMapa() {
        float c = geometria.tamanhoCelula(); Missao m = partida.getMissao(); Nave nave = m.getNave();
        jogo.batch().begin();
        jogo.batch().draw(jogo.recursos().quadro(Imagem.BASE, tempoVisual, 0.2f), geometria.xCanto(Missao.POUSO_X), geometria.yCanto(Missao.POUSO_Y), c, c);
        jogo.batch().draw(jogo.recursos().quadro(Imagem.BRILHO, tempoVisual, 0.22f), geometria.xCanto(Missao.POUSO_X), geometria.yCanto(Missao.POUSO_Y), c, c);
        for (Asteroide a : m.getAsteroides()) desenhar(Imagem.ASTEROIDE, a.getX(), a.getY(), c);
        for (Inimigo i : m.getInimigos()) jogo.batch().draw(jogo.recursos().quadro(Imagem.INIMIGO, tempoVisual, 0.35f), geometria.xCanto(i.getX()), geometria.yCanto(i.getY()), c, c);
        for (Passageiro p : m.getPassageiros()) desenhar(imagemPassageiro(p.getTipo()), p.getX(), p.getY(), c);
        float px = geometria.xCanto(nave.getX()), py = geometria.yCanto(nave.getY());
        float angulo = anguloDaNave();
        jogo.batch().draw(jogo.recursos().quadro(Imagem.PROPULSOR, tempoVisual, 0.15f), px, py - 4, c / 2, c / 2, c, c, 1, 1, angulo);
        jogo.batch().draw(jogo.recursos().quadro(Imagem.NAVE), px, py, c / 2, c / 2, c, c, 1, 1, angulo);
        if (explosaoRestante > 0f) jogo.batch().draw(jogo.recursos().quadro(Imagem.EXPLOSAO, 0.42f - explosaoRestante, 0.07f), px - 7, py - 7, c + 14, c + 14);
        jogo.batch().end();
        ShapeRenderer formas = jogo.formas(); formas.begin(ShapeRenderer.ShapeType.Line); formas.setColor(new Color(0.24f, 0.72f, 0.95f, 0.48f));
        for (int y = limites.minY(); y <= limites.maxY(); y++) for (int x = limites.minX(); x <= limites.maxX(); x++) formas.rect(geometria.xCanto(x), geometria.yCanto(y), c, c);
        formas.end();
    }

    private Imagem imagemPassageiro(TipoPassageiro tipo) { switch (tipo) { case ENGENHEIRO: return Imagem.ENGENHEIRO; case ASTRONAUTA: return Imagem.ASTRONAUTA; default: return Imagem.PROFESSOR; } }
    private void desenhar(Imagem imagem, int x, int y, float tamanho) { jogo.batch().draw(jogo.recursos().quadro(imagem), geometria.xCanto(x), geometria.yCanto(y), tamanho, tamanho); }
    private float anguloDaNave() { switch (direcaoNave) { case DIREITA: return -90; case BAIXO: return 180; case ESQUERDA: return 90; default: return 0; } }
    private void texto(float x, float y, String valor) { jogo.fonte().draw(jogo.batch(), valor, x, y); }
}
