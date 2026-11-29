package br.unifor.missaomarte.gdx.recursos;

public enum Imagem {
 FUNDO("imagens/fundo-estrelado-isabela.png",960,540,1), TERRENO("imagens/terreno-isabela.png",48,48,1),
 NAVE("imagens/nave-jogadora-isabela.png",48,48,1), PROPULSOR("imagens/propulsor.png",48,48,4), BASE("imagens/base.png",48,48,4),
 ASTEROIDE("imagens/asteroide-isabela.png",48,48,1), INIMIGO("imagens/inimigo-isabela.png",48,48,1),
 PROFESSOR("imagens/passageiro-astronauta-1-isabela.png",48,48,1), ENGENHEIRO("imagens/passageiro-astronauta-2-isabela.png",48,48,1), ASTRONAUTA("imagens/passageiro-astronauta-3-isabela.png",48,48,1),
 DESCONHECIDO("imagens/desconhecido.png",48,48,1), EXPLOSAO("imagens/explosao.png",48,48,6), BRILHO("imagens/brilho.png",48,48,5),
 VIDA("imagens/icone_vida.png",24,24,1), VIDA_VAZIA("imagens/icone_vida_vazia.png",24,24,1), PASSAGEIRO("imagens/icone_passageiro.png",24,24,1), VAGA("imagens/icone_vaga.png",24,24,1);
 private final String caminho; private final int largura,altura,quadros;
 Imagem(String caminho,int largura,int altura,int quadros){this.caminho=caminho;this.largura=largura;this.altura=altura;this.quadros=quadros;}
 public String caminho(){return caminho;} public int largura(){return largura;} public int altura(){return altura;} public int quadros(){return quadros;}
}
