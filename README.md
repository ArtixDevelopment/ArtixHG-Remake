# ArtixHG - Plugin de Hunger Games Completo

Um plugin completo de Hunger Games para Minecraft 1.8.8+ com todas as funcionalidades necessárias para um servidor profissional.

## 🚀 Funcionalidades

### Sistema de Arenas
- ✅ Criação e gerenciamento de múltiplas arenas
- ✅ Sistema de spawns configuráveis
- ✅ Sistema de baús com refill automático
- ✅ Borda do mundo que encolhe automaticamente
- ✅ Lobby personalizado para cada arena
- ✅ Comandos de configuração de arena (`/arena setspawn`, `/arena setlobby`, `/arena addchest`)

### Sistema de Jogos
- ✅ Estados de jogo (Aguardando, Countdown, Grace Period, Jogando, Terminando)
- ✅ Sistema de countdown configurável
- ✅ Período de graça (sem PvP)
- ✅ Sistema de invencibilidade no início
- ✅ Detecção automática de vencedor
- ✅ Sistema de espectadores
- ✅ Sistema de histórico de jogos completo
- ✅ Sistema de autobroadcast configurável

### Sistema de Kits
- ✅ Kits personalizáveis com itens e encantamentos
- ✅ Sistema de permissões para kits
- ✅ Sistema de economia integrado (coins interno)
- ✅ Sistema de compra de kits com coins
- ✅ Kits padrão e VIP incluídos
- ✅ Sistema de duo-kit (dois kits por jogador)
- ✅ 40+ kits únicos implementados

### Sistema de Jogadores
- ✅ Estatísticas completas (kills, mortes, vitórias, coins, etc.)
- ✅ Sistema de ranking em tempo real
- ✅ Sistema de ranks automático (Unranked, Primary, Advanced, Expert, Silver, Gold, Diamond, Elite, Master, Legendary)
- ✅ Cooldowns configuráveis
- ✅ Inventário salvo e restaurado
- ✅ Sistema de mensagens privadas (`/tell`)

### Sistema de Economia
- ✅ Sistema interno de coins
- ✅ Recompensas por vitória, kill e participação
- ✅ Sistema de compra de kits com coins
- ✅ Preços configuráveis por kit

### Sistema de Banco de Dados
- ✅ **Suporte a 3 tipos de database:**
  - **MongoDB** (principal) - Suporte completo com índices otimizados
  - **MySQL** - Suporte completo com queries otimizadas
  - **Flat-file (YAML)** - Fallback automático, sem necessidade de servidor de database
- ✅ Estatísticas persistentes
- ✅ Histórico de jogos
- ✅ Sistema de ranking
- ✅ Índices otimizados para performance
- ✅ Migração automática entre tipos de database

### Comandos e Permissões
- ✅ Comandos completos para jogadores e administradores
- ✅ Sistema de permissões hierárquico
- ✅ Mensagens personalizáveis
- ✅ Sistema de manutenção (`/manutencao`)

## 📋 Requisitos

- **Minecraft**: 1.8.8+
- **Java**: 8+
- **Database** (escolha um):
  - **MongoDB**: 4.0+ (recomendado para servidores grandes)
  - **MySQL**: 5.7+ (alternativa)
  - **Nenhum** (usa YAML flat-file automaticamente)
- **Dependências**:
  - ProtocolLib (opcional, para algumas funcionalidades)
  - LuckPerms (recomendado, para sistema de permissões)

## 🛠️ Instalação

1. **Baixe o plugin** e coloque na pasta `plugins/`

