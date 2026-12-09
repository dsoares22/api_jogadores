package br.com.atividade.jogadores.service;

import br.com.atividade.jogadores.model.Jogador;
import br.com.atividade.jogadores.repository.JogadorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JogadorServiceTest {

    /** Repositório em memória: evita depender de banco de dados nos testes. */
    static class RepositorioFalso extends JogadorRepository {
        final List<Jogador> jogadores = new ArrayList<>();

        RepositorioFalso() {
            super(null);
        }

        @Override
        public List<Jogador> listarTodos() {
            return jogadores;
        }

        @Override
        public Jogador cadastrar(Jogador jogador) {
            jogador.setId((long) jogadores.size() + 1);
            jogadores.add(jogador);
            return jogador;
        }
    }

    private RepositorioFalso repositorio;
    private JogadorService jogadorService;

    @BeforeEach
    void setUp() {
        repositorio = new RepositorioFalso();
        jogadorService = new JogadorService(repositorio);
    }

    private Jogador jogadorValido() {
        return new Jogador(null, "Teste", "Goleiro", 30, 0, 10, true);
    }

    @Test
    void cadastraJogadorValido() {
        Jogador salvo = jogadorService.cadastrar(jogadorValido());

        assertThat(salvo.getId()).isEqualTo(1L);
        assertThat(repositorio.jogadores).hasSize(1);
    }

    @Test
    void rejeitaJogadorSemNome() {
        Jogador jogador = jogadorValido();
        jogador.setNome("  ");

        assertThatThrownBy(() -> jogadorService.cadastrar(jogador))
                .isInstanceOf(ResponseStatusException.class)
                .extracting(e -> ((ResponseStatusException) e).getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(repositorio.jogadores).isEmpty();
    }

    @Test
    void rejeitaNumeroDeCamisaForaDoIntervalo() {
        Jogador jogador = jogadorValido();
        jogador.setNumeroCamisa(100);

        assertThatThrownBy(() -> jogadorService.cadastrar(jogador))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void listarAtivosFiltraJogadoresInativos() {
        Jogador ativo = jogadorValido();
        Jogador inativo = jogadorValido();
        inativo.setAtivo(false);
        repositorio.jogadores.add(ativo);
        repositorio.jogadores.add(inativo);

        assertThat(jogadorService.listarAtivos()).containsExactly(ativo);
    }
}
