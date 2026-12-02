package br.unifor.missaomarte.gdx.plataforma;

import br.unifor.missaomarte.aplicacao.servidor.RepositorioConfiguracaoServidor;
import br.unifor.missaomarte.aplicacao.servidor.EnderecoDoServidor;
import com.badlogic.gdx.Preferences;

public final class PreferenciasConfiguracaoServidor implements RepositorioConfiguracaoServidor {
    private static final String CHAVE = "endereco-servidor";
    private final Preferences preferencias;

    public PreferenciasConfiguracaoServidor() { preferencias = Plataforma.preferencias("missaomarte-configuracao"); }
    @Override public String carregar(String padrao) {
        try { return new EnderecoDoServidor(preferencias.getString(CHAVE, padrao)).valor(); }
        catch (IllegalArgumentException ignorada) { return padrao; }
    }
    @Override public void salvar(String endereco) { preferencias.putString(CHAVE, new EnderecoDoServidor(endereco).valor()).flush(); }
    @Override public void restaurar() { preferencias.remove(CHAVE); preferencias.flush(); }
}
