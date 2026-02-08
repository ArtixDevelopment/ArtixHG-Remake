# Remake ArtixHG – Ideias de Novos Sistemas

## 1. Ideias de funções e sistemas novos

Sugestões pensando no que o plugin já tem (kits, feast, coliseu, ranking, achievements, bounty, crates, daily, torneios, matchmaking) e em evoluções possíveis.

### 1.1 Gameplay e partidas

- **Modos de jogo alternativos**
  - Solo, Dupla, Squad (4 jogadores), Mega (50+).
  - Modo “Speed HG”: partidas curtas (5–10 min), borda fechando mais rápido.
  - Modo “Hardcore”: sem kit, só loot do mapa e feast.
  - Modo “Random Kit”: kit sorteado por partida.

- **Sistema de fases/eventos na partida**
  - Eventos aleatórios no meio do jogo: “Double XP”, “Invencibilidade 30s”, “Revelar posição do feast”, “Tempestade”, “Fome zero por 1 min”.
  - Mini-boss ou “Caça ao líder” (quem está em primeiro no ranking da partida fica marcado no mapa por alguns segundos).

- **Final battle**
  - Opções de arena final: “Ponte”, “Sótão”, “Paredes que caem”, “Parkour + PvP”.
  - Configurável por arena (esquemático da final).

- **Spectator 2.0**
  - Voar, noclip, câmera em jogador, chat de espectadores separado.
  - Transmissão: “Assistir partida ao vivo” (lista de partidas e entrar como espectador).

### 1.2 Kits e progressão

- **Árvore de kits / upgrades**
  - Kits base desbloqueáveis com moedas/XP.
  - Níveis por kit (ex.: Kangaroo I, II, III) com melhorias (cooldown, potência, duração).
  - “Kit prestígio”: resetar nível do kit e ganhar skin/título exclusivo.

- **Kit builder (customização)**
  - Admin cria “kits custom” por arena ou evento: nome, ícone, itens, habilidades (se houver sistema de skills).
  - Kits temporários de evento (Natal, Halloween, etc.).

- **Loadout antes da partida**
  - Escolher kit + “perk” (ex.: +5% dano, +1 coração, cooldown -10%).
  - Perks desbloqueados por nível/liga.

### 1.3 Economia e recompensas

- **Moeda única + loja**
  - Moedas por kill, vitória, tempo de jogo, desafios diários.
  - Loja: kits, perks, cosméticos, caixas, boost temporário (2x moedas por 1h).

- **Battle pass / temporada**
  - Níveis por XP de partida; recompensas por nível (moedas, kits, cosméticos, títulos).
  - Free + premium (track pago com itens exclusivos).

- **Caixas e sorteios**
  - Caixas por partida (comum, rara, épica) com itens cosméticos ou boost.
  - “Roleta” semanal com premiação.

- **Desafios diários/semanais**
  - Ex.: “Matar 5 com kit X”, “Ganhar 1 partida”, “Sobreviver 10 min sem kit”.
  - Recompensas progressivas (moedas, XP, chave de caixa).

### 1.4 Ranking e competição

- **Ranked / ligas**
  - Elo por vitória/derrota/kill; ligas (Bronze, Prata, Ouro, Diamante, Mestre).
  - Recompensas de fim de temporada por liga.
  - Top 1 global com efeito/cor no nick ou no tab.

- **Torneios**
  - Torneios agendados (eliminação simples, grupos + mata-mata).
  - Inscrição com moedas ou gratuita; premiação (moedas, kit exclusivo, título).
  - Transmissão: placar ao vivo e lista de partidas.

- **Histórico e estatísticas**
  - Histórico de partidas (data, kills, morte, kit, posição).
  - Gráfico de elo/win rate ao longo do tempo.
  - Comparar com amigos (kills, vitórias, K/D).

### 1.5 Social e qualidade de vida

- **Partidas privadas**
  - Criar sala com senha; convidar amigos; opções (mapa, modo, kits permitidos).
  - Útil para youtubers e eventos.

