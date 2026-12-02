package br.unifor.missaomarte.aplicacao.servidor;

public interface RepositorioConfiguracaoServidor {
    String carregar(String padrao);
    void salvar(String endereco);
    void restaurar();
}
