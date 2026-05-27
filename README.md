# 🐾 FluFlu Pet API

API REST que conecta donos de pets a clínicas veterinárias.
Desenvolvida com **Java 17 + Spring Boot 3.2** seguindo arquitetura em camadas.

---

## 🛠️ Tecnologias

| Tecnologia         | Versão   | Função                                |
|--------------------|----------|---------------------------------------|
| Java               | 17       | Linguagem principal                   |
| Spring Boot        | 3.2.5    | Framework base                        |
| Spring Security    | 6.x      | Autenticação e autorização            |
| Spring Data JPA    | 3.x      | ORM / persistência                    |
| PostgreSQL         | 15+      | Banco de dados                        |
| JJWT               | 0.11.5   | Geração e validação de tokens JWT     |
| Lombok             | Latest   | Redução de boilerplate                |
| Bean Validation    | 3.x      | Validação de DTOs                     |

---

## ⚙️ Configuração

### 1. Banco de dados
Crie o banco no PostgreSQL:
```sql
CREATE DATABASE fluflu_pet;
```

### 2. application.properties
Edite `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/fluflu_pet
spring.datasource.username=SEU_USUARIO
spring.datasource.password=SUA_SENHA
jwt.secret=SUA_CHAVE_SECRETA_MINIMO_32_CHARS
jwt.expiration=86400000
```

### 3. Rodar o projeto
```bash
./mvnw spring-boot:run
# ou
mvn spring-boot:run
```
O Hibernate cria as tabelas automaticamente com `ddl-auto=update`.

---

## 🔐 Autenticação (JWT Dual Login)

O sistema possui **dois fluxos de login independentes**:

### Login — Dono de Pet
```http
POST /auth/dono/login
Content-Type: application/json

{
  "login": "joao123",
  "senha": "minhasenha"
}
```
**Resposta:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "tipo": "Bearer",
  "role": "ROLE_DONO"
}
```

### Login — Clínica Veterinária
```http
POST /auth/clinica/login
Content-Type: application/json

{
  "email": "clinica@vetpet.com",
  "senha": "senhaClinica"
}
```

### Como usar o token
Todas as rotas protegidas precisam do header:
```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

---

## 📋 Endpoints

### 🔓 Públicos (sem autenticação)

| Método | Rota                    | Descrição                         |
|--------|-------------------------|-----------------------------------|
| POST   | `/auth/dono/login`      | Login do dono de pet              |
| POST   | `/auth/clinica/login`   | Login da clínica veterinária      |
| POST   | `/donos/cadastro`       | Cadastro de novo dono             |
| POST   | `/clinicas/cadastro`    | Cadastro de nova clínica          |
| GET    | `/clinicas/{id}/servicos`   | Lista serviços de uma clínica |
| GET    | `/clinicas/{id}/produtos`   | Lista produtos de uma clínica |
| GET    | `/clinicas/{id}/veterinarios` | Lista vets de uma clínica   |

---

### 🐶 Donos (`ROLE_DONO`)

| Método | Rota                          | Descrição                              |
|--------|-------------------------------|----------------------------------------|
| POST   | `/donos/pets`                 | Cadastra um pet vinculado ao dono      |
| GET    | `/donos/{id}/pets`            | Lista os pets de um dono               |
| POST   | `/agendamentos`               | Cria uma consulta veterinária          |
| GET    | `/agendamentos/{id}`          | Busca um agendamento por ID            |
| GET    | `/agendamentos/pet/{petId}`   | Lista agendamentos de um pet           |
| POST   | `/pedidos`                    | Cria um pedido de produtos             |
| GET    | `/pedidos/{id}`               | Busca um pedido por ID                 |
| GET    | `/pedidos/dono/{donoId}`      | Lista pedidos de um dono               |

---

### 🏥 Clínicas (`ROLE_CLINICA`)

| Método | Rota                                  | Descrição                          |
|--------|---------------------------------------|------------------------------------|
| POST   | `/clinicas/veterinarios`              | Adiciona veterinário à clínica     |
| POST   | `/clinicas/servicos`                  | Adiciona serviço ao catálogo       |
| POST   | `/clinicas/produtos`                  | Adiciona produto ao estoque        |
| PATCH  | `/agendamentos/{id}/status`           | Atualiza status do agendamento     |
| POST   | `/laudos/agendamento/{id}`            | Emite laudo médico                 |
| GET    | `/laudos/agendamento/{id}`            | Busca laudo de uma consulta        |

---

## 📦 Exemplos de Requisição

### Cadastrar Dono
```http
POST /donos/cadastro
{
  "nome": "João Silva",
  "dataNas": "1990-05-15",
  "senha": "senha123",
  "login": "joao123",
  "cpf": "12345678901"
}
```