- **Sistema de amigos e partida junto**
  - Lista de amigos; “entrar na fila em dupla/squad” com amigo.
  - Partida em grupo na mesma equipe (quando o modo for time).

- **Clãs / guildas**
  - Criar clã, convites, banco de clã (moedas compartilhadas).
  - Ranking de clãs (soma de elo ou vitórias dos membros).
  - Guerra de clãs: confronto agendado entre dois clãs.

- **Chat e moderação**
  - Filtro de flood e ofensas; mute temporário.
  - Report com motivo; staff recebe notificação.
  - Chat de partida vs chat global (toggle).

### 1.6 Mapas e arenas

- **Multi-arena**
  - Várias arenas (mapas) em rotação; votação de mapa no lobby ou aleatório.
  - Configuração por arena: tamanho da borda, tempo de feast, kits permitidos.

- **Editor de spawns**
  - Comando tipo `/arena setspawn <número>` para definir spawns da arena.
  - Suporte a esquemáticos (carregar/colar arena).

- **Feast e eventos no mapa**
  - Múltiplos feast (pequeno no início, grande no meio).
  - “Mini-feast” em pontos aleatórios em horários definidos.

### 1.7 Cosméticos e imersão

- **Cosméticos**
  - Partículas ao redor do jogador, trail ao correr, kill effect, vitória (fogos, mensagem).
  - Títulos e prefixos no chat (ex.: “Campeão”, “Assassino”).
  - Tudo desbloqueável por moedas, battle pass ou caixas.

- **Hologramas e placar**
  - Hologramas no lobby: top kills, top vitórias, último campeão.
  - Atualização em tempo real (PlaceholderAPI ou próprio).
  - Boss bar com tempo para feast ou para invencibilidade.

### 1.8 Integração e técnico

- **API para outros plugins**
  - Eventos Bukkit (ex.: jogador matou, jogador venceu, partida iniciou).
  - API mínima (classe `ArtixHGAPI`) para consultar elo, kit, se está em partida, etc.

- **PlaceholderAPI**
  - Placeholders: `%artixhg_elo%`, `%artixhg_kit%`, `%artixhg_kills%`, `%artixhg_wins%`, `%artixhg_league%`, `%artixhg_position%`.

- **Discord**
  - Anúncio de início de partida, vencedor, recordes.
  - Link de conta Minecraft–Discord; ranking no Discord.
  - Comandos no Discord: consultar elo, próximos torneios.

- **Banco de dados**
  - Suporte a MySQL e MongoDB (já existe MongoDB); migração ou escolha no config.
  - Cache em memória para leitura (elo, kills) e flush periódico para reduzir I/O.

### 1.9 Performance e segurança

- **Otimização**
  - Cache de configs e mensagens; carregar esquemáticos uma vez.
  - Limitar entidades (drops, mobs) por chunk ou por arena.
  - Scoreboard atualizada em intervalo configurável (ex.: 1s em vez de 20 ticks).

- **Anti-cheat e fair play**
  - Detecção de uso suspeito de kit (cooldown, alcance).
  - Log de ações importantes (kit usado, morte, vitória) para análise.
  - Opção de replay (gravar posições e ações) para partidas ranked.

---

## 2. Prioridade sugerida para o remake

1. **Fase 1 – Base**
   - Gradle + compilação estável (já feito).
   - Organizar pacotes (api, game, kit, economy, ranking).
   - Configuração única (config.yml) bem estruturada e mensagens em `messages.yml`.

2. **Fase 2 – Core**
   - Multi-arena com votação ou rotação.
   - Ranked com elo e ligas.
   - Battle pass ou temporada simples.

3. **Fase 3 – Diferenciais**
   - Eventos aleatórios na partida.
   - Clãs e partida com amigos.
   - Cosméticos e PlaceholderAPI.

4. **Fase 4 – Competição e comunidade**
   - Torneios agendados.
   - Integração Discord.
   - Replay ou estatísticas avançadas.

