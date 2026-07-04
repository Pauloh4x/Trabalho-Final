[DOCUMENTACAO.md](https://github.com/user-attachments/files/29606340/DOCUMENTACAO.md)
# Sistema de Biblioteca - Documentação Completa
# FEITO POR HENRY,PAULO E GABRIEL

## Visão Geral

Sistema de gerenciamento de biblioteca desenvolvido em **Java 21** com interface gráfica **JavaFX** e persistência em banco de dados **Firebird**. O sistema permite gerenciar membros, itens do acervo, empréstimos e reservas.

---

## Arquitetura do Sistema

### Padrão MVC (Model-View-Controller)

```
┌─────────────────────────────────────────────────────────────┐
│                     MAIN (com.aula)                         │
│                      Entry Point                            │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│                   CONTROLLER (com.aula.controller)          │
│                   BibliotecaController                      │
│  • Gerencia regras de negócio                               │
│  • Coordena operações entre Model e View                    │
│  • Valida regras de empréstimo e reserva                    │
└─────────────────────────────────────────────────────────────┘
                              │
              ┌───────────────┼───────────────┐
              ▼               ▼               ▼
┌─────────────────┐ ┌─────────────────┐ ┌─────────────────┐
│   MODEL         │ │   VIEW          │ │   DAO           │
│ (com.aula.model)│ │ (com.aula.view) │ │ (com.aula.dao)  │
│                 │ │                 │ │                 │
│ • Membro        │ │ • Controllers   │ │ • DatabaseConn  │
│ • Item          │ │ • FXML Files    │ │ • MembroDAO     │
│ • Emprestimo    │ │ • Navigation    │ │ • ItemDAO       │
│ • Reserva       │ │                 │ │ • EmprestimoDAO │
│ • Enums         │ │                 │ │ • ReservaDAO    │
└─────────────────┘ └─────────────────┘ └─────────────────┘
```

---

## Estrutura de Pacotes

```
com.aula/
├── Main.java                    # Ponto de entrada da aplicação
├── controller/
│   └── BibliotecaController.java  # Controller principal
├── model/
│   ├── Item.java                 # Classe abstrata base para itens
│   ├── Livro.java                # Subclasse de Item (Livros)
│   ├── Periodico.java            # Subclasse de Item (Periódicos)
│   ├── Midia.java                # Subclasse de Item (Mídias)
│   ├── Monografia.java           # Subclasse de Item (Monografias)
│   ├── Membro.java               # Classe abstrata base para membros
│   ├── MembroComum.java          # Subclasse de Membro (Comum)
│   ├── MembroEspecial.java       # Subclasse de Membro (Especial)
│   ├── Emprestimo.java           # Classe de empréstimo (implementa Transacao)
│   ├── Reserva.java              # Classe de reserva (implementa Transacao)
│   ├── Transacao.java            # Interface para transações
│   ├── TipoItem.java             # Enum: LIVRO, PERIODICO, MIDIA, MONOGRAFIA
│   ├── CategoriaMembro.java      # Enum: COMUM(2), ESPECIAL(5)
│   └── StatusReserva.java        # Enum: ATIVA, CANCELADA, CONCLUIDA, EXPIRADA
├── dao/
│   ├── DatabaseConnection.java   # Conexão singleton com Firebird
│   ├── MembroDAO.java            # Acesso a dados de membros
│   ├── ItemDAO.java              # Acesso a dados de itens
│   ├── EmprestimoDAO.java        # Acesso a dados de empréstimos
│   └── ReservaDAO.java           # Acesso a dados de reservas
└── view/
    ├── LoginController.java      # Tela de login
    ├── DashboardController.java  # Tela principal (painel)
    ├── NavigationHelper.java     # Helper de navegação entre telas
    ├── EmprestimoController.java # Tela de empréstimo
    ├── ReservaController.java    # Tela de reserva
    ├── DevolucaoController.java  # Tela de devolução
    ├── MeusLivrosController.java # Tela "Meus Livros" (visão do membro)
    ├── ConsultaItensController.java  # Tela de consulta/edição de itens
    ├── CadastroMembroController.java # Tela de cadastro de membros
    └── ConsultaMembrosController.java # Tela de consulta/edição de membros
```

---

## Modelo de Dados

### Diagrama de Classes

```
                    ┌─────────────────────┐
                    │   <<interface>>      │
                    │     Transacao        │
                    │─────────────────────│
                    │ + processar()       │
                    │ + cancelar()        │
                    │ + finalizar()       │
                    └─────────┬───────────┘
                              │
              ┌───────────────┴───────────────┐
              │                               │
              ▼                               ▼
    ┌─────────────────┐             ┌─────────────────┐
    │   Emprestimo    │             │     Reserva     │
    │─────────────────│             │─────────────────│
    │ - id            │             │ - id            │
    │ - membro        │             │ - membro        │
    │ - item          │             │ - item          │
    │ - dataEmprestimo│             │ - dataReserva   │
    │ - dataExpiracao │             │ - status        │
    │ - dataDevolucao │             └─────────────────┘
    │ - qtdRenovacao  │
    │ - ativo         │
    │─────────────────│
    │ + calcularMulta()│
    └─────────────────┘


                    ┌─────────────────────┐
                    │   <<abstract>>      │
                    │       Item          │
                    │─────────────────────│
                    │ - id                │
                    │ - titulo            │
                    │ - autor             │
                    │ - anoPublicacao     │
                    │ - multaDiaria       │
                    │ - validadeReserva   │
                    │ - tipo: TipoItem    │
                    └─────────┬───────────┘
                              │
        ┌─────────┬───────────┼───────────┬─────────┐
        ▼         ▼           ▼           ▼         │
  ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐
  │  Livro   │ │Periodico │ │  Midia   │ │Monografia│
  └──────────┘ └──────────┘ └──────────┘ └──────────┘


                    ┌─────────────────────┐
                    │   <<abstract>>      │
                    │       Membro        │
                    │─────────────────────│
                    │ - id                │
                    │ - nome              │
                    │ - login             │
                    │ - senha             │
                    │ - categoria         │
                    │ - limiteItens       │
                    │ - punido            │
                    │─────────────────────│
                    │ + podeEmprestar()   │
                    └─────────┬───────────┘
                              │
                      ┌───────┴───────┐
                      ▼               ▼
              ┌──────────────┐ ┌──────────────┐
              │  MembroComum │ │MembroEspecial│
              │  (limite: 2) │ │ (limite: 5)  │
              └──────────────┘ └──────────────┘
```

### Enums

#### TipoItem
| Valor      | Descrição                  |
|------------|----------------------------|
| `LIVRO`    | Livros impressos           |
| `PERIODICO`| Revistas e periódicos      |
| `MIDIA`    | DVDs, CDs e outras mídias |
| `MONOGRAFIA`| Teses e dissertações     |

#### CategoriaMembro
| Valor     | Limite de Itens | Descrição                          |
|-----------|-----------------|------------------------------------|
| `COMUM`   | 2               | Membros comuns (alunos)           |
| `ESPECIAL`| 5               | Membros especiais (professores)   |

#### StatusReserva
| Valor       | Descrição                    |
|-------------|------------------------------|
| `ATIVA`     | Reserva válida e ativa       |
| `CANCELADA` | Reserva cancelada pelo membro |
| `CONCLUIDA` | Reserva convertida em empréstimo |
| `EXPIRADA`  | Reserva expirada por prazo   |

---

## Banco de Dados

### Conexão
- **SGBD**: Firebird 2.5
- **Driver**: Jaybird JDBC 3.0.12
- **URL**: `jdbc:firebirdsql://localhost:3050/C:/Biblioteca/BIBLIOTECA.FDB`
- **Usuário**: `SYSDBA`
- **Senha**: `masterkey`

### Tabelas

#### MEMBRO
| Coluna       | Tipo         | Constraints     |
|--------------|--------------|-----------------|
| ID_MEMBRO    | INTEGER      | PK, NOT NULL    |
| NOME         | VARCHAR(100) | NOT NULL        |
| LOGIN        | VARCHAR(50)  | UNIQUE, NOT NULL|
| SENHA        | VARCHAR(50)  | NOT NULL        |
| CATEGORIA    | VARCHAR(20)  | NOT NULL        |
| LIMITE_ITENS | INTEGER      | NOT NULL        |
| PUNIDO       | INTEGER      | DEFAULT 0       |

#### ITENS_ACERVO
| Coluna           | Tipo          | Constraints  |
|------------------|---------------|--------------|
| ID_ITEM          | INTEGER       | PK, NOT NULL |
| TITULO           | VARCHAR(200)  | NOT NULL     |
| AUTOR            | VARCHAR(150)  | NOT NULL     |
| ANO_PUBLICACAO   | INTEGER       |              |
| MULTA_DIARIA     | DECIMAL(10,2) |              |
| VALIDADE_RESERVA | INTEGER       |              |
| TIPO             | VARCHAR(20)   | NOT NULL     |

#### EMPRESTIMO
| Coluna          | Tipo     | Constraints                |
|-----------------|----------|----------------------------|
| ID_EMPRESTIMO   | INTEGER  | PK, NOT NULL               |
| ID_MEMBRO       | INTEGER  | FK → MEMBRO, NOT NULL      |
| ID_ITEM         | INTEGER  | FK → ITENS_ACERVO, NOT NULL|
| DATA_EMPRESTIMO | DATE     | NOT NULL                   |
| DATA_EXPIRACAO  | DATE     | NOT NULL                   |
| DATA_DEVOLUCAO  | DATE     |                            |
| QTD_RENOVACAO   | INTEGER  | DEFAULT 0                  |
| ATIVO           | INTEGER  | DEFAULT 1                  |

#### RESERVA
| Coluna        | Tipo        | Constraints                |
|---------------|-------------|----------------------------|
| ID_RESERVA    | INTEGER     | PK, NOT NULL               |
| ID_MEMBRO     | INTEGER     | FK → MEMBRO, NOT NULL      |
| ID_ITEM       | INTEGER     | FK → ITENS_ACERVO, NOT NULL|
| DATA_RESERVA  | DATE        | NOT NULL                   |
| STATUS        | VARCHAR(20) | NOT NULL                   |

### Generators (Sequences)
- `GEN_MEMBRO_ID`
- `GEN_ITEM_ID`
- `GEN_EMPRESTIMO_ID`
- `GEN_RESERVA_ID`

---

## Regras de Negócio

### Empréstimo

1. **Verificação de penalidade**: Membros punidos não podem realizar empréstimos
2. **Limite de itens**: 
   - Membro Comum: máximo 2 itens simultâneos
   - Membro Especial: máximo 5 itens simultâneos
3. **Disponibilidade do item**: O item não pode estar emprestado a outro membro
4. **Reserva**: Se o item estiver reservado por outro membro, o empréstimo é negado
5. **Prazo**: O empréstimo tem validade de 14 dias
6. **Renovação**: Máximo de 2 renovações, cada uma de 14 dias

### Reserva

1. **Verificação de penalidade**: Membros punidos não podem realizar reservas
2. **Disponibilidade**: O item não pode estar reservado por outro membro
3. **Validade**: A reserva expira após o número de dias definido em `validadeReserva` do item
4. **Limpeza automática**: Reservas expiradas são canceladas automaticamente

### Devolução

1. **Cálculo de multa**: Se a devolução ocorrer após a data de expiração, é cobrada multa diária
2. **Fórmula**: `multa = dias_atraso × multa_diaria`
3. **Status**: O empréstimo é finalizado e o item volta a ficar disponível

### Penalidades

- Membros com empréstimos atrasados recebem penalidade automática
- Membros punidos não podem realizar empréstimos ou reservas

---

## Fluxo de Navegação

```
                        ┌─────────────┐
                        │    LOGIN    │
                        └──────┬──────┘
                               │
                    ┌──────────┴──────────┐
                    │ Autenticar          │
                    │ (Login/Senha)       │
                    └──────────┬──────────┘
                               │
                         Sucesso
                               │
                               ▼
                        ┌─────────────┐
                        │  DASHBOARD  │◄──────────────┐
                        └──────┬──────┘               │
                               │                      │
        ┌──────────┬──────────┼──────────┬──────────┐ │
        ▼          ▼          ▼          ▼          ▼ │
   ┌────────┐ ┌────────┐ ┌────────┐ ┌────────┐ ┌────┴────┐
   │Emprésti│ │Reserva │ │Meus    │ │Catálogo│ │Cadastro │
   │  mo    │ │        │ │Livros  │ │Itens   │ │Membro   │
   └────────┘ └────────┘ └───┬────┘ └────────┘ └────────┘
                              │
                    ┌─────────┴─────────┐
                    │ Renovar/Devolver  │
                    │ Cancelar Reserva  │
                    └─────────┬─────────┘
                              │
                              ▼
                         (Volta ao Dashboard)
```

---

## Telas do Sistema

### 1. Login (`LoginController.java`)
- Campos: Login, Senha
- Botões: Entrar, Cadastrar
- Validação: Campos obrigatórios, credenciais corretas

### 2. Dashboard (`DashboardController.java`)
- Exibe: Nome do membro, categoria, limite de itens
- Botões: Empréstimo, Reserva, Meus Livros, Catálogo, Cadastro, Membros, Logout
- Central de navegação para todas as funcionalidades

### 3. Empréstimo (`EmprestimoController.java`)
- Tabela de itens disponíveis
- Colunas: ID, Título, Autor, Tipo, Ano, Status (Disponível/Indisponível)
- Ação: Selecionar item e clicar "Emprestar"

### 4. Reserva (`ReservaController.java`)
- Tabela de itens disponíveis
- Colunas: ID, Título, Autor, Tipo, Validade da Reserva
- Ação: Selecionar item e clicar "Reservar"

### 5. Meus Livros (`MeusLivrosController.java`)
- Duas tabelas: Empréstimos e Reservas do membro
- Ações: Renovar empréstimo, Devolver item, Cancelar reserva

### 6. Catálogo de Itens (`ConsultaItensController.java`)
- Tabela completa de todos os itens
- Ações: Adicionar, Editar, Excluir itens
- Dialogs para cadastro e edição

### 7. Cadastro de Membro (`CadastroMembroController.java`)
- Campos: Nome, Login, Senha
- Opção: Membro Comum ou Especial
- Validação: Login único, campos obrigatórios

### 8. Consulta de Membros (`ConsultaMembrosController.java`)
- Tabela de todos os membros
- Ações: Editar, Excluir membros
- Exibe: ID, Nome, Login, Categoria, Limite, Status (Punido)

---

## Componentes Principais

### BibliotecaController
Classe central que orquestra toda a lógica de negócio:

```java
// Métodos principais
adicionarMembro(Membro membro)
atualizarMembro(Membro membro)
removerMembro(Membro membro)
buscarMembroPorId(int id)
buscarMembroPorLogin(String login)

adicionarItem(Item item)
removerItem(Item item)
buscarItemPorId(int id)

realizarEmprestimo(Membro membro, Item item) → String
realizarReserva(Membro membro, Item item) → String
cancelarReserva(Reserva reserva) → String
devolverItem(Emprestimo emprestimo) → String
renovarEmprestimo(Emprestimo emprestimo) → String

aplicarPenalidades()
limparReservasExpiradas()
autenticar(String login, String senha) → Membro
isItemDisponivel(Item item) → boolean
```

### DatabaseConnection (Singleton)
- Conexão única com o banco de dados
- Inicialização automática das tabelas
- Execução de scripts SQL de criação

### DAOs (Data Access Objects)
- **MembroDAO**: CRUD completo para membros
- **ItemDAO**: CRUD completo para itens
- **EmprestimoDAO**: Inserir, listar, atualizar empréstimos
- **ReservaDAO**: Inserir, listar, atualizar reservas

---

## Tecnologias Utilizadas

| Tecnologia | Versão | Uso                    |
|------------|--------|------------------------|
| Java       | 21     | Linguagem principal    |
| JavaFX     | 21     | Interface gráfica      |
| Firebird   | 2.5    | Banco de dados         |
| Jaybird    | 3.0.12 | Driver JDBC Firebird   |
| Maven      | -      | Gerenciador de build   |
| FXML       | -      | Layout das telas       |

---

## Como Executar

### Pré-requisitos
1. Java 21 JDK
2. Firebird 2.5 instalado e rodando
3. Maven

### Passos

1. **Configurar o banco de dados**:
   - Criar o arquivo do banco em `C:/Biblioteca/BIBLIOTECA.FDB`
   - As tabelas serão criadas automaticamente na primeira execução

2. **Compilar o projeto**:
   ```bash
   mvn clean compile
   ```

3. **Executar a aplicação**:
   ```bash
   mvn javafx:run
   ```

### Dados Demo
Na primeira execução, o sistema insere automaticamente:
- 2 membros comuns: Joao Silva (joao/123), Maria Santos (maria/456)
- 1 membro especial: Prof. Carlos (carlos/789)
- 5 itens: 2 livros, 1 periódico, 1 mídia, 1 monografia

---

## Fluxo de Dados

### Empréstimo
```
1. Usuário seleciona item na tabela
2. EmprestimoController chama BibliotecaController.realizarEmprestimo()
3. Controller verifica:
   a. Membro não está punido
   b. Membro não atingiu limite de itens
   c. Item não está emprestado
   d. Item não está reservado por outro
4. Cria objeto Emprestimo com data de expiração (+14 dias)
5. Salva no banco via EmprestimoDAO
6. Retorna mensagem de sucesso/erro
7. Tabela é atualizada
```

### Reserva
```
1. Usuário seleciona item na tabela
2. ReservaController chama BibliotecaController.realizarReserva()
3. Controller verifica:
   a. Membro não está punido
   b. Item não está reservado
4. Cria objeto Reserva com data atual
5. Salva no banco via ReservaDAO
6. Retorna mensagem com validade da reserva
```

### Devolução
```
1. Usuário seleciona empréstimo na tabela "Meus Livros"
2. MeusLivrosController chama BibliotecaController.devolverItem()
3. Controller finaliza empréstimo:
   a. Define dataDevolucao = hoje
   b. Calcula multa se houver atraso
   c. Atualiza banco via EmprestimoDAO
4. Retorna mensagem com valor da multa (se houver)
5. Tabela é atualizada
```

---

## Padrões de Projeto Utilizados

1. **Singleton**: `DatabaseConnection` garante uma única instância de conexão
2. **DAO (Data Access Object)**: Separação da lógica de acesso a dados
3. **MVC**: Separação entre modelo, visão e controle
4. **Factory Method**: Criação de subclasses de `Item` e `Membro` baseada no tipo
5. **Polimorfismo**: Uso de `Transacao` interface para `Emprestimo` e `Reserva`
6. **Template Method**: Classes abstratas `Item` e `Membro` com comportamento comum

---

## Tratamento de Erros

- Exceções SQL são capturadas e logadas no console
- Mensagens de erro são exibidas na interface via `Alert` ou `Label`
- Validações de entrada são feitas antes das operações
- Confirmações são solicitadas para ações destructivas (exclusão)

---

## Pontos de Atenção

1. **Senhas**: Armazenadas em texto puro (recomendação: usar hash)
2. **IDs**: Gerados sequencialmente (pode haver conflitos em uso concorrente)
3. **Conexão**: Única conexão compartilhada (pode ser problema em alta concorrência)
4. **Multithreading**: Interface JavaFX deve ser atualizada na Application Thread

---

## Extensões Possíveis

- Adicionar autenticação com senhas hasheadas (BCrypt)
- Implementar connection pool para melhor performance
- Adicionar relatórios de empréstimos e multas
- Implementar sistema de notificações por email
- Adicionar busca e filtros avançados
- Implementar backup automático do banco de dados
