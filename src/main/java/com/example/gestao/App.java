package com.example.gestao;

import com.example.gestao.config.DataSourceFactory;
import com.example.gestao.config.DatabaseInitializer;
import com.example.gestao.domain.Perfil;
import com.example.gestao.domain.StatusProjeto;
import com.example.gestao.domain.UsuarioEquipe;
import com.example.gestao.dto.AdicionarMembroEquipeRequest;
import com.example.gestao.dto.CriarEquipeRequest;
import com.example.gestao.dto.CriarProjetoRequest;
import com.example.gestao.dto.CriarUsuarioRequest;
import com.example.gestao.dto.VincularEquipeProjetoRequest;
import com.example.gestao.exception.BusinessException;
import com.example.gestao.repository.EquipeRepository;
import com.example.gestao.repository.ProjetoEquipeRepository;
import com.example.gestao.repository.ProjetoRepository;
import com.example.gestao.repository.UsuarioEquipeRepository;
import com.example.gestao.repository.UsuarioRepository;
import com.example.gestao.service.EquipeService;
import com.example.gestao.service.ProjetoService;
import com.example.gestao.service.UsuarioService;

import javax.sql.DataSource;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

public class App {
    public static void main(String[] args) {
        DataSource dataSource = DataSourceFactory.createInMemoryDataSource();
        Path basePath = Paths.get("").toAbsolutePath();
        DatabaseInitializer.runScript(dataSource, basePath.resolve("sql/schema.sql"));
        DatabaseInitializer.runScript(dataSource, basePath.resolve("sql/data.sql"));

        UsuarioRepository usuarioRepository = new UsuarioRepository(dataSource);
        EquipeRepository equipeRepository = new EquipeRepository(dataSource);
        ProjetoRepository projetoRepository = new ProjetoRepository(dataSource, usuarioRepository);
        UsuarioEquipeRepository usuarioEquipeRepository = new UsuarioEquipeRepository(dataSource, usuarioRepository, equipeRepository);
        ProjetoEquipeRepository projetoEquipeRepository = new ProjetoEquipeRepository(dataSource, projetoRepository, equipeRepository);

        UsuarioService usuarioService = new UsuarioService(usuarioRepository);
        EquipeService equipeService = new EquipeService(equipeRepository, usuarioRepository, usuarioEquipeRepository);
        ProjetoService projetoService = new ProjetoService(projetoRepository, usuarioRepository, equipeRepository, projetoEquipeRepository);

        try {
            System.out.println("=== Cadastro de usuário ===");
            CriarUsuarioRequest novoUsuario = new CriarUsuarioRequest(
                    "Diego Matos",
                    "45678901234",
                    "diego@example.com",
                    "Analista QA",
                    Perfil.COLABORADOR,
                    "diego",
                    "senhaSegura"
            );
            usuarioService.criarUsuario(novoUsuario);
            System.out.println("Usuário Diego cadastrado com sucesso.\n");

            System.out.println("=== Cadastro de equipe ===");
            var equipe = equipeService.criarEquipe(new CriarEquipeRequest("Equipe QA", "Responsável por testes"));
            System.out.printf("Equipe %s cadastrada (id=%d).%n%n", equipe.getNome(), equipe.getId());

            System.out.println("=== Cadastro de projeto ===");
            CriarProjetoRequest novoProjeto = new CriarProjetoRequest(
                    "Portal Clientes",
                    "Portal web para clientes corporativos",
                    LocalDate.of(2024, 3, 1),
                    LocalDate.of(2024, 9, 30),
                    StatusProjeto.PLANEJADO,
                    2L
            );
            var projeto = projetoService.criarProjeto(novoProjeto, 1L);
            System.out.printf("Projeto %s cadastrado (id=%d).%n%n", projeto.getNome(), projeto.getId());

            System.out.println("=== Vincular equipe ao projeto ===");
            VincularEquipeProjetoRequest vinculo = new VincularEquipeProjetoRequest(
                    projeto.getId(),
                    equipe.getId(),
                    1L,
                    LocalDate.of(2024, 3, 5)
            );
            projetoService.vincularEquipeAoProjeto(vinculo);
            System.out.println("Equipe QA vinculada ao projeto Portal Clientes.\n");

            System.out.println("=== Adicionar membro à equipe ===");
            AdicionarMembroEquipeRequest adicionarMembro = new AdicionarMembroEquipeRequest(
                    equipe.getId(),
                    4L,
                    1L
            );
            equipeService.adicionarMembro(adicionarMembro);
            System.out.println("Diego adicionado à Equipe QA.\n");

            System.out.println("=== Membros da equipe QA ===");
            List<UsuarioEquipe> membros = equipeService.listarMembros(equipe.getId());
            membros.forEach(m -> System.out.printf("- %s (perfil: %s)\n", m.getUsuario().getNomeCompleto(), m.getUsuario().getPerfil()));
        } catch (BusinessException ex) {
            System.err.println("Erro de negócio: " + ex.getMessage());
        }
    }
}
