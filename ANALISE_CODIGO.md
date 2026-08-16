# Code Review — Sistema de Usuários (Java)
**Revisor:** perspectiva de eng. sênior · **Escopo:** `src/Main.java`, `src/Usuario.java` (100% do repo)

---

## 1. Veredito rápido

| Critério | Nota (0-10) | Comentário |
|---|---|---|
| Corretude funcional | 8 | O CRUD básico funciona, sem crashes óbvios |
| Design/Arquitetura | 2 | Zero separação de camadas, tudo em `main()` |
| Legibilidade | 6 | Nomes bons em pt-BR, mas método `main` é um monstro |
| Robustez/validação | 6 | Validação de input existe e é decente (raro em iniciantes) |
| Testabilidade | 0 | Impossível testar sem refatorar — tudo é `static` amarrado a `Scanner`/`System.in` |
| Persistência | 0 | Dados somem ao fechar o programa (`ArrayList` em memória) |
| Produção-ready | 1 | É um exercício de aprendizado, não um sistema |

**Nível do autor:** **Júnior avançado / fim de curso introdutório.** Não é iniciante total — a validação de nome/email/idade com regex e loop de retry, o uso de `Iterator.remove()` em vez de `ConcurrentModificationException`, e a extração de métodos privados (`lerInteiro`, `exibirUsuario`) mostram que a pessoa já apanhou de alguns erros clássicos e aprendeu. Mas a ausência total de classes de domínio além de um POJO anêmico, a lógica de negócio inteira dentro de `main`, e o zero de testes/persistência indicam quem ainda não passou por um projeto real em equipe.

---

## 2. É código gerado por IA?

**Não, isto tem cheiro de código humano escrito manualmente**, com poucas ressalvas:

- Sinais **contra** IA: inconsistência de indentação em `Usuario.java` (getters com 4 espaços, setters com 0 — `setNome`/`setEmail`/`setIdade` colados na margem, ver linhas 31-41). Um LLM não erra formatação assim; humano copiou/colou e não rodou o formatter.
- Comentário solto e informal `// descarta a entrada inválida` e `// limpa o \n restante do buffer` — comentários de quem estava debugando o clássico bug do `Scanner.nextInt()` + `nextLine()`, não texto gerado.
- Estrutura repetitiva do `switch` (casos 1-5 quase idênticos, sem abstração de "buscar usuário por ID") é típica de quem está copiando o padrão do caso anterior e ajustando na mão — um LLM tende a já extrair esse helper de cara.
- Regex de nome (`[A-Za-zÀ-ÿ' -]+`) e de email são escolhas pragmáticas e um pouco "manuais" (a de email não seria a que um LLM geraria por padrão, que tende a usar RFC-like mais verbosa).

Conclusão: **provavelmente escrito por um humano estudando Java**, possivelmente com alguma consulta pontual a IA/StackOverflow para o problema do buffer do `Scanner` (isso é extremamente comum e não é sinal de código gerado).

---

## 3. Gafes e bugs concretos

### 🔴 Bugs reais
1. **`Usuario.java:31-41` — indentação quebrada.** Os setters estão fora do padrão dos getters. Cosmético, mas passaria vergonha em qualquer PR review.
2. **IDs não são reciclados e não há checagem de overflow/duplicidade** — não é bug prático aqui, mas mostra ausência de pensar em "e se remover e cadastrar 2 bilhões de vezes".
3. **Regex de nome bloqueia nomes legítimos**: não aceita `Jean-Pierre O'Brien-Núñez` com certos acentos fora do range À-ÿ (ex.: `Ł`, `ą` do polonês, ou nomes com números como em alguns países). Menor, mas mostra validação "boa o suficiente para o Brasil", não internacionalizada.
4. **`scanner.close()` na opção 0** fecha `System.in` — inofensivo aqui pois é o fim do programa, mas é um hábito perigoso se esse código crescer (ex.: se `main` chamar outro método depois).
5. **Sem tratamento de exceção nenhuma.** Nenhum `try/catch` no programa inteiro. Se alguém digitar um int fora do range de `int` (`99999999999`), `scanner.hasNextInt()` retorna `false` e cai no loop de erro — isso na verdade funciona bem, ponto para o autor, mas é sorte de design, não intenção.

