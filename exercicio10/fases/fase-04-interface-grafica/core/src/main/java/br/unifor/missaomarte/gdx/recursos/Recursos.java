package br.unifor.missaomarte.gdx.recursos;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import java.util.EnumMap;
import java.util.Map;

public final class Recursos implements Disposable {
 private final AssetManager assets=new AssetManager();
 private final Map<Imagem,TextureRegion[]> quadros=new EnumMap<>(Imagem.class);
 public void carregar(){
  for(Imagem i:Imagem.values()) assets.load(i.caminho(),Texture.class);
  for(Som s:Som.values()) {
   if(s.musica()) assets.load(s.caminho(),Music.class);
   else assets.load(s.caminho(),Sound.class);
  }
  assets.finishLoading();
  for(Imagem i:Imagem.values()){
   Texture t=assets.get(i.caminho(),Texture.class); t.setFilter(Texture.TextureFilter.Linear,Texture.TextureFilter.Linear);
   if(i.quadros()>1) quadros.put(i,TextureRegion.split(t,i.largura(),i.altura())[0]); else quadros.put(i,new TextureRegion[]{new TextureRegion(t)});
  }
 }
 public TextureRegion quadro(Imagem i){return quadros.get(i)[0];}
 public TextureRegion quadro(Imagem i,float tempo,float duracao){return new Animation<>(duracao,quadros.get(i)).getKeyFrame(tempo,true);}
 public Animation<TextureRegion> animacao(Imagem i,float duracao){return new Animation<>(duracao,quadros.get(i));}
 public Animation<TextureRegion> animacaoPropulsor(){return animacao(Imagem.PROPULSOR,0.08f);}
 public Animation<TextureRegion> animacaoBase(){return animacao(Imagem.BASE,0.2f);}
 public Animation<TextureRegion> animacaoExplosao(){return animacao(Imagem.EXPLOSAO,0.07f);}
 public Animation<TextureRegion> animacaoBrilho(){return animacao(Imagem.BRILHO,0.1f);}
 public Sound som(Som s){return assets.get(s.caminho(),Sound.class);}
 public Music musica(){return assets.get(Som.MUSICA.caminho(),Music.class);}
 @Override public void dispose(){assets.dispose();}
}