2. **Configure o tipo de database** no `config.yml`:
   
   **Opção 1: MongoDB (Recomendado)**
   ```yaml
   database:
     type: 'mongodb'
   MongoDB:
     connection-string: 'mongodb://localhost:27017'
     database: 'artixhg'
   ```
   
   **Opção 2: MySQL**
   ```yaml
   database:
     type: 'mysql'
   Mysql:
     ativar: true
     host: 'localhost'
     port: 3306
     database: 'artixhg'
     username: 'root'
     password: 'sua_senha'
     table: 'players'
   ```
   
   **Opção 3: Flat-file (YAML) - Sem configuração necessária**
   ```yaml
   database:
     type: 'flatfile'
   ```

3. **Reinicie o servidor**

4. **Configure o plugin** através dos arquivos de configuração

5. **Crie suas arenas** usando os comandos de administração

## ⚙️ Configuração

### Configuração Principal (config.yml)

```yaml
settings:
  prefix: '&bArtix&fHG'
  site: 'loja.artixdevelopment.com'
  duo-kit: true
  chat-enabled: true
  kit-enabled: true
  maintenance: false

database:
  type: 'flatfile' # Opções: flatfile, mysql, mongodb

autobroadcast:
  enabled: true
  interval: 2600
  messages:
    - '&b&lARTIXHG &7» &aVisite nossa loja: {site}'
    - '&b&lARTIXHG &7» &aUse /kit para selecionar seu kit!'

kits:
  prices:
    achilles: 1000
    anchor: 1000
    flash: 1500
    # ... mais preços configuráveis
```

### Sistema de Ranks

Os ranks são atualizados automaticamente baseado em kills e vitórias:

```yaml
ranks:
  requirements:
    primary:
      kills: 50
      wins: 0
    advanced:
      kills: 100
      wins: 1
    # ... mais ranks configuráveis
```

## 🎮 Comandos

### Comandos de Jogador
- `/hg join [arena]` - Entrar em um jogo
- `/hg leave` - Sair do jogo atual
- `/hg stats [jogador]` - Ver estatísticas
- `/hg top <kills|wins>` - Ver ranking top 10
- `/hg list` - Listar arenas disponíveis
- `/kit` - Abrir menu de seleção de kits
- `/kit buy <nome>` - Comprar kit com coins
- `/tell <jogador> <mensagem>` - Enviar mensagem privada
- `/tell on|off` - Ativar/desativar recebimento de mensagens privadas

### Comandos de Administração
- `/arena create <nome> <display> <mundo> <max> <min> <borda> <minborda>` - Criar arena
- `/arena setspawn <nome>` - Adicionar spawn à arena
- `/arena setlobby <nome>` - Definir lobby da arena
- `/arena addchest <nome>` - Adicionar baú à arena
- `/hgadmin start [arena]` - Iniciar jogo
- `/hgadmin stop [arena]` - Parar jogo
- `/hgadmin force [arena]` - Forçar início do jogo
- `/hgadmin reload` - Recarregar configuração
- `/manutencao` - Ativar/desativar modo manutenção
- `/giveitemkit <all|nick>` - Dar itens de kit para jogadores

## 🔐 Permissões

- `artixhg.use` - Permissão básica (padrão: true)
- `artixhg.admin` - Permissões de administração (padrão: op)
- `artixhg.cmd.giveitemkit` - Dar itens de kit
- `artixhg.kit.<nome>` - Usar kit específico
- `artixhg.*` - Todas as permissões

## 🎯 Como Usar

### Para Administradores

1. **Criar uma Arena**:
   ```
   /arena create arena1 "Arena Principal" world 24 2 500 50
   ```

2. **Configurar Spawns**:
   ```
   /arena setspawn arena1
   ```

3. **Definir Lobby**:
   ```
   /arena setlobby arena1
   ```

4. **Adicionar Baús**:
   ```
   /arena addchest arena1
   ```

5. **Iniciar Jogo**:
   ```
   /hgadmin start arena1
   ```

### Para Jogadores

1. **Entrar em um Jogo**:
   ```
   /hg join
   ```

2. **Selecionar Kit**:
   - Clique no item CHEST na hotbar durante o countdown
   - Ou use `/kit` para abrir o menu

