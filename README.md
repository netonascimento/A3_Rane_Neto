# Gestão de Projetos — Exercício 3

Implementação em Java + SQL dos requisitos funcionais e regras de negócio descritos para o sistema de gestão de usuários, equipes e projetos.

## Tecnologias
- Java 17
- Maven (build)
- H2 Database (memória)
- HikariCP (pool JDBC)
- BCrypt (hash de senha)

## Estrutura principal
- `pom.xml`: dependências e build.
- `sql/schema.sql`: modelo lógico com tabelas, chaves e restrições.
- `sql/data.sql`: dados iniciais de exemplo.
- `src/main/java/com/example/gestao`: código fonte.
  - `domain`: entidades e enums.
  - `repository`: acesso JDBC.
  - `service`: regras de negócio (validações, permissões).
  - `config`: configuração do datasource e executor de scripts SQL.
  - `App.java`: exemplo de uso cobrindo os casos de uso principais.

## Requisitos atendidos
- **RF-01** Cadastro de Usuários com validação de CPF (estrutura + dígitos), unicidade de CPF/E-mail/Login e senha hash via BCrypt.
- **RF-02** Cadastro de Projetos validando datas, gerente responsável e status permitido.
- **RF-03** Cadastro de Equipes com nome único e manutenção de vínculos N:N de usuários.
- **RN-01** Perfis controlam operações críticas (apenas ADMIN/GERENTE criam projetos ou vinculam equipes/membros).
- **RN-02** Restrições de dados implementadas no serviço e reforçadas no schema (datas, motivo cancelamento, unicidade).
- **RN-03** Vínculos N:N garantidos por tabelas de junção com auditoria mínima (quem adicionou e quando).
- **Casos de uso CU-01 ... CU-05** demonstrados na classe `App` com fluxo completo.

## Como executar
1. Certifique-se de ter o Maven instalado localmente.
2. Compile o projeto:
   ```bash
   mvn clean package
   ```
3. Execute a aplicação de exemplo:
   ```bash
   java -jar target/gestao-projetos-1.0-SNAPSHOT.jar
   ```

O programa inicializa um banco H2 em memória, aplica os scripts SQL e executa as operações de cadastro/vínculo, exibindo o resultado no console.

## Próximos passos sugeridos
- Implementar camada REST (Spring Boot ou Javalin) para expor os serviços.
- Acrescentar testes unitários/integrados para as regras de negócio.
- Extender modelo para etapas/tarefas do projeto e motivo obrigatório ao cancelar.
- Persistir em banco relacional definitivo (PostgreSQL, MySQL, etc.).
