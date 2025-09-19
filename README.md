# Sistema de Autorização de Transações - Caju

Este projeto implementa um sistema completo de autorização de transações com cartão de crédito, desenvolvido em Kotlin com Spring Boot.

## Arquitetura da Solução

### Estrutura do Banco de Dados

O sistema foi projetado com **saldos separados em entidade própria** e **mapeamentos configuráveis dinamicamente**, proporcionando maior flexibilidade e normalização:

#### Entidades Principais

1. **Account** - Representa uma conta
   - `id`: Identificador único da conta
   - Relacionamento OneToMany com CardBalance

2. **CardBalance** - Representa os saldos por categoria de cada conta
   - `id`: Identificador único do saldo
   - `accountId`: Referência à conta
   - `category`: Categoria do saldo (FOOD, MEAL, CASH)
   - `balance`: Valor disponível

3. **MccCategoryMapping** - Mapeamento de códigos MCC para categorias (**NOVO**)
   - `id`: Identificador único do mapeamento
   - `mcc`: Código MCC (ex: "5411", "5812")
   - `category`: Categoria mapeada
   - `active`: Flag para ativar/desativar mapeamento

4. **MerchantCategoryMapping** - Mapeamento de padrões de comerciante para categorias (**NOVO**)
   - `id`: Identificador único do mapeamento
   - `merchantPattern`: Padrão do nome do comerciante (ex: "UBER EATS")
   - `category`: Categoria mapeada
   - `active`: Flag para ativar/desativar mapeamento
   - `priority`: Prioridade quando múltiplos padrões coincidem

5. **Transaction** - Histórico de transações
   - `id`: Identificador único da transação
   - `accountId`: Conta da transação
   - `amount`: Valor da transação
   - `mcc`: Código do comerciante
   - `merchant`: Nome do estabelecimento
   - `status`: Status da transação (APPROVED, REJECTED, ERROR)
   - `category`: Categoria utilizada
   - `createdAt`: Data/hora da transação

### Vantagens da Nova Estrutura

- **Configuração Dinâmica**: Mapeamentos MCC e Merchant podem ser alterados sem deploy
- **Cache Inteligente**: Cache automático dos mapeamentos com invalidação em mudanças
- **Flexibilidade**: Fácil adição de novas categorias e padrões de comerciante
- **Auditoria**: Melhor rastreabilidade das operações por categoria
- **Performance**: Queries otimizadas por categoria específica
- **Concorrência**: Lock granular por categoria, melhorando performance
- **Priorização**: Sistema de prioridades para mapeamentos de comerciante

## Funcionalidades Implementadas

### L1 - Autorizador Simples
- Mapeia MCC para categorias através do banco de dados
- Aprova/rejeita transações baseado no saldo disponível
- Debita o saldo da categoria mapeada

### L2 - Autorizador com Fallback
- Implementa fallback automático para categoria CASH
- Se a categoria primária não tem saldo suficiente, tenta CASH
- Mantém lógica de rejeição quando ambas são insuficientes

### L3 - Dependente do Comerciante
- Override de MCC baseado em padrões de comerciante configuráveis
- Sistema de prioridades para múltiplos padrões
- Configuração dinâmica através de API REST

### L4 - Controle de Concorrência
- **Pessimistic Locking** no nível da conta e saldo específico
- Garante que apenas uma transação por conta seja processada simultaneamente
- Cache com invalidação automática nas mudanças de configuração

## API Endpoints

### Autorização de Transações

#### POST /api/v1/authorize
Autoriza uma transação de cartão de crédito.

**Request Body:**
```json
{
  "account": "123",
  "amount": 100.00,
  "mcc": "5811",
  "merchant": "PADARIA DO ZE               SAO PAULO BR"
}
```

**Responses:**
- `{ "code": "00" }` - Transação aprovada
- `{ "code": "51" }` - Transação rejeitada (saldo insuficiente)
- `{ "code": "07" }` - Erro no processamento

### Gerenciamento de Mapeamentos (**NOVO**)

#### GET /api/v1/mappings/mcc
Lista todos os mapeamentos MCC ativos.

**Response:**
```json
[
  {
    "id": 1,
    "mcc": "5411",
    "category": "FOOD",
    "active": true
  }
]
```

#### POST /api/v1/mappings/mcc
Cria um novo mapeamento MCC.

**Request Body:**
```json
{
  "mcc": "5413",
  "category": "FOOD"
}
```

#### DELETE /api/v1/mappings/mcc/{id}
Desativa um mapeamento MCC específico.

#### GET /api/v1/mappings/merchant
Lista todos os mapeamentos de comerciante ativos.

**Response:**
```json
[
  {
    "id": 1,
    "merchantPattern": "UBER EATS",
    "category": "MEAL",
    "active": true,
    "priority": 100
  }
]
```

#### POST /api/v1/mappings/merchant
Cria um novo mapeamento de comerciante.

**Request Body:**
```json
{
  "merchantPattern": "RAPPI*",
  "category": "MEAL",
  "priority": 95
}
```

#### DELETE /api/v1/mappings/merchant/{id}
Desativa um mapeamento de comerciante específico.

## Como Executar

### Pré-requisitos
- Java 21+
- Kotlin
- Spring Boot 3.5+

### Executar a aplicação
```bash
./gradlew bootRun
```

A aplicação estará disponível em: `http://localhost:8080`

