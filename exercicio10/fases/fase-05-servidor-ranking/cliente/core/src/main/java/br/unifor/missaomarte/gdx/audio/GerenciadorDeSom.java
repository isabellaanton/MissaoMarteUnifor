package br.unifor.missaomarte.gdx.audio;
import br.unifor.missaomarte.gdx.recursos.Recursos;
import br.unifor.missaomarte.gdx.recursos.Som;
import com.badlogic.gdx.audio.Music;
public final class GerenciadorDeSom {
 private final Recursos recursos; private boolean mudo;
 public GerenciadorDeSom(Recursos recursos,boolean mudo){this.recursos=recursos;this.mudo=mudo;}
 public void tocar(Som som){if(!mudo&&!som.musica()) recursos.som(som).play(som.volume());}
 public void retomar(){Music m=recursos.musica();m.setLooping(true);m.setVolume(mudo?0:Som.MUSICA.volume());if(!mudo&&!m.isPlaying())m.play();}
 public void pausar(){recursos.musica().pause();}
 public boolean alternarMudo(){mudo=!mudo;Music m=recursos.musica();if(mudo)m.pause();else retomar();return mudo;}
 public boolean mudo(){return mudo;}
}
