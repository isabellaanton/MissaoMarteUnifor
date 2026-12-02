package br.unifor.missaomarte.gdx;

import br.unifor.missaomarte.aplicacao.SessaoRemota;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;

/** Cadastro e login pelo teclado, sem guardar a senha após a autenticação. */
public final class ContaScreen extends TelaBase {
    private final StringBuilder nome = new StringBuilder();
    private final StringBuilder senha = new StringBuilder();
    private boolean campoSenha;
    private boolean cadastro;
    private boolean aguardando;
    private String aviso = "Nome e senha; Tab alterna campo, C alterna cadastro/login.";

    public ContaScreen(MissaoMarteGame jogo) { super(jogo); }

    @Override public void show() {
        super.show();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean keyDown(int key) {
                if (key == Input.Keys.ESCAPE) { jogo.setScreen(new MenuScreen(jogo)); return true; }
                if (key == Input.Keys.TAB) { campoSenha = !campoSenha; return true; }
                if (key == Input.Keys.C) { cadastro = !cadastro; aviso = cadastro ? "Cadastro: escolha um nome e senha de 8 a 72 caracteres." : "Entre com seu nome e senha."; return true; }
                if (key == Input.Keys.BACKSPACE) { StringBuilder atual = campoSenha ? senha : nome; if (atual.length() > 0) atual.deleteCharAt(atual.length() - 1); return true; }
                if (key == Input.Keys.ENTER && !aguardando) { enviar(); return true; }
                return false;
            }
            @Override public boolean keyTyped(char c) {
                if (Character.isISOControl(c)) return false;
                StringBuilder atual = campoSenha ? senha : nome;
                if (atual.length() < (campoSenha ? 72 : 20)) atual.append(c);
                return true;
            }
        });
    }

    private void enviar() {
        String piloto = nome.toString().trim(), segredo = senha.toString();
        if (piloto.isEmpty() || segredo.isEmpty()) { aviso = "Preencha o nome e a senha."; return; }
        aguardando = true; aviso = cadastro ? "Criando conta..." : "Entrando...";
        if (cadastro) jogo.servidor().cadastrar(piloto, segredo, (ok, resposta) -> Gdx.app.postRunnable(() -> {
            if (!ok) { aguardando = false; aviso = mensagem(resposta, "Não foi possível criar a conta."); return; }
            autenticar(piloto, segredo, true);
        }));
        else autenticar(piloto, segredo, false);
    }

    private void autenticar(String piloto, String segredo, boolean contaCriada) {
        jogo.servidor().login(piloto, segredo, (ok, resposta) -> Gdx.app.postRunnable(() -> {
            aguardando = false;
            if (!ok) { aviso = mensagem(resposta, contaCriada ? "Conta criada; faça login." : "Nome ou senha inválidos."); senha.setLength(0); return; }
            try {
                JsonValue json = new JsonReader().parse(resposta);
                String token = json.getString("token");
                String nomeServidor = json.get("usuario").getString("nome");
                jogo.sessao(new SessaoRemota(token, nomeServidor));
                jogo.setScreen(new MenuScreen(jogo));
            } catch (RuntimeException erro) { aviso = "Resposta inválida do servidor."; senha.setLength(0); }
        }));
    }

    private String mensagem(String json, String padrao) {
        try { return new JsonReader().parse(json).getString("detail", padrao); }
        catch (RuntimeException erro) { return padrao; }
    }

    @Override public void render(float delta) {
        fundoEspacial(); painel(150, 105, 500, 405);
        jogo.batch().begin(); jogo.fonte().setColor(new Color(0.35f, 0.94f, 1f, 1f));
        jogo.fonte().getData().setScale(1.8f);
        jogo.fonte().draw(jogo.batch(), cadastro ? "NOVA IDENTIDADE" : "ACESSO DA TRIPULACAO", 205, 455);
        jogo.fonte().getData().setScale(1f);
        jogo.fonte().setColor(new Color(0.60f, 0.78f, 0.92f, 1f));
        jogo.fonte().draw(jogo.batch(), "IDENTIFICACAO", 220, 375);
        jogo.fonte().setColor(Color.WHITE);
        jogo.fonte().draw(jogo.batch(), "[ " + nome + (campoSenha ? "" : "_") + " ]", 220, 345);
        jogo.fonte().setColor(new Color(0.60f, 0.78f, 0.92f, 1f));
        jogo.fonte().draw(jogo.batch(), "CHAVE DE ACESSO", 220, 295);
        jogo.fonte().setColor(Color.WHITE);
        jogo.fonte().draw(jogo.batch(), "[ " + "*".repeat(senha.length()) + (campoSenha ? "_" : "") + " ]", 220, 265);
        jogo.fonte().setColor(new Color(0.73f, 0.48f, 1f, 1f));
        jogo.fonte().draw(jogo.batch(), aguardando ? "CONECTANDO AO CENTRO DE COMANDO..." : aviso, 185, 205);
        jogo.fonte().setColor(Color.LIGHT_GRAY);
        jogo.fonte().draw(jogo.batch(), "TAB campo   C alternar modo   ENTER confirmar   ESC voltar", 160, 145);
        jogo.batch().end();
    }
}
