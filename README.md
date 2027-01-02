# E-commerce API

API REST de e-commerce feita com Spring Boot. O projeto cobre catálogo, contas, carrinho, endereços e ciclo básico de pedidos, com autenticação JWT e persistência MySQL.

## Tecnologias e versões

- Java 21
- Spring Boot 4.2.0
- Maven Wrapper 3.10.2
- MySQL. A versão do servidor não é fixada pelo projeto.
- Spring MVC, Spring Data JPA, Bean Validation e Spring Security, gerenciados pelo Spring Boot
- JJWT 0.12.6
- springdoc-openapi 3.2.1
- Lombok
- JUnit 5 e Mockito nos testes

## Funcionalidades implementadas

- Cadastro público de cliente e login com JWT.
- Perfil de usuário, atualização parcial e desativação lógica.
- CRUD de categorias e produtos. Alterações de catálogo exigem gerente.
- Busca paginada de produtos ativos, com filtros por nome, categoria e faixa de preço.
- Carrinho por usuário, com quantidade e seleção por item.
- Cadastro e manutenção de endereços com consulta ViaCEP.
- Checkout com snapshot de preço e endereço no pedido.
- Cancelamento de pedido enquanto aguarda pagamento e transições de status gerenciadas.
- Entidades e serviços de Cargo e Funcionario existem, mas não há controllers REST para esses recursos.

## Perfis de acesso

- **CLIENTE:** cadastra conta, consulta catálogo autenticado e opera o próprio perfil, endereço, carrinho e pedidos.
- **GERENTE:** cria e altera categorias e produtos, lista usuários e opera os endpoints de gerenciamento de pedidos. Também pode acessar recursos de usuário, carrinho, endereço e pedido de outros usuários, conforme as regras dos controllers.
- **ENTREGADOR:** o perfil é usado na validação interna de associação do entregador ao pedido. Não há endpoints REST próprios para entregadores.

O cadastro público sempre cria usuário como `CLIENTE`. Não existe endpoint HTTP para trocar role.

## Como rodar

### Pré-requisitos

- JDK 21
- MySQL em execução e acessível em `localhost:3306`
- Git, caso ainda não tenha clonado o projeto

O arquivo de configuração usa o banco `ecommerce`, usuário MySQL `root` e a variável `DB_PASSWORD`. A URL configura criação automática do banco quando o usuário tiver permissão. Use uma conta local de desenvolvimento.

Defina as variáveis antes de iniciar. Substitua os valores de exemplo pelos valores locais:

**PowerShell:**

```powershell
$env:DB_PASSWORD = "senha-local-do-mysql"
$env:JWT_SECRET = "segredo-aleatorio-local-com-pelo-menos-32-bytes"
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
export DB_PASSWORD='senha-local-do-mysql'
export JWT_SECRET='segredo-aleatorio-local-com-pelo-menos-32-bytes'
./mvnw spring-boot:run
```

O tempo de expiração do JWT pode ser definido em milissegundos por `JWT_EXPIRATION`. O padrão configurado é `3600000` (uma hora).

Depois de iniciar:

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`

## Como criar o primeiro gerente

Na inicialização, a classe `GerenteInicial` cria uma conta `GERENTE` a partir das propriedades `app.gerente.email` e `app.gerente.senha`. Elas podem ser definidas por variáveis de ambiente antes de subir a aplicação.

**PowerShell:**

```powershell
$env:APP_GERENTE_EMAIL = "gerente@exemplo.com"
$env:APP_GERENTE_SENHA = "senha-local-do-gerente"
.\mvnw.cmd spring-boot:run
```

**Linux/macOS:**

```bash
export APP_GERENTE_EMAIL='gerente@exemplo.com'
export APP_GERENTE_SENHA='senha-local-do-gerente'
./mvnw spring-boot:run
```

As variáveis `DB_PASSWORD` e `JWT_SECRET` também precisam estar definidas (veja **Como rodar**).

- Se e-mail ou senha estiverem vazios, nenhum gerente é criado.
- Se já existir uma conta com o e-mail informado, nada é alterado, e ela não é promovida a gerente.
- A conta é criada com nome, CPF e data de nascimento fixos, apenas para desenvolvimento local.

Depois, faça login em `/auth/login` com o e-mail e a senha definidos.
## Autenticação e Swagger

Cadastre um cliente:

```http
POST /auth/register
Content-Type: application/json

