package br.unifor.missaomarte.servidor.partida;

import br.unifor.missaomarte.servidor.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "partidas", indexes = {
        @Index(name = "ix_partida_ranking", columnList = "resultado,pontuacao,duracao_segundos,criado_em"),
        @Index(name = "ix_partida_usuario_data", columnList = "usuario_id,criado_em")
})
public class Partida {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 12)
    private Dificuldade dificuldade;

    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 12)
    private Resultado resultado;

    @Column(nullable = false)
    private Integer pontuacao;

    @Column(name = "duracao_segundos", nullable = false)
    private Long duracaoSegundos;

    @Column(nullable = false)
    private Integer movimentos;

    @Column(name = "passageiros_resgatados", nullable = false)
    private Integer passageirosResgatados;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    protected Partida() { }

    public Partida(Usuario usuario, Dificuldade dificuldade, Resultado resultado, Integer pontuacao,
                   Long duracaoSegundos, Integer movimentos, Integer passageirosResgatados) {
        this.usuario = usuario;
        this.dificuldade = dificuldade;
        this.resultado = resultado;
        this.pontuacao = pontuacao;
        this.duracaoSegundos = duracaoSegundos;
        this.movimentos = movimentos;
        this.passageirosResgatados = passageirosResgatados;
        this.criadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Usuario getUsuario() { return usuario; }
    public Dificuldade getDificuldade() { return dificuldade; }
    public Resultado getResultado() { return resultado; }
    public Integer getPontuacao() { return pontuacao; }
    public Long getDuracaoSegundos() { return duracaoSegundos; }
    public Integer getMovimentos() { return movimentos; }
    public Integer getPassageirosResgatados() { return passageirosResgatados; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