### 🟡 Cheiros de código (code smells)
- **God method**: `main()` tem ~150 linhas e conhece regra de negócio, I/O, validação e apresentação simultaneamente. Viola Single Responsibility de forma didática — é o primeiro cheiro que se ensina a eliminar.
- **Busca por ID em O(n) repetida 3x** (buscar, editar, remover) com o mesmo loop copiado e colado. Pede a gritos um `Optional<Usuario> buscarPorId(int id)`.
- **Anemic Domain Model**: `Usuario` é um DTO puro, sem nenhuma regra própria (ex.: validação de invariantes deveria viver perto do dado, não 100% no `Main`).
- **Sem `equals()`/`hashCode()`/`toString()`** em `Usuario` — `exibirUsuario` reimplementa manualmente o que `toString()` deveria fazer.
- **Nenhum `.gitignore`, `pom.xml`/`build.gradle`, README ou teste** — o repo não é "buildável" por ferramenta nenhuma, só `javac` manual.
- **Idioma misto**: identificadores em português, mas é um projeto de estudo — aceitável, mas inconsistente se algum dia for para portfólio internacional.

---

## 4. Pontos fortes (dar crédito onde é devido)
- Validação de entrada com loop de retry é **mais robusta que a maioria dos projetos júnior** que vejo — muita gente nem trata `InputMismatchException`.
- Uso correto de `Iterator.remove()` em vez do erro clássico `ConcurrentModificationException` ao remover de lista durante iteração.
- Separação de `lerNomeValido`/`lerEmailValido`/`lerIdadeValida` já é começo de pensamento em reuso.
- Regex de email é razoável para o escopo (não tenta ser RFC 5322 completo, o que seria over-engineering).

---

## 5. Como isso deveria evoluir — roadmap de arquitetura

### Fase 1 — Sanar o básico (1-2 dias)
- Adicionar **Maven ou Gradle** (`pom.xml`), sair do `javac` manual.
- Adicionar **JUnit 5** e testar a lógica de validação e de CRUD isoladamente.
- Extrair `UsuarioRepository` (interface) + `UsuarioRepositoryEmMemoria` (implementação com `List`/`Map<Integer, Usuario>` — `Map` é O(1) em vez do O(n) atual).
- Extrair `UsuarioService` com as regras de negócio (validação de idade/email/nome deveria estar aqui ou no próprio `Usuario`, não no `Main`).
- `Main` vira só um "controller" de CLI: lê input, chama `service`, imprime saída. Nada de regra de negócio nele.
- `Usuario` ganha `toString()`, `equals()`/`hashCode()` (via `record` se for Java 17+, o que elimina boilerplate de getters/setters de cara).

### Fase 2 — Persistência real (2-3 dias)
- Trocar `ArrayList` em memória por **SQLite** (zero infra) ou **PostgreSQL** (se for aprender o padrão "de verdade").
- Introduzir **JDBC puro** primeiro (para entender o básico) e depois migrar para **JPA/Hibernate** ou **jOOQ**.
- Adicionar migrations com **Flyway** ou **Liquibase**.

### Fase 3 — Virar API de verdade (1 semana)
- Migrar CLI → **Spring Boot** REST API (`spring-boot-starter-web`).
- Endpoints: `POST /usuarios`, `GET /usuarios`, `GET /usuarios/{id}`, `PUT /usuarios/{id}`, `DELETE /usuarios/{id}`.
- Bean Validation (`@NotBlank`, `@Email`, `@Min`/`@Max`) substitui os regex manuais — é literalmente o que `lerNomeValido`/`lerEmailValido`/`lerIdadeValida` fazem à mão hoje.
- `@ControllerAdvice` para tratamento de erro centralizado (em vez de `println` de erro espalhado).
- Camadas: `Controller` → `Service` → `Repository` (Spring Data JPA) → `Entity`.

