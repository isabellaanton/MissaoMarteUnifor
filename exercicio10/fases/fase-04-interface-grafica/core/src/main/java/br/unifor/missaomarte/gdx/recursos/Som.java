package br.unifor.missaomarte.gdx.recursos;
public enum Som {
 MOVER("sons/mover.wav",0.45f,false), SELECIONAR("sons/selecionar.wav",0.65f,false), EMBARCAR("sons/embarcar.wav",0.8f,false),
 ENTREGAR("sons/entregar.wav",0.8f,false), COLISAO("sons/colisao.wav",0.9f,false), VITORIA("sons/vitoria.wav",0.9f,false),
 DERROTA("sons/derrota.wav",0.9f,false), MUSICA("sons/musica.wav",0.3f,true);
 private final String caminho; private final float volume; private final boolean musica;
 Som(String caminho,float volume,boolean musica){this.caminho=caminho;this.volume=volume;this.musica=musica;}
 public String caminho(){return caminho;} public float volume(){return volume;} public boolean musica(){return musica;}
}
