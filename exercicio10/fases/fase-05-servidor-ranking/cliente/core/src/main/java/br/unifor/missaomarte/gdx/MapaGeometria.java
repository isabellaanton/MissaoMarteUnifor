package br.unifor.missaomarte.gdx;

/** Posicionamento de células do mapa no eixo cartesiano do libGDX. */
public final class MapaGeometria {
    private final float origemX;
    private final float origemY;
    private final float celula;
    private final int minimoX;
    private final int maximoY;

    public MapaGeometria(float origemX, float origemY, float celula, int minimoX, int maximoY) {
        this.origemX = origemX;
        this.origemY = origemY;
        this.celula = celula;
        this.minimoX = minimoX;
        this.maximoY = maximoY;
    }

    public float xCanto(int x) { return origemX + (x - minimoX) * celula; }
    public float yCanto(int y) { return origemY + (maximoY - y) * celula; }
    public float centroX(int x) { return xCanto(x) + celula / 2f; }
    public float centroY(int y) { return yCanto(y) + celula / 2f; }
    public float tamanhoCelula() { return celula; }
}
