package br.unifor.missaomarte.lwjgl3;

import br.unifor.missaomarte.aplicacao.RepositorioRanking;
import br.unifor.missaomarte.gdx.MissaoMarteGame;
import br.unifor.missaomarte.infraestrutura.RankingJsonRepository;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import java.nio.file.Path;
import java.util.Random;

/** Launcher desktop e ponto de composição das dependências concretas. */
public final class Lwjgl3Launcher {
    private Lwjgl3Launcher() { }
    public static void main(String[] args) {
        RepositorioRanking ranking = new RankingJsonRepository(Path.of("ranking.json"));
        long semente = Long.getLong("missaomarte.semente", System.nanoTime());
        boolean semAudio = Boolean.getBoolean("missaomarte.semaudio");
        String servidor = System.getProperty("missaomarte.servidor", "http://127.0.0.1:8080");
        MissaoMarteGame jogo = new MissaoMarteGame(ranking, new Random(semente), semAudio, servidor);
        Lwjgl3ApplicationConfiguration config = new Lwjgl3ApplicationConfiguration();
        config.setTitle("Missao Marte Unifor");
        config.setWindowedMode(800, 600);
        config.useVsync(true);
        config.setForegroundFPS(60);
        new Lwjgl3Application(jogo, config);
    }
}