### Executar os testes
```bash
./gradlew test
```

### Banco de Dados
O sistema utiliza H2 em memória para desenvolvimento/testes:
- Console H2: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

## Dados Iniciais

### Contas de Teste

| Account ID | FOOD  | MEAL  | CASH   |
|------------|-------|-------|--------|
| 123        | 500.00| 300.00| 1000.00|
| 456        | 100.00| 50.00 | 200.00 |
| 789        | 0.00  | 0.00  | 50.00  |

### Mapeamentos MCC Padrão

| MCC  | Categoria |
|------|-----------|
| 5411 | FOOD      |
| 5412 | FOOD      |
| 5811 | MEAL      |
| 5812 | MEAL      |

### Mapeamentos de Comerciante Padrão

| Padrão              | Categoria | Prioridade |
|---------------------|-----------|------------|
| UBER EATS          | MEAL      | 100        |
| UBER TRIP          | CASH      | 90         |
| PAG*               | CASH      | 80         |
| PICPAY*BILHETEUNICO| CASH      | 70         |

## Exemplos de Uso

### Gerenciamento de Mapeamentos

#### Adicionar novo mapeamento MCC
```bash
curl -X POST http://localhost:8080/api/v1/mappings/mcc \
  -H "Content-Type: application/json" \
  -d '{
    "mcc": "5814",
    "category": "MEAL"
  }'
```

#### Adicionar novo mapeamento de comerciante
```bash
curl -X POST http://localhost:8080/api/v1/mappings/merchant \
  -H "Content-Type: application/json" \
  -d '{
    "merchantPattern": "IFOOD*",
    "category": "MEAL",
    "priority": 85
  }'
```

#### Listar todos os mapeamentos
```bash
# MCC
curl http://localhost:8080/api/v1/mappings/mcc

# Comerciante  
curl http://localhost:8080/api/v1/mappings/merchant
```

### Autorização de Transações

#### Transação com novo mapeamento
```bash
curl -X POST http://localhost:8080/api/v1/authorize \
  -H "Content-Type: application/json" \
  -d '{
    "account": "123",
    "amount": 25.00,
    "mcc": "1234",
    "merchant": "IFOOD*RESTAURANTE123     SAO PAULO BR"
  }'
```
Resposta: `{"code": "00"}` (usa categoria MEAL devido ao padrão "IFOOD*")

## Aspectos Técnicos

### Cache e Performance

- **Cache L1**: Mapeamentos são cached automaticamente
- **Invalidação**: Cache é limpo automaticamente quando mapeamentos são alterados
- **Queries Otimizadas**: Uso de índices e queries específicas para melhor performance

### Estrutura do Projeto Atualizada

```
src/
├── main/kotlin/io/github/viktsys/entrevistacaju/
│   ├── config/
│   │   └── DataInitializer.kt          # Inicialização com mapeamentos
│   ├── controller/
│   │   ├── MappingController.kt        # API REST para mapeamentos (NOVO!)
│   │   └── TransactionController.kt    # Controller REST para transações
│   ├── domain/
│   │   ├── Account.kt                  # Entidade Conta
│   │   ├── CardBalance.kt              # Entidade Saldo
│   │   ├── MccCategoryMapping.kt       # Entidade Mapeamento MCC (NOVO!)
│   │   ├── MerchantCategoryMapping.kt  # Entidade Mapeamento Comerciante (NOVO!)
│   │   └── Transaction.kt              # Entidade Transação
│   ├── dto/
│   │   ├── MappingDto.kt               # DTOs para mapeamentos (NOVO!)
│   │   └── TransactionDto.kt           # DTOs de request/response
│   ├── repository/
│   │   ├── AccountRepository.kt
│   │   ├── CardBalanceRepository.kt
│   │   ├── MccCategoryMappingRepository.kt      # Repository MCC (NOVO!)
│   │   ├── MerchantCategoryMappingRepository.kt # Repository Comerciante (NOVO!)
│   │   └── TransactionRepository.kt
│   └── service/
│       ├── CategoryMappingService.kt           # Refatorado para usar banco
│       ├── MappingManagementService.kt         # Gerenciamento de mapeamentos (NOVO!)
│       └── TransactionAuthorizationService.kt
└── test/
    └── ... (testes unitários e de integração atualizados)
```

## Considerações de Produção

Para ambiente produtivo, considere:

1. **Banco de Dados**: Migrar de H2 para PostgreSQL/MySQL
2. **Cache Distribuído**: Redis/Hazelcast para cache dos mapeamentos
3. **Métricas**: Micrometer/Prometheus para observabilidade
4. **Segurança**: Autenticação/autorização para endpoints de configuração
5. **Versionamento**: Controle de versão dos mapeamentos
6. **Backup**: Backup automático das configurações de mapeamento
7. **Auditoria**: Log de todas as mudanças de configuração

## Benefícios da Nova Arquitetura

✅ **Configuração Dinâmica**: Alterar mapeamentos sem restart da aplicação
✅ **Flexibilidade Total**: Suporte a novos MCCs e padrões de comerciante
✅ **Performance Otimizada**: Cache inteligente com invalidação automática
✅ **Auditoria Completa**: Rastreamento de todas as configurações
✅ **Escalabilidade**: Estrutura preparada para alta demanda
✅ **Manutenibilidade**: Código limpo e bem organizado
