# E-commerce API

Aplicação full stack de e-commerce desenvolvida para simular o fluxo de uma loja virtual: cadastro de usuários, autenticação, catálogo de produtos, carrinho e checkout de pedidos.

O projeto é dividido em uma API REST com Spring Boot e uma interface web em React. A API utiliza JWT para autenticação, PostgreSQL para persistência e Flyway para migrações. Swagger/OpenAPI é destinado somente ao desenvolvimento local e fica desabilitado em produção.

## Arquitetura

- **Backend:** Java 21, Spring Boot 4.1.1, Spring Web, Spring Data JPA, Spring Security + JWT (JJWT), Bean Validation, Flyway, PostgreSQL 16 (Aiven), Maven.
- **Frontend:** React 19, Vite, JavaScript, consumindo a API REST com JWT.
- **Banco de dados:** PostgreSQL (produção/Aiven) e H2 em memória (testes).
- **Deploy:** Render (API) e Cloudflare Pages (frontend).
- **Infraestrutura:** Docker e Docker Compose.

## Funcionalidades

- Cadastro e autenticação de usuários
- Autenticação stateless com JWT
- Controle de acesso por perfil (`USER` e `ADMIN`)
- CRUD de categorias e produtos
- Consulta pública do catálogo de produtos
- Carrinho por usuário autenticado
- Adição, atualização, remoção e limpeza de itens do carrinho
- Checkout e gerenciamento de pedidos
- Validação de dados de entrada
- Tratamento global e padronizado de exceções
- Interface web para clientes e administração
- Documentação interativa com Swagger UI para desenvolvimento local (desabilitada em produção)

## Tecnologias

### Backend

- Java 21
- Spring Boot 4.1.1
- Spring Web
- Spring Data JPA
- Spring Security
- JWT (JJWT)
- Bean Validation
- PostgreSQL 16 (Aiven)
- H2 (testes)
- Maven
- Springdoc OpenAPI

### Frontend

- React 19
- Vite
- JavaScript
- Oxlint

### Infraestrutura

- Docker
- Docker Compose

## Estrutura do projeto

```text
.
├── src/
│   ├── main/
│   │   ├── java/com/portfolio/e_commerceAPI/
│   │   │   ├── Controller/
│   │   │   ├── config/
│   │   │   ├── dtos/
│   │   │   ├── entities/
│   │   │   ├── repositories/
│   │   │   ├── security/
│   │   │   └── services/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── data.sql
│   └── test/
├── frontend/
│   ├── src/
│   ├── public/
│   └── package.json
├── Dockerfile
├── docker-compose.yml
└── pom.xml
```

## Pré-requisitos

Para executar o projeto localmente, instale:

- Java 21
- Node.js e npm
- PostgreSQL 16, ou Docker Desktop
- Git

## Configuração da API

As propriedades locais ficam em `src/main/resources/application.properties`. Em produção, o datasource é injetado via variáveis de ambiente.

Exemplo de variáveis de ambiente (arquivo `.env` na raiz do projeto, usado apenas localmente):

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/ecommerce_db
DB_USER=seu_usuario
DB_PASSWORD=sua_senha
JWT_SECRET=uma-chave-secreta-longa-e-segura
ADMIN_EMAIL=admin@sistema.com
ADMIN_PASSWORD=sua_senha_admin
CORS_ALLOWED_ORIGINS=http://localhost:5173
```

As variáveis também podem ser sobrescritas diretamente no ambiente do Spring, por exemplo:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/ecommerce_db"
$env:DB_USER="seu_usuario"
$env:DB_PASSWORD="sua_senha"
$env:JWT_SECRET="uma-chave-secreta-longa-e-segura"
$env:CORS_ALLOWED_ORIGINS="http://localhost:5173"
```

## Variáveis de ambiente

| Variável | Descrição | Obrigatória |
|---|---|---|
| `DB_URL` | URL de conexão PostgreSQL (Aiven em produção) | Sim |
| `DB_USER` | Usuário do banco PostgreSQL | Sim |
| `DB_PASSWORD` | Senha do banco PostgreSQL | Sim |
| `JWT_SECRET` | Chave secreta JWT (mínimo de 32 caracteres) | Sim |
| `ADMIN_EMAIL` | E-mail do administrador seed | Não |
| `ADMIN_PASSWORD` | Senha do administrador seed (se vazia, o seed é ignorado) | Não |
| `CORS_ALLOWED_ORIGINS` | Origens CORS permitidas para a API, separadas por vírgula | Sim em produção |
| `VITE_API_URL` | URL base da API usada pelo frontend durante o build do Vite | Sim no deploy do frontend; não em desenvolvimento local |

## Executando localmente

### 1. Clonar o repositório

```bash
git clone https://github.com/PettersonnOliveira/e-commerce-api.git
cd e-commerce-api
```

### 2. Configurar o ambiente local

