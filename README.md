# ArtixHG - Plugin de Hunger Games Completo

Um plugin completo de Hunger Games para Minecraft 1.8.8+ com todas as funcionalidades necessárias para um servidor profissional.

## 🚀 Funcionalidades

### Sistema de Arenas
- ✅ Criação e gerenciamento de múltiplas arenas
- ✅ Sistema de spawns configuráveis
- ✅ Sistema de baús com refill automático
- ✅ Borda do mundo que encolhe automaticamente
- ✅ Lobby personalizado para cada arena

### Sistema de Jogos
- ✅ Estados de jogo (Aguardando, Countdown, Grace Period, Jogando, Terminando)
- ✅ Sistema de countdown configurável
- ✅ Período de graça (sem PvP)
- ✅ Sistema de invencibilidade no início
- ✅ Detecção automática de vencedor
- ✅ Sistema de espectadores

### Sistema de Kits
- ✅ Kits personalizáveis com itens e encantamentos
- ✅ Sistema de permissões para kits
- ✅ Sistema de economia integrado
- ✅ Kits padrão e VIP incluídos

### Sistema de Jogadores
- ✅ Estatísticas completas (kills, mortes, vitórias, etc.)
- ✅ Sistema de ranking
- ✅ Cooldowns configuráveis
- ✅ Inventário salvo e restaurado

### Sistema de Economia
- ✅ Integração com Vault
- ✅ Recompensas por vitória, kill e participação
- ✅ Sistema de compra de kits

### Sistema de Banco de Dados
- ✅ Suporte a MongoDB (principal) e SQLite (fallback)
- ✅ Estatísticas persistentes
- ✅ Histórico de jogos
- ✅ Sistema de ranking
- ✅ Índices otimizados para performance

### Comandos e Permissões
- ✅ Comandos completos para jogadores e administradores
- ✅ Sistema de permissões hierárquico
- ✅ Mensagens personalizáveis

## 📋 Requisitos

- **Minecraft**: 1.8.8+
- **Java**: 8+
- **MongoDB**: 4.0+ (recomendado)
- **Dependências**:
  - Vault (para economia)
  - WorldEdit (opcional, para criação de arenas)

## 🛠️ Instalação

1. **Instale o MongoDB** (se não tiver):
   - Windows: Baixe do site oficial do MongoDB
   - Linux: `sudo apt-get install mongodb`
   - Docker: `docker run -d -p 27017:27017 mongo`

2. **Baixe o plugin** e coloque na pasta `plugins/`

3. **Instale as dependências**:
   - Vault (obrigatório)
   - WorldEdit (opcional)

4. **Configure o MongoDB** no `config.yml`:
   ```yaml
   database:
     type: "mongodb"
     mongodb:
       host: "localhost"
       port: 27017
       database: "artixhg"
   ```

5. **Reinicie o servidor**

6. **Configure o plugin** através dos arquivos de configuração

7. **Crie suas arenas** usando os comandos de administração

## ⚙️ Configuração

### Configuração Principal (config.yml)
```yaml
# Configurações gerais
general:
  prefix: "&8[&bArtixHG&8] "
  language: "pt"
  lobby:
    world: "world"
    x: 0.5
    y: 100.0
    z: 0.5

# Configurações do jogo
game:
  countdown: 30
  grace_period: 60
  max_game_time: 30
  min_players: 2
  max_players: 24
```

### Banco de Dados
```yaml
database:
  type: "mongodb" # ou "sqlite"
  mongodb:
    host: "localhost"
    port: 27017
    database: "artixhg"
    username: ""
    password: ""
    auth_database: "admin"
    ssl: false
    connection_timeout: 30000
    socket_timeout: 30000
```

## 🎮 Comandos

### Comandos de Jogador
- `/hg join [arena]` - Entrar em um jogo
- `/hg leave` - Sair do jogo atual
- `/hg stats [jogador]` - Ver estatísticas
- `/hg top [kills/wins]` - Ver ranking
- `/hg list` - Listar arenas disponíveis
- `/kit list` - Listar kits disponíveis
- `/kit select <nome>` - Selecionar kit
- `/kit buy <nome>` - Comprar kit

### Comandos de Administração
- `/arena create <nome> <display> <mundo> <max> <min> <borda> <minborda>` - Criar arena
- `/arena setspawn <nome>` - Adicionar spawn
- `/arena setlobby <nome>` - Definir lobby
- `/arena addchest <nome>` - Adicionar baú
- `/hgadmin start [arena]` - Iniciar jogo
- `/hgadmin stop [arena]` - Parar jogo
- `/hgadmin force [arena]` - Forçar início
- `/hgadmin reload` - Recarregar configuração

## 🔐 Permissões

- `artixhg.use` - Permissão básica (padrão: true)
- `artixhg.admin` - Permissões de administração (padrão: op)
- `artixhg.kit` - Usar kits (padrão: true)
- `artixhg.vip` - Permissões VIP (padrão: false)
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
   ```
   /kit select default
   ```

3. **Ver Estatísticas**:
   ```
   /hg stats
   ```

## 📊 Sistema de Estatísticas

O plugin rastreia:
- Jogos jogados
- Vitórias
- Kills e mortes
- Taxa de vitória
- Melhor sequência de kills
- Tempo total de jogo

## 🎁 Sistema de Recompensas

- **Vitória**: Dinheiro e experiência configuráveis
- **Kill**: Recompensas menores por eliminação
- **Participação**: Recompensas para todos os jogadores

## 🔧 Personalização

### Mensagens
Todas as mensagens podem ser personalizadas no arquivo `config.yml` na seção `messages`.

### Kits
Kits podem ser criados e editados através dos comandos ou diretamente no arquivo `kits.yml`.

### Itens dos Baús
Os itens que aparecem nos baús podem ser configurados na seção `chests` do `config.yml`.

## 🗄️ MongoDB

### Coleções
O plugin usa as seguintes coleções no MongoDB:

- **`players`**: Dados dos jogadores (estatísticas, kills, mortes, etc.)
- **`games`**: Histórico de jogos (arena, vencedor, duração, etc.)
- **`game_players`**: Participação de jogadores em jogos específicos

### Índices
O plugin cria automaticamente os seguintes índices para otimizar performance:

- `players.uuid` (único)
- `players.name`
- `players.kills` (descendente)
- `players.games_won` (descendente)
- `games.start_time` (descendente)
- `games.arena_name`

### Consultas Comuns
```javascript
// Top 10 jogadores por kills
db.players.find().sort({kills: -1}).limit(10)

// Jogos recentes
db.games.find().sort({start_time: -1}).limit(10)

// Estatísticas de um jogador
db.players.findOne({uuid: "player-uuid"})
```

## 🐛 Suporte

Para suporte e reportar bugs, entre em contato através dos canais oficiais.

## 📝 Licença

Este plugin é desenvolvido por Artix e está disponível para uso em servidores de Minecraft.

## 🔄 Atualizações

### Versão 3.0
- ✅ Sistema completo de Hunger Games
- ✅ Múltiplas arenas
- ✅ Sistema de kits avançado
- ✅ Integração com economia
- ✅ Banco de dados MongoDB
- ✅ Interface de administração completa
- ✅ Sistema de ranking em tempo real
- ✅ Estatísticas persistentes

---

**Desenvolvido com ❤️ por Faastyzin**
