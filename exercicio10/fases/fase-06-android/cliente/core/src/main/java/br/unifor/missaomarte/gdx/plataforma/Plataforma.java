package br.unifor.missaomarte.gdx.plataforma;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;

/** Pequena camada de integração que funciona em desktop e Android. */
public final class Plataforma {
    private Plataforma() { }
    public static boolean toqueAtivo() {
        return Boolean.getBoolean("missaomarte.toque") || (Gdx.input != null && Gdx.input.isPeripheralAvailable(Input.Peripheral.MultitouchScreen));
    }
    public static String valor(String chave, String padrao) {
        return Gdx.app == null ? padrao : Gdx.app.getPreferences("missao-marte").getString(chave, padrao);
    }
    public static Preferences preferencias(String nome) { return Gdx.app.getPreferences(nome); }
    public static void salvar(String chave, String valor) {
        if (Gdx.app != null) Gdx.app.getPreferences("missao-marte").putString(chave, valor).flush();
    }
    public static void limpar(String chave) {
        if (Gdx.app != null) {
            Preferences preferencias = Gdx.app.getPreferences("missao-marte-configuracao");
            preferencias.remove(chave);
            preferencias.flush();
        }
    }
    public static void texto(String titulo, String texto, Input.TextInputListener listener) {
        if (Gdx.input != null) Gdx.input.getTextInput(listener, titulo, texto, "");
    }
}