Crie o arquivo `.env` na raiz do projeto a partir do `.env.example` e preencha as variáveis (ver seção [Variáveis de ambiente](#variáveis-de-ambiente)).

### 3. Iniciar a API

No Linux/macOS:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

No Windows:

```powershell
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=dev
```

A API ficará disponível em `http://localhost:8080`. O perfil `dev` habilita logs locais; Swagger/OpenAPI fica disponível somente fora de produção.

### 4. Iniciar o frontend

Em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

A interface ficará disponível em `http://localhost:5173`.

Em desenvolvimento local, o frontend usa `http://localhost:8080` por padrão. Em produção, configure `VITE_API_URL` no ambiente de build do Cloudflare Pages e permita a origem do site em `CORS_ALLOWED_ORIGINS` na API.

## Executando com Docker Compose

O `docker-compose.yml` sobe o PostgreSQL 16 e a API (com proxy reverso Caddy). O próprio `Dockerfile` compila e empacota a API:

```bash
docker compose up --build
```

No Windows:

```powershell
docker compose up --build
```

Com Docker Compose:

- Proxy reverso (Caddy): `http://localhost` (HTTPS na porta 443)
- API (direto): `http://localhost:8080`
- PostgreSQL: `127.0.0.1:5432` (bind no loopback)
- Banco dentro da rede Docker: `ecommerce_db`

Para encerrar os containers:

```bash
docker compose down
```

Para remover também os dados persistidos do PostgreSQL:

```bash
docker compose down -v
```

## Documentação da API (somente local)

Swagger UI e OpenAPI não estão habilitados em produção. Para consultar a documentação localmente, inicie a API fora do perfil `prod` (por exemplo, usando o perfil `dev`) e acesse:

- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Especificação OpenAPI: `http://localhost:8080/v3/api-docs`

## Principais endpoints

Todas as rotas abaixo exigem o header `Authorization: Bearer <token>`, exceto quando indicado.

### Autenticação e usuários

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/auth/register` | Público | Cadastra um usuário |
| `POST` | `/auth/login` | Público | Autentica e retorna um JWT |
| `GET` | `/users` | Autenticado | Lista usuários |
| `GET` | `/users/{id}` | Autenticado | Busca um usuário |
| `PUT` | `/users/{id}` | Autenticado | Atualiza um usuário |
| `DELETE` | `/users/{id}` | Autenticado | Remove um usuário |

Exemplo de login:

```json
{
  "email": "usuario@email.com",
  "password": "sua_senha"
}
```

### Catálogo

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| `GET` | `/products` | Público | Lista produtos |
| `GET` | `/products/{id}` | Público | Busca um produto |
| `POST` | `/products` | Autenticado | Cadastra um produto |
| `PUT` | `/products/{id}` | Autenticado | Atualiza um produto |
| `DELETE` | `/products/{id}` | Autenticado | Remove um produto |
| `GET` | `/categories` | Público | Lista categorias |
| `POST` | `/categories` | Autenticado | Cadastra uma categoria |
| `PUT` | `/categories/{id}` | Autenticado | Atualiza uma categoria |
| `DELETE` | `/categories/{id}` | Autenticado | Remove uma categoria |

### Carrinho

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/cart` | Consulta o carrinho do usuário autenticado |
| `POST` | `/cart/items` | Adiciona um produto ao carrinho |
| `PUT` | `/cart/items/{itemId}` | Atualiza a quantidade de um item |
| `DELETE` | `/cart/items/{itemId}` | Remove um item |
| `DELETE` | `/cart` | Limpa o carrinho |

### Pedidos

| Método | Endpoint | Acesso | Descrição |
|---|---|---|---|
| `POST` | `/orders/checkout` | Autenticado | Cria um pedido a partir do carrinho |
| `GET` | `/orders` | Autenticado | Lista os pedidos do usuário; administradores visualizam todos |
| `GET` | `/orders/{id}` | Autenticado | Consulta um pedido |
| `PUT` | `/orders/{id}` | `ADMIN` | Atualiza um pedido |
| `DELETE` | `/orders/{id}` | `ADMIN` | Remove um pedido |

Também estão disponíveis os endpoints CRUD de `/order-items`.

## Testes e build

Executar os testes do backend:

```bash
./mvnw test
```

Gerar o JAR:

```bash
./mvnw clean package
```

Verificar e gerar o frontend:

```bash
cd frontend
npm run lint
npm run build
```

## Deploy

### API (Render + Docker)

O `Dockerfile` na raiz usa um build multi-stage (Maven + JRE). No Render, crie um Web Service usando o Dockerfile do repositório; o Render faz o build e inicia o container pelo `ENTRYPOINT` já configurado. O container ativa o perfil `prod`, que desabilita Swagger/OpenAPI.

Configure no ambiente do serviço `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` e `CORS_ALLOWED_ORIGINS`. `DB_URL` deve ser a URL JDBC do PostgreSQL fornecida pelo Aiven, normalmente com `sslmode=require`; `JWT_SECRET` deve ter pelo menos 32 caracteres. `ADMIN_EMAIL` e `ADMIN_PASSWORD` são opcionais para provisionar o administrador inicial. Não configure `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` ou `SPRING_DATASOURCE_PASSWORD`: a aplicação lê as variáveis `DB_*`.

### Frontend (Cloudflare Pages)

- Build command: `npm run build`
- Publish directory: `dist`
- Variável de ambiente obrigatória: `VITE_API_URL=https://<sua-api>.onrender.com`

## Checklist para deploy

Antes de publicar a aplicação:

1. Configure uma instância PostgreSQL de produção.
2. Defina `DB_URL`, `DB_USER` e `DB_PASSWORD` como variáveis secretas do serviço da API.
3. Substitua `JWT_SECRET` por uma chave longa, aleatória e exclusiva.
4. Configure `ADMIN_EMAIL` e `ADMIN_PASSWORD` se for necessário criar o administrador inicial.
5. Configure `VITE_API_URL` no Cloudflare Pages com a URL pública da API.
6. Configure `CORS_ALLOWED_ORIGINS` na API com a origem do frontend publicado.
7. Confirme que o serviço está usando o perfil `prod`; o Dockerfile já o ativa.
8. Execute os testes e o build antes do deploy e não exponha a porta do banco de dados publicamente sem necessidade.

## Licença

Este projeto está sob a licença MIT. Consulte o arquivo [LICENSE](LICENSE) para mais detalhes.
