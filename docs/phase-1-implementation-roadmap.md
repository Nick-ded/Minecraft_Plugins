# Phase 1 Implementation Roadmap

## Goal
Build the first playable Cobbleverse prototype with one starter flow, one early route, one gym, one village hub, and a simple crafting/progression loop.

## Phase 1 Features

### 1. Starter System
- Add three starter choices: fire, water, grass
- Give each player a starter reward item
- Save starter selection in player state
- Show starter info in `/cobbleverse status`

### 2. Basic Progression
- Track player level and EXP
- Add simple battle XP gain
- Allow level-up messages
- Support a basic status command

### 3. One Starter Hub
- Create Stonefall Village concept
- Add NPC or command-based hub access
- Provide healing and basic shop access placeholders

### 4. One Early Route
- Add one route area for low-level encounters
- Use simple mob-based wild encounter logic
- Allow item drops for basic materials

### 5. One Gym Arena
- Add a command or command-based setup for a starter gym
- Set one arena zone with a simple battle flow
- Reward badge and unlock access to the next region

### 6. Crafting / Item Loop
- Add custom item placeholders for:
  - Mega Map
  - Mega Stone
  - Starter Token
  - Battle Badge
- Add simple crafting recipes for progression items

### 7. Mega Evolution Placeholder
- Add a command to check mega evolution readiness
- Require a Mega Stone and progression evidence
- Show a message when the player is eligible

## Suggested Commands
- `/cobbleverse help`
- `/cobbleverse starter <fire|water|grass>`
- `/cobbleverse status`
- `/cobbleverse battle`
- `/gym info`
- `/battle start`
- `/craft list`
- `/mega info`
- `/region info`

## Suggested Package Structure
- `com.cobbleverse` — main plugin class
- `com.cobbleverse.commands` — command handlers
- `com.cobbleverse.systems` — battle, crafting, mega evolution, region logic
- `com.cobbleverse.config` — config and settings management
- `com.cobbleverse.data` — player state storage later

## Phase 1 Success Criteria
- A player can choose a starter
- A player can check their status
- A player can gain EXP from a battle command
- A player can access a basic hub and route concept
- A player can use one simple gym-related progression flow
- A player can see placeholder crafting and mega items