### Criar Agendamento
```http
POST /agendamentos
Authorization: Bearer {token_dono}

{
  "petId": 1,
  "veterinarioId": 2,
  "servicoId": 3,
  "horario": "2025-07-20T10:00:00",
  "sala": "Sala 3"
}
```
**Resposta:**
```json
{
  "id": 1,
  "horario": "2025-07-20T10:00:00",
  "sala": "Sala 3",
  "status": "AGENDADO",
  "petId": 1,
  "nomePet": "Rex",
  "veterinarioId": 2,
  "nomeVeterinario": "Dr. Carlos",
  "servicoId": 3,
  "nomeServico": "Consulta Geral"
}
```

### Criar Pedido (Carrinho)
```http
POST /pedidos
Authorization: Bearer {token_dono}

{
  "donoPetId": 1,
  "clinicaId": 1,
  "itens": [
    { "produtoId": 10, "quantidade": 2 },
    { "produtoId": 11, "quantidade": 1 }
  ]
}
```
**Resposta:**
```json
{
  "id": 1,
  "dataPedido": "2025-07-15T14:30:00",
  "valorTotal": 89.70,
  "donoPetId": 1,
  "clinicaId": 1,
  "itens": [
    {
      "produtoId": 10,
      "nomeProduto": "Ração Premium 15kg",
      "quantidade": 2,
      "precoUnitario": 39.90,
      "subtotal": 79.80
    },
    {
      "produtoId": 11,
      "nomeProduto": "Shampoo Antipulgas",
      "quantidade": 1,
      "precoUnitario": 9.90,
      "subtotal": 9.90
    }
  ]
}
```

### Atualizar Status do Agendamento
```http
PATCH /agendamentos/1/status?novoStatus=CONFIRMADO
Authorization: Bearer {token_clinica}
```

---

## 🗂️ Estrutura do Projeto

```
src/main/java/com/fluflu/pet/
├── FlufluPetApplication.java
├── config/
│   └── security/
│       ├── JwtUtil.java           # Gera e valida tokens JWT
│       ├── JwtAuthFilter.java     # Intercepta e autentica requisições
│       └── SecurityConfig.java    # Regras de acesso por rota e role
├── entities/                      # Entidades JPA (tabelas do banco)
│   ├── DonoPet.java
│   ├── Pet.java
│   ├── ClinicaVeterinaria.java
│   ├── Veterinario.java
│   ├── Servico.java
│   ├── Produto.java
│   ├── Agendamento.java           # Status enum: AGENDADO→CONCLUIDO
│   ├── Laudo.java
│   ├── Pedido.java
│   ├── ItemPedido.java
│   └── Pagamento.java
├── repositories/                  # Spring Data JPA Repositories
├── dtos/
│   ├── request/                   # Entrada (validados com @Valid)
│   └── response/                  # Saída (nunca expõe entidades JPA)
├── services/                      # Regras de negócio
│   ├── AuthService.java           # Login Dono + Login Clínica
│   ├── DonoService.java
│   ├── ClinicaService.java
│   ├── AgendamentoService.java    # Valida clínica, cria com status AGENDADO
│   ├── PedidoService.java         # Calcula valor_total, snapshot de preço
│   └── LaudoService.java
├── controllers/                   # Camada HTTP (REST)
│   ├── AuthController.java
│   ├── DonoController.java
│   ├── ClinicaController.java
│   ├── AgendamentoController.java
│   ├── PedidoController.java
│   └── LaudoController.java
└── exceptions/
    └── GlobalExceptionHandler.java  # Trata erros e padroniza respostas
```

---

## 🔄 Ciclo de Vida do Agendamento

```
AGENDADO → CONFIRMADO → EM_ANDAMENTO → CONCLUIDO
                ↓
            CANCELADO
```
- **AGENDADO**: criado pelo dono do pet
- **CONFIRMADO**: aceito pela clínica
- **EM_ANDAMENTO**: consulta em curso
- **CONCLUIDO**: permite emissão de Laudo
- **CANCELADO**: encerrado sem atendimento

---

## 🛡️ Regras de Negócio Implementadas

1. **Login separado por tipo de usuário** — Dono usa `login/senha`; Clínica usa `email/senha`
2. **Senhas sempre hashadas** com BCrypt — nunca em texto plano
3. **Agendamento consistente** — veterinário e serviço devem ser da mesma clínica
4. **Snapshot de preço no Pedido** — `preco_unitario` salvo no item para garantir histórico imutável
5. **Validação de estoque** — verifica `quantidade_est` antes de confirmar o pedido
6. **Laudo só para consulta CONCLUIDA** — impede emissão prematura
7. **Tokens JWT com role embutida** — autorização sem consultar banco a cada requisição
