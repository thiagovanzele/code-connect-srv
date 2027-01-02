package br.com.code_connect.config;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import br.com.code_connect.dto.CommentResponse;
import br.com.code_connect.dto.CreateCommentRequest;
import br.com.code_connect.dto.CreatePostRequest;
import br.com.code_connect.model.Role;
import br.com.code_connect.model.User;
import br.com.code_connect.service.CommentService;
import br.com.code_connect.service.PostService;
import br.com.code_connect.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** Dados de exemplo, gravados só quando não há nenhum post. */
@Slf4j
@Component
@Order(3)
@ConditionalOnProperty("app.seed.enabled")
@RequiredArgsConstructor
public class SeedInitializer implements ApplicationRunner {

	private static final String BROKEN_IMAGE = "https://example.com/imagem-inexistente.png";

	private final UserService userService;

	private final PostService postService;

	private final CommentService commentService;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (postService.hasPosts()) {
			return;
		}
		List<User> users = List.of(
				user("Júlio Silva", "julio.silva@example.com"),
				user("Márcia Souza", "marcia.souza@example.com"),
				user("Gabriel Luz", "gabriel.luz@example.com"),
				user("Marcela Lins", "marcela.lins@example.com"),
				user("Ana Ribeiro", "ana.ribeiro@example.com"),
				user("Rafael Costa", "rafael.costa@example.com"));