{
  "cpf": "52998224725",
  "nome": "Pessoa Exemplo",
  "email": "pessoa@example.com",
  "senha": "senha-local-com-8-caracteres",
  "dataNascimento": "1995-05-20"
}
```

Faça login:

```http
POST /auth/login
Content-Type: application/json

{
  "email": "pessoa@example.com",
  "senha": "senha-local-com-8-caracteres"
}
```

A resposta contém `token` e `expiration`. Envie o token em chamadas protegidas:

```http
Authorization: Bearer <token>
```

O Swagger UI e os documentos OpenAPI são públicos. O projeto ainda não declara um esquema Bearer no OpenAPI; por isso, a interface não apresenta o botão **Authorize** para configurar o token. Use um cliente HTTP que permita definir o header `Authorization`, ou adicione essa configuração OpenAPI ao projeto.

## Principais endpoints

Todas as rotas precisam de autenticação, exceto `/auth/**` e a documentação Swagger. As permissões abaixo seguem os controllers atuais.

| Método | Caminho | Acesso |
|---|---|---|
| `POST` | `/auth/register` | Público; cria CLIENTE |
| `POST` | `/auth/login` | Público |
| `POST` | `/usuarios` | GERENTE; cria CLIENTE |
| `GET` | `/usuarios` | GERENTE |
| `GET` | `/usuarios/{id}` | Dono ou GERENTE |
| `PATCH` | `/usuarios/{id}` | Dono ou GERENTE |
| `DELETE` | `/usuarios/{id}` | Dono ou GERENTE |
| `GET` | `/categorias` | Qualquer usuário autenticado |
| `GET` | `/categorias/{id}` | Qualquer usuário autenticado |
| `POST` | `/categorias` | GERENTE |
| `PUT` | `/categorias/{id}` | GERENTE |
| `DELETE` | `/categorias/{id}` | GERENTE |
| `GET` | `/produtos` | Qualquer usuário autenticado; aceita filtros e paginação |
| `GET` | `/produtos/{id}` | Qualquer usuário autenticado |
| `POST` | `/produtos` | GERENTE |
| `PATCH` | `/produtos/{id}` | GERENTE |
| `DELETE` | `/produtos/{id}` | GERENTE; desativa produto |
| `GET` | `/carrinhos/{usuarioId}` | Dono ou GERENTE |
| `POST` | `/carrinhos/{usuarioId}/itens` | Dono ou GERENTE |
| `PATCH` | `/carrinhos/{usuarioId}/itens/{produtoId}` | Dono ou GERENTE |
| `DELETE` | `/carrinhos/{usuarioId}/itens/{produtoId}` | Dono ou GERENTE |
| `DELETE` | `/carrinhos/{usuarioId}` | Dono ou GERENTE |
| `POST` | `/pedidos/usuario/{usuarioId}` | Dono ou GERENTE |
| `GET` | `/pedidos/usuario/{usuarioId}` | Dono ou GERENTE |
| `GET` | `/pedidos/usuario/{usuarioId}/{pedidoId}` | Dono ou GERENTE |
| `PATCH` | `/pedidos/usuario/{usuarioId}/{pedidoId}/cancelar` | Dono ou GERENTE |
| `GET` | `/gerente/pedidos` | GERENTE |
| `PATCH` | `/gerente/pedidos/{pedidoId}/status` | GERENTE |
| `GET` | `/gerente/pedidos/relatorios/mais-vendidos` | GERENTE |
| `POST` | `/usuarios/{usuarioId}/enderecos` | Dono ou GERENTE |
| `GET` | `/usuarios/{usuarioId}/enderecos` | Dono ou GERENTE |
| `GET` | `/usuarios/{usuarioId}/enderecos/{enderecoId}` | Dono ou GERENTE |
| `PATCH` | `/usuarios/{usuarioId}/enderecos/{enderecoId}` | Dono ou GERENTE |
| `DELETE` | `/usuarios/{usuarioId}/enderecos/{enderecoId}` | Dono ou GERENTE |

Não há endpoints REST para `/cargos` ou `/funcionarios`.

## Fluxo da compra e regras de negócio

1. O cadastro público normaliza CPF, e-mail e nome, codifica a senha com BCrypt e define role `CLIENTE` e conta ativa.
2. O login autentica e devolve JWT. O token usa o e-mail como subject; as permissões vêm da conta carregada do banco.
3. O cliente adiciona produtos ativos ao carrinho. A quantidade não pode exceder o estoque atual. Cada item pode ser selecionado ou não.
4. No checkout, o sistema exige endereço ativo do usuário e processa apenas itens selecionados. O carrinho é bloqueado durante o checkout para serializar compras concorrentes.
5. Para cada item, o sistema verifica produto ativo e baixa estoque com atualização condicional. Se faltar estoque ou o produto estiver inativo, a transação falha.
6. O pedido grava o preço unitário atual e uma cópia dos dados do endereço. Assim, mudanças futuras no catálogo ou endereço não alteram o pedido já criado.
7. O sistema cria pedido em `AGUARDANDO_PAGAMENTO` e remove do carrinho apenas os itens selecionados.

```mermaid
flowchart TD
    A[Cadastro como CLIENTE] --> B[Login e recebimento do JWT]
    B --> C[Adicionar produtos ativos ao carrinho]
    C --> D[Selecionar itens para compra]
    D --> E[Checkout com endereço ativo]
    E --> F[Bloquear carrinho e validar estoque]
    F -->|Produto ativo e estoque suficiente| G[Baixar estoque]
    G --> H[Salvar pedido com snapshots de preço e endereço]
    H --> I[Status AGUARDANDO_PAGAMENTO]
    I --> J[Remover itens selecionados do carrinho]
    F -->|Produto inativo ou estoque insuficiente| K[Rejeitar checkout e reverter transação]
```

Regras adicionais:

- Produto inativo não aparece na listagem paginada. O GET por ID ainda encontra produto inativo; carrinho e checkout recusam esse produto.
- Quantidade zero no PATCH de item remove o item. `selecionado=false` mantém o item no carrinho, mas exclui do total e do checkout.
- Cancelamento só é permitido enquanto o pedido está `AGUARDANDO_PAGAMENTO`; ao cancelar, o sistema devolve as quantidades ao estoque.
- O gerente pode avançar `AGUARDANDO_PAGAMENTO` para `PREPARANDO`, e `EM_ENTREGA` para `CONCLUIDO`. A transição `PREPARANDO` para `EM_ENTREGA` exige entregador ativo ligado a usuário ativo com role `ENTREGADOR`.
- O endpoint de status não permite transições fora dessas regras.
- Um usuário com pedido em andamento não pode ser desativado.

## Decisões técnicas

- API stateless: Spring Security não mantém sessão HTTP; JWT é enviado no header `Authorization`.
- Senhas usam BCrypt.
- Controllers de carrinho, pedido e endereço verificam dono do recurso ou gerente. Endpoints de gerenciamento de pedido exigem gerente.
- O checkout usa bloqueio pessimista no carrinho e baixa de estoque condicional no banco. O serviço é transacional.
- Os controllers retornam DTOs, não entidades JPA.
- Endereços são desativados logicamente. O ViaCEP preenche os campos de endereço a partir do CEP.

## Testes

Execute a suíte com Maven Wrapper:

```powershell
.\mvnw.cmd test
```

No Linux/macOS:

```bash
./mvnw test
```

Os testes existentes cobrem serviços de usuário, produto, pedido, carrinho, endereço, cargo e funcionário, além de regras de entidade e concorrência de estoque.

## Próximos passos

- Integrar um provedor de pagamento e definir confirmação/expiração de pagamento.
- Expor a gestão de Cargo e Funcionario por endpoints autorizados.
- Expor a atribuição do entregador a um pedido.
- Adicionar o esquema Bearer ao OpenAPI para habilitar **Authorize** no Swagger UI.
- Preparar imagem e configuração Docker para aplicação e banco.