### Fase 4 — Escalar de verdade
- **Stateless**: se vai rodar múltiplas instâncias atrás de um load balancer, garantir que nenhum estado fique em memória do processo (hoje TUDO está — isso é o oposto de escalável).
- **Banco gerenciado** (RDS, Cloud SQL) com connection pooling (**HikariCP**, que já vem default no Spring Boot).
- **Cache** (Redis) se leitura de usuário for hot path.
- **Paginação** em `GET /usuarios` — hoje lista tudo de uma vez, o que quebra com volume.
- **Índices** no banco por `email` (unique) e por campos de busca frequente.
- **Observabilidade**: métricas (Micrometer + Prometheus), logs estruturados (SLF4J + Logback, JSON), tracing (OpenTelemetry).
- **Autenticação/autorização** se isso vai virar API pública — hoje não existe nenhuma noção de "quem pode editar o quê".
- **Rate limiting** e validação de tamanho de payload na borda.

### Fase 5 — Deploy
1. **Containerizar**:
   ```dockerfile
   FROM eclipse-temurin:21-jdk AS build
   WORKDIR /app
   COPY . .
   RUN ./mvnw package -DskipTests

   FROM eclipse-temurin:21-jre
   COPY --from=build /app/target/*.jar app.jar
   ENTRYPOINT ["java", "-jar", "/app.jar"]
   ```
2. **CI/CD**: GitHub Actions rodando `mvn test` em cada PR, build da imagem e push pro registry (GHCR/ECR) no merge em `main`.
3. **Deploy**:
   - Simples: **Railway/Render/Fly.io** com Postgres gerenciado (bom para portfólio, deploy em minutos).
   - Real: **Kubernetes** (GKE/EKS) com `Deployment` + `Service` + `HorizontalPodAutoscaler`, banco fora do cluster (Cloud SQL/RDS), secrets via **Secret Manager**, não hardcoded.
4. **Config por ambiente**: `application-dev.yml`/`application-prod.yml` do Spring, nunca string de conexão hardcoded.
5. **Health checks**: `/actuator/health` (Spring Actuator) para o orquestrador saber quando reiniciar o pod.

---

## 6. Lista de melhorias priorizada (se o objetivo for só evoluir este mesmo projeto Java puro, sem framework)

1. **[Crítico]** Corrigir indentação em `Usuario.java`.
2. **[Crítico]** Adicionar `pom.xml`/`build.gradle` + estrutura `src/main/java` + `src/test/java`.
3. **[Alto]** Extrair `UsuarioRepository`/`UsuarioService`, tirar regra de negócio do `Main`.
4. **[Alto]** Trocar `List<Usuario>` + busca linear por `Map<Integer, Usuario>`.
5. **[Alto]** Escrever testes unitários para toda validação (`lerNomeValido`, `lerEmailValido`, `lerIdadeValida` viram métodos de `Usuario`/validator, testáveis sem `Scanner`).
6. **[Médio]** Adicionar `toString()`/`equals()`/`hashCode()` em `Usuario` (ou migrar para `record` + classe de validação separada, já que records são imutáveis e esse `Usuario` é mutável por design aqui).
7. **[Médio]** Persistir em arquivo (JSON com Jackson/Gson, ou SQLite) para não perder dados ao fechar.
8. **[Baixo]** Adicionar `.gitignore` (`*.class`, `target/`, `.idea/`) e `README.md` com instruções de build/run.
9. **[Baixo]** Padronizar idioma (tudo pt-BR ou tudo en-US, não misturar em código de portfólio internacional).

---

## 7. Conclusão

É um exercício de fixação de fundamentos de Java (coleções, laços, validação de entrada, POO básica) **bem executado para o que se propõe**, mas está a anos-luz de "sistema" no sentido de produção — não tem persistência, não tem testes, não tem separação de camadas, não builda com ferramenta nenhuma. Isso é absolutamente normal e esperado para essa fase de aprendizado — o problema seria só se o autor achasse que isso já é "pronto para produção". O caminho natural e didaticamente correto é: **extrair camadas → adicionar testes → adicionar persistência → migrar para Spring Boot → containerizar → deploy**. Cada uma dessas fases ensina uma dor real (por que `main` gigante é ruim, por que perder dado em memória dói, por que framework existe) — vale a pena fazer na mão antes de pular direto pro Spring Boot.