		List<CreatePostRequest> posts = posts();
		Instant now = Instant.now();
		List<Long> postIds = new ArrayList<>();
		for (int index = 0; index < posts.size(); index++) {
			// Um post a cada 45 horas, o que cobre os últimos 30 dias
			Instant createdAt = now.minus(Duration.ofHours(1 + index * 45L));
			Long postId = postService.create(users.get(index % users.size()), posts.get(index), createdAt).id();
			postIds.add(postId);

			int likes = (index * 3 + 2) % 7;
			for (int like = 0; like < likes; like++) {
				postService.like(postId, users.get(like).getId());
			}
			int shares = (index * 5) % 4;
			for (int share = 0; share < shares; share++) {
				postService.share(postId);
			}
		}
		comments(postIds, users);
		log.info("Dados de exemplo criados.");
	}

	private User user(String name, String email) {
		// Senha aleatória, para não deixar contas com senha conhecida
		return userService.findByEmail(email)
				.orElseGet(() -> userService.create(name, email, UUID.randomUUID().toString(), Role.USUARIO));
	}

	private void comments(List<Long> postIds, List<User> users) {
		CommentResponse question = comment(postIds.get(0), users.get(1),
				"Quanto tempo você levou para finalizar esse projeto?", null);
		CommentResponse answer = comment(postIds.get(0), users.get(0),
				"Até que foi rápido, uns 3 dias!", question.id());
		comment(postIds.get(0), users.get(1), "Muito bom, vou testar aqui.", answer.id());
		comment(postIds.get(0), users.get(2), "Ficou muito bonito o resultado!", null);

		CommentResponse hooks = comment(postIds.get(1), users.get(3),
				"Você usou alguma biblioteca para os formulários?", null);
		comment(postIds.get(1), users.get(1), "Não, só os hooks do próprio React.", hooks.id());

		comment(postIds.get(2), users.get(4), "Acessibilidade é sempre bem-vinda. Parabéns!", null);

		CommentResponse query = comment(postIds.get(4), users.get(5),
				"Testou o desempenho com muitos registros?", null);
		comment(postIds.get(4), users.get(4), "Sim, com o índice ficou em poucos milissegundos.", query.id());

		comment(postIds.get(7), users.get(0), "Salvei para usar no meu próximo layout.", null);
	}

	private CommentResponse comment(Long postId, User author, String content, Long parentId) {
		return commentService.create(postId, author.getId(), new CreateCommentRequest(content, parentId));
	}

	private List<CreatePostRequest> posts() {
		return List.of(
				post("Portfólio em React com tema escuro",
						"Um portfólio responsivo feito com React, com alternância de tema e animações leves.",
						"""
								function ThemeToggle() {
								  const [dark, setDark] = useState(true);
								  useEffect(() => {
								    document.body.classList.toggle('dark', dark);
								  }, [dark]);
								  return <button onClick={() => setDark(!dark)}>Trocar tema</button>;
								}""",
						cover(1), "React", "Front-end", "CSS"),
				post("Formulário de cadastro com hooks",
						"Validação de campos em tempo real usando apenas os hooks do React.",
						"""
								const [email, setEmail] = useState('');
								const error = email && !email.includes('@') ? 'Informe um email válido.' : '';""",
						cover(2), "React", "Front-end"),
				post("Guia rápido de acessibilidade na web",
						"Boas práticas de contraste, foco visível e leitores de tela que aplico nas minhas publicações.",
						"""
								<button type="button" aria-label="Fechar janela">
								  <svg aria-hidden="true">...</svg>
								</button>""",
						cover(3), "Acessibilidade", "Front-end", "HTML"),
				post("Lista de tarefas com Angular Signals",
						"Estado reativo sem complicação usando signals e componentes standalone.",
						"""
								tasks = signal<Task[]>([]);
								pending = computed(() => this.tasks().filter((task) => !task.done).length);""",
						cover(4), "Angular", "TypeScript", "Front-end"),
				post("Busca textual no PostgreSQL",
						"Como usar tsvector e índice GIN para pesquisar sem depender de outro serviço.",
						"""
								create index idx_posts_search on posts using gin (search_vector);

								select title from posts
								where search_vector @@ plainto_tsquery('portuguese', 'publicação');""",
						null, "SQL", "PostgreSQL", "Back-end"),
				post("API REST com Spring Boot",
						"Camadas bem separadas, DTOs como records e erros no formato ProblemDetail.",
						"""
								@RestController
								@RequestMapping("/api/tags")
								public class TagController {

								    @GetMapping
								    public List<String> findMostUsed() {
								        return tagService.findMostUsed();
								    }
								}""",
						cover(5), "Java", "Spring", "Back-end"),
				post("Autenticação com JWT no Spring Security",
						"Login stateless com token assinado e rotas protegidas por perfil de acesso.",
						"""
								http.sessionManagement(session ->
								        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));""",
						null, "Java", "Spring", "Segurança"),
				post("Layout de cards com CSS Grid",
						"Uma grade que passa de duas colunas para uma sem precisar de várias media queries.",
						"""
								.feed {
								  display: grid;
								  grid-template-columns: repeat(auto-fit, minmax(min(100%, 486px), 1fr));
								  gap: 24px;
								}""",
						cover(6), "CSS", "Front-end"),
				post("Consumindo APIs com fetch e async/await",
						"Tratamento de erros e cancelamento de requisições antigas com AbortController.",
						"""
								const controller = new AbortController();
								const response = await fetch('/api/posts', { signal: controller.signal });
								if (!response.ok) throw new Error('Falha ao carregar');""",
						cover(7), "JavaScript", "Front-end"),
				post("Records e pattern matching no Java 21",
						"Menos código repetitivo para modelar dados e decidir o que fazer com cada tipo.",
						"""
								String describe(Shape shape) {
								    return switch (shape) {
								        case Circle(double radius) -> "Círculo de raio " + radius;
								        case Square(double side) -> "Quadrado de lado " + side;
								    };
								}""",
						BROKEN_IMAGE, "Java", "Back-end"),
				post("Componentes acessíveis em React",
						"Um modal que prende o foco e fecha com a tecla Esc.",
						"""
								useEffect(() => {
								  const close = (event) => event.key === 'Escape' && onClose();
								  window.addEventListener('keydown', close);
								  return () => window.removeEventListener('keydown', close);
								}, [onClose]);""",
						cover(8), "React", "Acessibilidade", "Front-end"),
				post("Dockerizando uma aplicação Java",
						"Imagem em dois estágios para compilar com Maven e rodar só com o JRE.",
						"""
								FROM eclipse-temurin:21-jre
								WORKDIR /app
								COPY --from=build /app/target/*.jar app.jar
								ENTRYPOINT ["java", "-jar", "app.jar"]""",
						null, "Docker", "Java", "DevOps"),
				post("Animações suaves com CSS",
						"Transições que respeitam a preferência de quem pede menos movimento.",
						"""
								@media (prefers-reduced-motion: no-preference) {
								  .card { transition: transform 200ms ease; }
								}""",
						cover(9), "CSS", "Acessibilidade"),
				post("Consultas sem N+1 com JPA",
						"Use join fetch e agregações para carregar a página inteira em poucas consultas.",
						"""
								@Query("select p from Post p join fetch p.author where p.id in :ids")
								List<Post> findAllWithAuthor(List<Long> ids);""",
						cover(1), "Java", "Spring", "SQL"),
				post("Rotas com lazy loading no Angular",
						"Carregue cada funcionalidade apenas quando a pessoa chegar nela.",
						"""
								{
								  path: 'feed',
								  loadComponent: () => import('./feed-page').then((m) => m.FeedPage),
								}""",
						cover(2), "Angular", "Front-end"),
				post("Primeiros passos com Git",
						"Os comandos do dia a dia para versionar um projeto e escrever boas mensagens de commit.",
						null, null, "Git", "Iniciantes"));
	}

	private CreatePostRequest post(String title, String description, String code, String thumbnailUrl,
			String... tags) {
		return new CreatePostRequest(title, description, code, thumbnailUrl, List.of(tags));
	}

	private String cover(int number) {
		return "/assets/posts/capa-" + number + ".jpg";
	}

}
