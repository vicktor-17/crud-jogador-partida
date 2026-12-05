package br.edu.poo.m0038.model;

import java.time.LocalDate;
import java.util.Set;

public class Partida {

    public static final Set<String> RESULTADOS = Set.of("VITORIA", "DERROTA", "EMPATE");

    private int id;
    private int jogadorId;
    private String jogadorNome; // preenchido apenas nas consultas com JOIN
    private String jogo;
    private int pontuacao;
    private String resultado;
    private LocalDate dataPartida;

    public Partida() {
    }

    public Partida(int jogadorId, String jogo, int pontuacao, String resultado, LocalDate dataPartida) {
        this.jogadorId = jogadorId;
        this.jogo = jogo;
        this.pontuacao = pontuacao;
        this.resultado = resultado;
        this.dataPartida = dataPartida;
    }

    // Validações básicas: lança erro se algum dado estiver inválido
    public void validar() {
        if (jogadorId <= 0) {
            throw new IllegalArgumentException("Jogador inválido.");
        }
        if (jogo == null || jogo.trim().length() < 2 || jogo.trim().length() > 100) {
            throw new IllegalArgumentException("O nome do jogo deve ter entre 2 e 100 caracteres.");
        }
        if (pontuacao < 0) {
            throw new IllegalArgumentException("A pontuação não pode ser negativa.");
        }
        if (resultado == null || !RESULTADOS.contains(resultado)) {
            throw new IllegalArgumentException("Resultado deve ser VITORIA, DERROTA ou EMPATE.");
        }
        if (dataPartida == null) {
            throw new IllegalArgumentException("A data da partida é obrigatória.");
        }
        if (dataPartida.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("A data da partida não pode ser futura.");
        }
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getJogadorId() {
        return jogadorId;
    }

    public void setJogadorId(int jogadorId) {
        this.jogadorId = jogadorId;
    }

    public String getJogadorNome() {
        return jogadorNome;
    }

    public void setJogadorNome(String jogadorNome) {
        this.jogadorNome = jogadorNome;
    }

    public String getJogo() {
        return jogo;
    }

    public void setJogo(String jogo) {
        this.jogo = jogo;
    }

    public int getPontuacao() {
        return pontuacao;
    }

    public void setPontuacao(int pontuacao) {
        this.pontuacao = pontuacao;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public LocalDate getDataPartida() {
        return dataPartida;
    }

    public void setDataPartida(LocalDate dataPartida) {
        this.dataPartida = dataPartida;
    }
}
