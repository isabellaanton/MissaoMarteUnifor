package br.unifor.missaomarte.aplicacao;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.net.HttpRequestBuilder;
import java.util.function.BiConsumer;

/** Cliente HTTP assíncrono: não bloqueia o ciclo de renderização do libGDX. */
public final class ClienteServidor {
    private final String baseUrl;

    public ClienteServidor(String baseUrl) {
        this.baseUrl = baseUrl == null || baseUrl.trim().isEmpty() ? "http://127.0.0.1:8080" : baseUrl.replaceAll("/+$", "");
    }

    public String baseUrl() { return baseUrl; }

    public void testarConexao(BiConsumer<Boolean, String> retorno) {
        enviar(Net.HttpMethods.GET, "/api/saude", null, null, retorno);
    }

    public void cadastrar(String nome, String senha, BiConsumer<Boolean, String> retorno) {
        enviar(Net.HttpMethods.POST, "/api/usuarios", "{\"nome\":" + json(nome) + ",\"senha\":" + json(senha) + "}", null, retorno);
    }

    public void login(String nome, String senha, BiConsumer<Boolean, String> retorno) {
        enviar(Net.HttpMethods.POST, "/api/auth/login", "{\"nome\":" + json(nome) + ",\"senha\":" + json(senha) + "}", null, retorno);
    }

    public void registrarPartida(String token, String dificuldade, String resultado, int pontuacao,
                                 long duracao, int movimentos, int passageiros,
                                 BiConsumer<Boolean, String> retorno) {
        String body = "{\"dificuldade\":" + json(dificuldade) + ",\"resultado\":" + json(resultado)
                + ",\"pontuacao\":" + pontuacao + ",\"duracaoSegundos\":" + duracao
                + ",\"movimentos\":" + movimentos + ",\"passageirosResgatados\":" + passageiros + "}";
        enviar(Net.HttpMethods.POST, "/api/partidas", body, token, retorno);
    }

    public void ranking(String token, BiConsumer<Boolean, String> retorno) {
        enviar(Net.HttpMethods.GET, "/api/ranking", null, token, retorno);
    }

    public void historico(String token, BiConsumer<Boolean, String> retorno) {
        enviar(Net.HttpMethods.GET, "/api/partidas/minhas", null, token, retorno);
    }

    private void enviar(String metodo, String caminho, String corpo, String token,
                        BiConsumer<Boolean, String> retorno) {
        HttpRequestBuilder builder = new HttpRequestBuilder();
        Net.HttpRequest request = builder.newRequest().method(metodo).url(baseUrl + caminho)
                .header("Accept", "application/json").header("Content-Type", "application/json").build();
        if (corpo != null) request.setContent(corpo);
        if (token != null) request.setHeader("Authorization", "Bearer " + token);
        Gdx.net.sendHttpRequest(request, new Net.HttpResponseListener() {
            @Override public void handleHttpResponse(Net.HttpResponse response) {
                int status = response.getStatus().getStatusCode();
                String texto = response.getResultAsString();
                retorno.accept(status >= 200 && status < 300, texto == null ? "" : texto);
            }
            @Override public void failed(Throwable causa) { retorno.accept(false, "Não foi possível conectar ao servidor."); }
            @Override public void cancelled() { retorno.accept(false, "Requisição cancelada."); }
        });
    }

    private static String json(String texto) {
        StringBuilder resultado = new StringBuilder("\"");
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (c == '"' || c == '\\') resultado.append('\\');
            if (c == '\n') resultado.append("\\n"); else if (c == '\r') resultado.append("\\r"); else resultado.append(c);
        }
        return resultado.append('"').toString();
    }
}