3. **Comprar Kit**:
   ```
   /kit buy flash
   ```

4. **Ver Estatísticas**:
   ```
   /hg stats
   ```

5. **Ver Ranking**:
   ```
   /hg top kills
   /hg top wins
   ```

## 📊 Sistema de Estatísticas

O plugin rastreia:
- Jogos jogados
- Vitórias
- Kills e mortes
- Coins (moeda interna)
- Taxa de vitória
- Rank atual
- Histórico completo de jogos

## 🎁 Sistema de Recompensas

- **Vitória**: Coins e experiência configuráveis
- **Kill**: Recompensas menores por eliminação
- **Participação**: Recompensas para todos os jogadores
- **Rank Upgrade**: Recompensas ao subir de rank

## 🔧 Personalização

### Mensagens
Todas as mensagens podem ser personalizadas no arquivo `messages.yml`.

### Kits
Kits podem ser comprados através do sistema de coins ou adquiridos via permissões. Preços configuráveis no `config.yml`.

### Itens dos Baús
Os itens que aparecem nos baús podem ser configurados na seção `feast` e `minifeast` do `config.yml`.

### Autobroadcast
Mensagens automáticas configuráveis com intervalo personalizado.

## 🗄️ Banco de Dados

### MongoDB

**Coleções:**
- `players`: Dados dos jogadores (estatísticas, kills, mortes, coins, rank)
- `games`: Histórico de jogos (arena, vencedor, duração, total de kills)

**Índices Automáticos:**
- `players.uuid` (único)
- `players.name`
- `players.kills` (descendente)
- `players.wins` (descendente)
- `games.start_time` (descendente)
- `games.arena_name`

### MySQL

**Tabelas:**
- `players`: Estatísticas dos jogadores
- `games`: Histórico de jogos

**Estrutura Automática:**
O plugin cria automaticamente as tabelas e índices necessários.

### Flat-file (YAML)

**Arquivos:**
- `status.yml`: Estatísticas dos jogadores
- `history.yml`: Histórico de jogos

**Vantagens:**
- Não requer servidor de database
- Fácil backup (apenas copiar arquivos)
- Ideal para servidores pequenos

## 🐛 Suporte

Para suporte e reportar bugs, entre em contato através dos canais oficiais.

## 📝 Licença

Este plugin é desenvolvido por Artix e está disponível para uso em servidores de Minecraft.

## 🔄 Changelog

### Versão 6.0 (Atual)

#### ✨ Novas Funcionalidades

**Sistema de Database Multiplataforma:**
- ✅ Implementado suporte completo para **MongoDB** com API dedicada
- ✅ Implementado suporte completo para **MySQL** (já existia, melhorado)
- ✅ Implementado suporte para **Flat-file (YAML)** como fallback automático
- ✅ Sistema unificado que escolhe automaticamente o tipo de database baseado na configuração
- ✅ Métodos de migração automática entre tipos de database
- ✅ Índices otimizados para MongoDB e MySQL

**Sistema de Comandos:**
- ✅ Implementado comando `/hg` com subcomandos:
  - `/hg join [arena]` - Entrar em jogo
  - `/hg leave` - Sair do jogo
  - `/hg list` - Listar arenas
  - `/hg top <kills|wins>` - Ver ranking top 10
- ✅ Implementado comando `/hgadmin` com subcomandos:
  - `/hgadmin reload` - Recarregar configurações
  - `/hgadmin start [arena]` - Iniciar jogo
  - `/hgadmin stop [arena]` - Parar jogo
  - `/hgadmin force [arena]` - Forçar início
- ✅ Implementado comando `/tell <jogador> <mensagem>` para mensagens privadas
- ✅ Implementado comando `/tell on|off` para controlar recebimento de mensagens
- ✅ Implementado comando `/manutencao` para modo manutenção

