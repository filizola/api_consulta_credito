# API Consulta Crédito

Uma API RESTful desenvolvida em Spring Boot para consulta de créditos constituídos, fornecendo informações essenciais como número do crédito, número da NFS-e, data da constituição, valor do ISSQN, tipo do crédito e outros atributos.

## Tecnologias Utilizadas

- **Java 11**
- **Spring Boot 2.7.18**
- **Spring Data JPA**
- **Hibernate**
- **PostgreSQL 13**
- **Apache Kafka**
- **Docker & Docker Compose**
- **JUnit 5 & Mockito**
- **H2 Database** (para testes)
- **Maven**

## Funcionalidades

### Endpoints Disponíveis

#### 1. Consultar Créditos por NFS-e
```http
GET /api/creditos/{numeroNfse}
```
**Descrição:** Retorna uma lista de créditos constituídos com base no número da NFS-e.

**Exemplo de Resposta:**
```json
[
  {
    "numeroCredito": "123456",
    "numeroNfse": "7891011",
    "dataConstituicao": "2024-02-25",
    "valorIssqn": 1500.75,
    "tipoCredito": "ISSQN",
    "simplesNacional": true,
    "aliquota": 5.0,
    "valorFaturado": 30000.00,
    "valorDeducao": 5000.00,
    "baseCalculo": 25000.00
  }
]
```

#### 2. Consultar Crédito por Número do Crédito
```http
GET /api/creditos/credito/{numeroCredito}
```
**Descrição:** Retorna os detalhes de um crédito constituído específico.

#### 3. Endpoints Adicionais
- `GET /api/creditos/tipo/{tipoCredito}` - Buscar por tipo de crédito
- `GET /api/creditos/existe/{numeroCredito}` - Verificar se crédito existe
- `GET /api/creditos/health` - Health check da aplicação

## Arquitetura

O projeto segue os padrões de arquitetura:
- **MVC (Model-View-Controller)**
- **Repository Pattern**
- **Service Layer Pattern**
- **DTO Pattern**
- **Exception Handler Pattern**

### Estrutura do Projeto
```
src/
├── main/
│   ├── java/com/example/apiconsultacredito/
│   │   ├── controller/          # Controllers REST
│   │   ├── service/             # Lógica de negócio
│   │   ├── repository/          # Acesso a dados
│   │   ├── model/               # Entidades JPA
│   │   ├── dto/                 # Data Transfer Objects
│   │   ├── exception/           # Tratamento de exceções
│   │   └── config/              # Configurações
│   └── resources/
│       ├── db/migration/        # Scripts Flyway
│       └── application*.yml     # Configurações
└── test/                        # Testes unitários e integração
```

## Executando com Docker

### Pré-requisitos
- Docker
- Docker Compose

### 1. Clone o repositório
```bash
git clone <url-do-repositorio>
cd api-consulta-credito
```

### 2. Execute com Docker Compose
```bash
docker-compose up -d
```

Este comando irá:
- Subir o PostgreSQL na porta 5432
- Subir o Zookeeper e Kafka
- Compilar e executar a API na porta 8080

### 3. Verificar se está funcionando
```bash
curl http://localhost:8080/api/creditos/health
```

## Executando Localmente

### Pré-requisitos
- Java 17+
- Maven 3.6+
- PostgreSQL
- Apache Kafka (opcional)

### 1. Configurar o Banco de Dados
```sql
CREATE DATABASE credito_db;
CREATE USER postgres WITH PASSWORD 'postgres';
GRANT ALL PRIVILEGES ON DATABASE credito_db TO postgres;
```

### 2. Configurar as Variáveis de Ambiente (opcional)
```bash
# Windows (PowerShell)
$env:DB_URL="jdbc:postgresql://localhost:5432/credito_db"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="postgres"
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:9092"

# Linux/Mac
export DB_URL=jdbc:postgresql://localhost:5432/credito_db
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
```

### 3. Executar a Aplicação
```bash
# Compilar o projeto
./mvnw clean compile

# Executar os testes
./mvnw test

# Executar a aplicação
./mvnw spring-boot:run

# Para Windows (se não tiver bash)
mvnw.cmd clean compile
mvnw.cmd test
mvnw.cmd spring-boot:run
```

A aplicação estará disponível em: `http://localhost:8080`

## Testes

### Executar Todos os Testes
```bash
# Linux/Mac
./mvnw test

# Windows
mvnw.cmd test
```

### Executar Testes Específicos
```bash
# Testar apenas uma classe específica
./mvnw test -Dtest=CreditoServiceTest

# Testar múltiplas classes
./mvnw test -Dtest=CreditoServiceTest,CreditoControllerTest
```

### Tipos de Testes Implementados
- **Testes Unitários:** Service e Controller layers com JUnit 5 e Mockito
- **Testes de Integração:** Repository layer com @DataJpaTest e H2 Database
- **Testes de Configuração:** Kafka e outras configurações
- **Testes de DTO:** Validação de Data Transfer Objects

### Classes de Teste
- `CreditoServiceTest` - Testes da camada de serviço
- `CreditoControllerTest` - Testes dos endpoints REST
- `CreditoRepositoryTest` - Testes de acesso a dados
- `KafkaProducerServiceTest` - Testes do produtor Kafka
- `KafkaConfigTest` - Testes de configuração Kafka
- `ConsultaEventoDtoTest` - Testes dos DTOs

