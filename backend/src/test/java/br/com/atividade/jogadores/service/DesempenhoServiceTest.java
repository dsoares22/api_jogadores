package br.com.atividade.jogadores.service;

import br.com.atividade.jogadores.model.Jogador;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class DesempenhoServiceTest {

    private final DesempenhoService desempenhoService = new DesempenhoService();

    private Jogador jogador(int gols, int partidas, boolean ativo) {
        return new Jogador(1L, "Teste", "Atacante", 25, gols, partidas, ativo);
    }

    @Test
    void classificaComoExcelenteQuandoMediaMaiorOuIgualAMeio() {
        Map<String, Object> resultado = desempenhoService.calcularDesempenho(jogador(5, 10, true));

        assertThat(resultado.get("mediaGolsPorPartida")).isEqualTo(0.5);
        assertThat(resultado.get("classificacao")).isEqualTo("Excelente");
        assertThat(resultado.get("aptoParaSerTitular")).isEqualTo(true);
    }

    @Test
    void classificaComoBomQuandoMediaEntreDoisDecimosEMeio() {
        Map<String, Object> resultado = desempenhoService.calcularDesempenho(jogador(2, 10, true));

        assertThat(resultado.get("classificacao")).isEqualTo("Bom");
    }

    @Test
    void classificaComoRegularQuandoMediaMenorQueDoisDecimos() {
        Map<String, Object> resultado = desempenhoService.calcularDesempenho(jogador(1, 10, true));

        assertThat(resultado.get("classificacao")).isEqualTo("Regular");
    }

    @Test
    void semPartidasRetornaMediaZeroENaoEstaApto() {
        Map<String, Object> resultado = desempenhoService.calcularDesempenho(jogador(0, 0, true));

        assertThat(resultado.get("mediaGolsPorPartida")).isEqualTo(0.0);
        assertThat(resultado.get("classificacao")).isEqualTo("Sem partidas suficientes");
        assertThat(resultado.get("aptoParaSerTitular")).isEqualTo(false);
    }

    @Test
    void jogadorInativoNaoEstaAptoMesmoComPartidasSuficientes() {
        Map<String, Object> resultado = desempenhoService.calcularDesempenho(jogador(10, 20, false));

        assertThat(resultado.get("aptoParaSerTitular")).isEqualTo(false);
    }

    @Test
    void jogadorComMenosDeCincoPartidasNaoEstaApto() {
        Map<String, Object> resultado = desempenhoService.calcularDesempenho(jogador(3, 4, true));

        assertThat(resultado.get("aptoParaSerTitular")).isEqualTo(false);
    }
}
