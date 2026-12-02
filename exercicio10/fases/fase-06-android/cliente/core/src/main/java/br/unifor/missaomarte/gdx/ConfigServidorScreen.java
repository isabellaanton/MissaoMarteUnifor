package br.unifor.missaomarte.gdx;

import br.unifor.missaomarte.aplicacao.servidor.EnderecoDoServidor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;

/** Permite configurar o servidor do ranking e testar a conectividade. */
public final class ConfigServidorScreen extends TelaBase {
    private String endereco;
    private String aviso = "Enter salva | F5 testa | F6 restaura o padrão | Esc volta";
    private boolean testando;

    public ConfigServidorScreen(MissaoMarteGame jogo) { super(jogo); endereco = jogo.servidor().baseUrl(); }

    @Override public void show() {
        super.show();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean keyDown(int tecla) {
                if (tecla == Input.Keys.ESCAPE) { jogo.setScreen(new MenuScreen(jogo)); return true; }
                if (tecla == Input.Keys.ENTER) { salvar(); return true; }
                if (tecla == Input.Keys.F5) { testar(); return true; }
                if (tecla == Input.Keys.F6) { jogo.restaurarServidorPadrao(); endereco = jogo.servidorPadrao(); aviso = "Endereço padrão restaurado."; return true; }
                if (tecla == Input.Keys.BACKSPACE && !endereco.isEmpty()) { endereco = endereco.substring(0, endereco.length() - 1); return true; }
                return false;
            }
            @Override public boolean keyTyped(char c) {
                if (Character.isLetterOrDigit(c) || ":/.?-_".indexOf(c) >= 0) { if (endereco.length() < 180) endereco += c; return true; }
                return false;
            }
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                float wy = jogo.viewport().unproject(new com.badlogic.gdx.math.Vector2(x, y)).y;
                if (wy > 315 && wy < 380) {
                    Gdx.input.getTextInput(new Input.TextInputListener() {
                        @Override public void input(String texto) { endereco = texto; }
                        @Override public void canceled() { }
                    }, "Servidor", endereco, "URL http(s)"); return true;
                }
                if (wy > 130 && wy < 180) {
                    if (jogo.viewport().unproject(new com.badlogic.gdx.math.Vector2(x, y)).x < 400) salvar(); else testar();
                    return true;
                }
                if (wy < 110) { jogo.setScreen(new MenuScreen(jogo)); return true; }
                return false;
            }
        });
    }

    private void salvar() {
        try { jogo.configurarServidor(new EnderecoDoServidor(endereco).valor()); aviso = "Servidor salvo: " + jogo.servidor().baseUrl(); }
        catch (IllegalArgumentException erro) { aviso = erro.getMessage(); }
    }

    private void testar() {
        try {
            jogo.configurarServidor(new EnderecoDoServidor(endereco).valor());
            testando = true; aviso = "Testando /api/saude...";
            jogo.servidor().testarConexao((ok, resposta) -> Gdx.app.postRunnable(() -> {
                testando = false;
                aviso = ok ? "Conexão com o servidor estabelecida." : "Sem conexão. Confira endereço, rede e servidor.";
            }));
        } catch (IllegalArgumentException erro) { aviso = erro.getMessage(); }
    }

    @Override public void render(float delta) {
        fundoEspacial(); painel(100, 105, 600, 405); titulo("CENTRO DE REDE", "CONFIGURACAO DO SERVIDOR GLOBAL");
        jogo.batch().begin(); jogo.fonte().setColor(new Color(0.60f, 0.78f, 0.92f, 1f));
        jogo.fonte().draw(jogo.batch(), "ENDERECO HTTP / HTTPS", 155, 390);
        jogo.fonte().setColor(Color.WHITE); jogo.fonte().draw(jogo.batch(), "[ " + endereco + "_ ]", 155, 350);
        jogo.fonte().setColor(new Color(0.55f, 0.76f, 0.90f, 1f));
        jogo.fonte().draw(jogo.batch(), "Ex.: http://10.0.2.2:8080 (emulador)", 155, 300);
        jogo.fonte().draw(jogo.batch(), "Ex.: http://192.168.0.10:8080 (mesmo Wi-Fi)", 155, 270);
        jogo.fonte().setColor(testando ? Color.GOLD : new Color(0.73f, 0.48f, 1f, 1f));
        jogo.fonte().draw(jogo.batch(), aviso, 155, 215);
        jogo.fonte().setColor(Color.CYAN); jogo.fonte().draw(jogo.batch(), "[ SALVAR ]       [ TESTAR CONEXAO ]", 205, 150);
        jogo.fonte().setColor(Color.LIGHT_GRAY); jogo.fonte().draw(jogo.batch(), "F6 restaurar padrao     TOQUE AQUI PARA VOLTAR", 190, 90);
        jogo.batch().end();
    }
}