**Sistema de Kits:**
- ✅ Implementado sistema de compra de kits com coins (`/kit buy <nome>`)
- ✅ Preços configuráveis para todos os kits no `config.yml`
- ✅ Integração com sistema de permissões (LuckPerms)
- ✅ Validação de coins suficientes antes da compra

**Sistema de Arena:**
- ✅ Implementado comando `/arena setspawn <nome>` para adicionar spawns
- ✅ Implementado comando `/arena setlobby <nome>` para definir lobby
- ✅ Implementado comando `/arena addchest <nome>` para adicionar baús
- ✅ Sistema de gerenciamento de múltiplas arenas

**Sistema de Histórico:**
- ✅ Implementado `GameHistoryManager` para rastrear histórico de jogos
- ✅ Suporte a MongoDB, MySQL e YAML para histórico
- ✅ Métodos para recuperar jogos recentes
- ✅ Armazenamento de: arena, vencedor, jogadores, duração, kills totais, timestamp

**Sistema de Autobroadcast:**
- ✅ Implementado sistema de autobroadcast configurável
- ✅ Mensagens personalizáveis no `config.yml`
- ✅ Intervalo configurável
- ✅ Suporte a placeholders (`{site}`)

**Sistema de Ranking:**
- ✅ Implementado métodos `getTopKills()` e `getTopWins()` na StatsAPI
- ✅ Suporte a MongoDB, MySQL e YAML
- ✅ Ordenação automática e limitação de resultados
- ✅ Integração com comando `/hg top`

#### 🔧 Correções e Melhorias

**Itens da Hotbar:**
- ✅ **CORRIGIDO**: Item CHEST agora aparece corretamente com display name "§aSelecionar kit"
- ✅ **CORRIGIDO**: Item CHEST agora abre o menu de kits quando clicado
- ✅ **CORRIGIDO**: Item COMPASS agora aparece com display name "§aBússola"
- ✅ **CORRIGIDO**: Todos os itens da hotbar agora funcionam perfeitamente
- ✅ Melhorado listener de interação para detectar "§aSelecionar kit" corretamente

**Sistema de Database:**
- ✅ Melhorado `StatsAPI` para suportar 3 tipos de database
- ✅ Adicionado método `getDatabaseType()` para escolha automática
- ✅ Melhorado `GameHistoryManager` para suportar todos os tipos de database
- ✅ Adicionado método `getPlayerName()` para recuperar nomes de jogadores

**Código:**
- ✅ Removida dependência do Citizens (não era utilizada)
- ✅ Removido repositório do Citizens do `pom.xml`
- ✅ Limpeza de código não utilizado
- ✅ Melhorada organização e estrutura do código

**Configuração:**
- ✅ Adicionada seção `database` no `config.yml` com opções claras
- ✅ Adicionada seção `MongoDB` com configurações de conexão
- ✅ Adicionada seção `kits.prices` com preços para todos os kits
- ✅ Melhorada documentação das configurações

#### 📦 Dependências

**Adicionadas:**
- ✅ `mongodb-driver-sync` (versão 4.4.2) para suporte a MongoDB

**Removidas:**
- ❌ `citizens-main` (não era utilizada)

#### 🐛 Bugs Corrigidos

- ✅ Itens da hotbar não apareciam ou não funcionavam
- ✅ Item CHEST não abria menu de kits
- ✅ Item COMPASS não tinha display name
- ✅ Sistema de database não suportava múltiplas opções
- ✅ Métodos de ranking não funcionavam corretamente
- ✅ Histórico de jogos não era salvo em databases

### Versão 5.0
- ✅ Sistema completo de Hunger Games
- ✅ Múltiplas arenas
- ✅ Sistema de kits avançado
- ✅ Integração com economia
- ✅ Banco de dados MySQL
- ✅ Interface de administração completa
- ✅ Sistema de ranking em tempo real
- ✅ Estatísticas persistentes

---

**Desenvolvido com ❤️ por Artix Development**