Se quiser, posso detalhar um desses sistemas (por exemplo: ranked, battle pass ou multi-arena) em fluxo de telas e comandos/configs.

---

## 3. Status de implementação (referência ao código atual)

Legenda: **Implementado** = já no plugin | **Parcial** = parte feita | **Planejado** = ideia apenas.

### 3.1 Gameplay e partidas
| Ideia | Status | Observação |
|-------|--------|------------|
| Modos Solo, Dupla, Squad, Mega | **Implementado** | NPCs + fila (GameModeQueueManager). **/hgadmin start mode &lt;modo&gt; [arena]** inicia partida com jogadores da fila; times automáticos para dupla/trio/quarteto (TeamManager.createTeamsFromList). config `game-modes.min-players-per-mode`. |
| Speed HG / Hardcore / Random Kit | **Implementado** | **/hgadmin start mode &lt;modo&gt;** aplica GameModeConfig: solo → sem kits (SOLO), evento/torneio/copa → BLITZ (tempos curtos), random_kit → kit aleatório. Countdown usa startingTime e invincibilityTime do modo; Manager.checkKit respeita areKitsEnabled() e shouldUseRandomKits() (lista configurável em game-modes.random-kit-names). |
| Eventos aleatórios na partida | **Implementado** | EventManager: Chuva de itens, Velocidade, Invisibilidade, Regeneração, Força, Morte Súbita, Duplicação, PvP Forçado, **Invencibilidade 30s**, **Revelar Feast**, **Tempestade**, **Fome Zero 1min**, **Caça ao Líder**. Scheduler de eventos aleatórios (`events.random-events-enabled`, `events.random-interval-seconds`). |
| Final battle configurável | **Implementado** | Por arena: final-schematic e final-arena em arenas; Countdown usa ao gerar arena final. |
| Spectator 2.0 | **Implementado** | Chat de espectadores separado. **/hg watch** para assistir partida ao vivo (entrar como espectador; requer artixhg.spectate). |

### 3.2 Kits e progressão
| Ideia | Status | Observação |
|-------|--------|------------|
| Árvore de kits / upgrades | **Planejado** | Kits atuais; níveis e prestígio não implementados. |
| Kit builder / custom | **Parcial** | CustomKitManager existe. |
| Loadout + perks | **Planejado** | — |

### 3.3 Economia e recompensas
| Ideia | Status | Observação |
|-------|--------|------------|
| Moeda + loja | **Implementado** | Coins, loja, recompensas por kill/vitória. |
| Battle pass / temporada | **Implementado** | BattlePassManager: XP por participação/kill/vitória, níveis em battlepass.yml, recompensas por nível. Placeholders `{battlepass_level}`, `{battlepass_xp}`. |
| Caixas e sorteios | **Implementado** | CrateManager: **/hg crate list**, **/hg crate open [tipo]**. **Roleta semanal**: **/hg roulette** (um giro por semana), recompensas em weekly-roulette.yml (coins:MIN-MAX, crate:ID). WeeklyRouletteManager. DailyRewardManager. |
| Desafios diários/semanais | **Implementado** | DailyChallengeManager, DailyRewardManager. |

### 3.4 Ranking e competição
| Ideia | Status | Observação |
|-------|--------|------------|
| Ranked / ligas (elo) | **Implementado** | MatchmakingManager (MMR/elo), ligas em PT (Bronze, Prata, Ouro, Platina, Diamante, Mestre, Grão-Mestre). updateMMR ao fim da partida. |
| Torneios agendados | **Implementado** | TournamentManager: criar, inscrever, iniciar. **/hg tournament list**, **/hg tournament register &lt;id&gt;**; **/hgadmin tournament create &lt;id&gt; &lt;nome&gt; &lt;max&gt; &lt;min_inscricao&gt;**; **/hgadmin tournament start &lt;id&gt;**; chaveamento (generateBracket), persistência em tournaments.yml. |
| Histórico e estatísticas | **Implementado** | GameHistoryManager, AdvancedStatsAPI, GlobalRankingManager. |

