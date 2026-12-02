package br.unifor.missaomarte.gdx;

import br.unifor.missaomarte.aplicacao.RepositorioRanking;
import br.unifor.missaomarte.aplicacao.ClienteServidor;
import br.unifor.missaomarte.aplicacao.SessaoRemota;
import br.unifor.missaomarte.dominio.GeradorDeMissao;
import br.unifor.missaomarte.gdx.audio.GerenciadorDeSom;
import br.unifor.missaomarte.gdx.recursos.Recursos;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.Random;

/** Composition root do jogo gráfico e proprietário dos recursos compartilhados. */
public final class MissaoMarteGame extends Game {
    private final RepositorioRanking repositorio;
    private final Random random;
    private final boolean semAudio;
    private final ClienteServidor servidor;
    private SessaoRemota sessao;
    private OrthographicCamera camera;
    private Viewport viewport;
    private SpriteBatch batch;
    private ShapeRenderer formas;
    private BitmapFont fonte;
    private Recursos recursos;
    private GerenciadorDeSom sons;

    public MissaoMarteGame(RepositorioRanking repositorio, Random random, boolean semAudio, String urlServidor) {
        this.repositorio = repositorio;
        this.random = random;
        this.semAudio = semAudio;
        this.servidor = new ClienteServidor(urlServidor);
    }

    @Override public void create() {
        recursos = new Recursos();
        recursos.carregar();
        sons = new GerenciadorDeSom(recursos, semAudio);
        camera = new OrthographicCamera();
        viewport = new FitViewport(800, 600, camera);
        batch = new SpriteBatch();
        formas = new ShapeRenderer();
        fonte = new BitmapFont();
        Gdx.app.log("MissaoMarte", "create(): janela 800x600");
        setScreen(new MenuScreen(this));
    }

    public void prepararQuadro() {
        viewport.apply();
        camera.update();
        batch.setProjectionMatrix(camera.combined);
        formas.setProjectionMatrix(camera.combined);
    }
    public SpriteBatch batch() { return batch; }
    public Recursos recursos() { return recursos; }
    public GerenciadorDeSom sons() { return sons; }
    public ShapeRenderer formas() { return formas; }
    public BitmapFont fonte() { return fonte; }
    public Viewport viewport() { return viewport; }
    public RepositorioRanking repositorio() { return repositorio; }
    public Random random() { return random; }
    public ClienteServidor servidor() { return servidor; }
    public SessaoRemota sessao() { return sessao; }
    public void sessao(SessaoRemota valor) { sessao = valor; }
    public GeradorDeMissao novoGerador() { return new GeradorDeMissao(random); }

    @Override public void dispose() {
        super.dispose();
        if (batch != null) batch.dispose();
        if (formas != null) formas.dispose();
        if (fonte != null) fonte.dispose();
        if (recursos != null) recursos.dispose();
        Gdx.app.log("MissaoMarte", "dispose()");
    }
}
