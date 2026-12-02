package br.unifor.missaomarte.android;

import br.unifor.missaomarte.aplicacao.RepositorioRanking;
import br.unifor.missaomarte.gdx.MissaoMarteGame;
import br.unifor.missaomarte.infraestrutura.RankingJsonRepository;
import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import java.nio.file.Paths;
import java.util.Random;

/** Inicializador Android; utiliza o mesmo jogo e domínio do aplicativo desktop. */
public final class AndroidLauncher extends AndroidApplication {
    @Override protected void onCreate(android.os.Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
        config.useImmersiveMode = true;
        config.useAccelerometer = false;
        config.useCompass = false;
        RepositorioRanking ranking = new RankingJsonRepository(Paths.get(getFilesDir().getAbsolutePath(), "ranking.json"));
        long seed = Long.getLong("missaomarte.semente", System.nanoTime());
        boolean semAudio = Boolean.getBoolean("missaomarte.semaudio");
        String servidor = getPreferences(MODE_PRIVATE).getString("servidor", BuildConfig.SERVIDOR_PADRAO);
        initialize(new MissaoMarteGame(ranking, new Random(seed), semAudio, servidor), config);
    }
}