### 3.5 Social e qualidade de vida
| Ideia | Status | Observação |
|-------|--------|------------|
| Partidas privadas | **Implementado** | PrivateRoomManager: /hg private create [senha], invite, join, leave, start, disband. /hgadmin start private <dono>. |
| Amigos / fila junto | **Implementado** | FriendsManager: /hg friends add, remove, list. friends.yml. |
| Clãs / guildas | **Implementado** | **ClanManager**: criar (tag 2–5 letras), convidar, aceitar, sair, dissolver, banco. **/hg clan create\|invite\|accept\|leave\|disband\|bank\|deposit**. clans.yml. Permissão artixhg.clan.create. |
| Chat e moderação | **Implementado** | ChatListener, CommandListener. Chat de espectadores separado (config `chat.spectator-format`). Sistema de report: /hg report <jogador> <motivo>, notificação para staff (permissão artixhg.report.receive), cooldown 60s. ReportManager, reports.yml. |

### 3.6 Mapas e arenas
| Ideia | Status | Observação |
|-------|--------|------------|
| Multi-arena | **Implementado** | ArenaManager, LobbyManager com salas. Votação de mapa: MapVoteManager, `/hg vote <arena>`, `lobby.vote-enabled`, `/hgadmin start` sem arena usa vencedor da votação. |
| Editor de spawns | **Implementado** | `/arena setspawn <arena> [número]` (índice 0-based), `/arena removespawn <arena> <número>`. Arena.setSpawnAt/removeSpawnAt. |
| Múltiplos feast / mini-feast | **Implementado** | Feast principal + mini-feast em intervalo configurável (`timers.game.minifeast-interval`). createMinifeast() no Countdown. |

### 3.7 Cosméticos e imersão
| Ideia | Status | Observação |
|-------|--------|------------|
| Cosméticos (partículas, títulos) | **Implementado** | CosmeticManager: partículas (Effect) e títulos no chat. /hg cosmetic particle <tipo|off>, /hg cosmetic title <título|off>. Placeholders {title}, {cosmetic_title} no formato do chat. cosmetics.yml. |
| Hologramas e placar | **Implementado** | HologramManager, hologramas de modo acima dos NPCs, RankLeaderboardManager. |

### 3.8 Integração e técnico
| Ideia | Status | Observação |
|-------|--------|------------|
| API para outros plugins | **Implementado** | **ArtixHGAPI**: getElo, getKit, isInGame, getKills, getWins, getLeague, getPosition, getCoins. |
| Eventos Bukkit | **Implementado** | **ArtixHGPlayerKillEvent**, **ArtixHGPlayerWinEvent**, **ArtixHGGameStartEvent**. |
| PlaceholderAPI | **Implementado** | Placeholders internos: `{elo}`, `{league}`, `{position}`, `{mmr}`, `{skill_level}`, `{kills}`, `{wins}`, etc. Plugin externo opcional: expansão registrada quando PlaceholderAPI está instalado (%artixhg_elo%, %artixhg_kit%, %artixhg_kills%, etc.). softdepend no plugin.yml. |
| Discord | **Implementado** | DiscordIntegration: webhook em **vitória** (onPlayerWin em Manager.checkWin), **início de partida** (onGameStart em Manager.gameTime), **torneio iniciado** (onTournamentStart em startTournament). config: discord.enabled, discord.webhook-url. |
| Banco de dados | **Implementado** | MySQL, MongoDB, flatfile. |

### 3.9 Performance e segurança
| Ideia | Status | Observação |
|-------|--------|------------|
| Otimização (cache, scoreboard) | **Implementado** | Scoreboard em jogo atualizada em intervalo configurável (**performance.scoreboard-update-interval**, em segundos). Cache em ranking. |
| Anti-cheat / replay | **Implementado** | **ActionLogManager**: log de kill, win e death em `actions.log` (config `action-log.enabled`). Uso para análise e detecção de abuso. |