## Mensageria com Kafka

A aplicação implementa mensageria com Kafka para auditoria de consultas:

### Tópicos Kafka
- `credito-consultas`: Registra todas as consultas realizadas
- `credito-erros`: Registra erros e exceções durante as consultas

### Exemplo de Mensagem de Consulta
```json
{
  "timestamp": "2024-02-25T10:30:00",
  "endpoint": "/api/creditos/7891011",
  "parametro": "7891011",
  "tipoConsulta": "POR_NFSE",
  "resultadosEncontrados": 2,
  "tempoExecucao": 150
}
```

### Exemplo de Mensagem de Erro
```json
{
  "timestamp": "2024-02-25T10:30:00",
  "endpoint": "/api/creditos/credito/999999",
  "parametro": "999999",
  "tipoConsulta": "POR_NUMERO_CREDITO",
  "mensagemErro": "Crédito não encontrado com número: 999999",
  "tempoExecucao": 75
}
```

## Monitoramento

### Health Check
```bash
curl http://localhost:8080/api/creditos/health
```

### Actuator Endpoints
**Nota:** Os endpoints do Spring Boot Actuator não estão configurados neste projeto. O health check é fornecido através do endpoint customizado `/api/creditos/health`.

## Exemplos de Uso

### Buscar Créditos por NFS-e
```bash
curl -X GET "http://localhost:8080/api/creditos/7891011" \
     -H "Accept: application/json"
```

### Buscar Crédito Específico
```bash
curl -X GET "http://localhost:8080/api/creditos/credito/123456" \
     -H "Accept: application/json"
```

### Verificar se Crédito Existe
```bash
curl -X GET "http://localhost:8080/api/creditos/existe/123456" \
     -H "Accept: application/json"
```

## Banco de Dados

### Modelo de Dados
A tabela `credito` possui os seguintes campos:
- `id` (BIGINT, PK, AUTO_INCREMENT)
- `numero_credito` (VARCHAR(50), UNIQUE, NOT NULL)
- `numero_nfse` (VARCHAR(50), NOT NULL)
- `data_constituicao` (DATE, NOT NULL)
- `valor_issqn` (DECIMAL(15,2), NOT NULL)
- `tipo_credito` (VARCHAR(50), NOT NULL)
- `simples_nacional` (BOOLEAN, NOT NULL)
- `aliquota` (DECIMAL(5,2), NOT NULL)
- `valor_faturado` (DECIMAL(15,2), NOT NULL)
- `valor_deducao` (DECIMAL(15,2), NOT NULL)
- `base_calculo` (DECIMAL(15,2), NOT NULL)

### Migração de Dados
As migrações são gerenciadas pelo Flyway e estão localizadas em `src/main/resources/db/migration/`:
- `V1__create_credito_table.sql` - Criação da tabela de créditos
- `V2__insert_sample_data.sql` - Inserção de dados de exemplo

## Tratamento de Erros

A API implementa tratamento global de exceções com respostas padronizadas:

```json
{
  "timestamp": "2024-02-25T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Crédito não encontrado com número: 999999",
  "path": "/api/creditos/credito/999999"
}
```

## Validações

- Validação de entrada nos endpoints
- Validação de formato de parâmetros
- Validação de dados obrigatórios
- Tratamento de exceções customizadas

## Qualidade do Código

O projeto segue os princípios:
- **SOLID**
- **DRY (Don't Repeat Yourself)**
- **KISS (Keep It Simple, Stupid)**
- **Clean Code**

### Padrões Implementados
- Repository Pattern
- Service Layer Pattern
- DTO Pattern
- Exception Handler Pattern
- Factory Pattern (para criação de mensagens Kafka)

## Contribuição

1. Fork o projeto
2. Crie uma branch para sua feature (`git checkout -b feature/AmazingFeature`)
3. Commit suas mudanças (`git commit -m 'Add some AmazingFeature'`)
4. Push para a branch (`git push origin feature/AmazingFeature`)
5. Abra um Pull Request

## Licença

Este projeto está sob a licença MIT. Veja o arquivo `LICENSE` para mais detalhes.

## Autor

Desenvolvido como parte de um desafio técnico para demonstrar conhecimentos em:
- Desenvolvimento de APIs REST com Spring Boot
- Integração com banco de dados PostgreSQL
- Implementação de testes automatizados
- Containerização com Docker
- Mensageria com Apache Kafka
- Boas práticas de desenvolvimento

---

## Troubleshooting

### Problemas Comuns

#### 1. Erro de Conexão com o Banco
```
Caused by: java.net.ConnectException: Connection refused
```
**Solução:** Verifique se o PostgreSQL está rodando e as credenciais estão corretas.

#### 2. Erro de Conexão com Kafka
```
org.apache.kafka.common.errors.TimeoutException
```
**Solução:** Verifique se o Kafka está rodando. Para desenvolvimento, você pode desabilitar o Kafka comentando as configurações no `application.yml`.

#### 3. Porta já em uso
```
Port 8080 was already in use
```
**Solução:** Altere a porta no `application.yml` ou pare o processo que está usando a porta 8080.

### Logs Úteis
```bash
# Ver logs da aplicação
docker-compose logs api-consulta-credito

# Ver logs do PostgreSQL
docker-compose logs postgres

# Ver logs do Kafka
docker-compose logs kafka
```