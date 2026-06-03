# Goodgame Gangster Server

<img src="progress1.png" alt="gameplay image" width=400/>

<img src="progress2.png" alt="gameplay image" width=400/>

Server emulator for Goodgame Gangster.

This project is intentionally not finished and is already abandoned. This repository exist only for archive purpose.

_This project tries to reconstruct the game server-side behavior. Client files and assets are not included. This project is not official and is not associated with the original creators._

Made with [Encore](https://github.com/glennhenry/Encore).

## Details

Game cache location: `C:\Users\<pcname>\AppData\Roaming\com.goodgamestudios.mafia.MafiaFrameOne\Local Store\#SharedObjects\GOodgameMafia_1.sol`.

Try emptying this file (backup your data if needed) if you want to force log out the account.

Known quirk: For the first time after registering, game will look broken (e.g., background is the alley picture or profile is blank). If this happens, try closing and reopening the game. The game likely need to initialize local data (the sol object) and refreshing forces it to load it.

Notable client-side edit:

- MafiaMissionData.show() was edited such that the MafiaModel.userData.profileData.city is defaulted to City.NewYork when it is null. This value is somehow always null
- MafiaActionPanel.show() was edited such that the reference of MafiaModel.userData.profileData.characterClass is null checked first (avoiding flash error)

### Progress

The game barely works. Basic server protocol is figured (see `docs/src/content/docs/flow.md`), and we can enter the game and inject custom db (e.g., arbitrary amount of gold, shop price, opponent attributes, etc).

What is not working:

- Items in shop and gears aren't correct.
  - Gotta use the correct ID for item (see `GameReference/GameDefinition` and `ItemIds` or the original `Mafia_en.xml`)
  - Items table isn't made yet (i.e., the starter gears, the shops catalog which dynamically based on player's level, etc)
  - Items price table isn't made too.
- Mission table needs to be made too (i.e., also apply xp and cash scaling)
- Duel doesn't find anyone because there isn't anyone. This apply to ranking search too.
  - Need to generate bots player for ranking and duel entry
- The duel is server-sided, which means the server controls the duel.
  - More specifically, client request fight, server simulates the fight in server and return the winner and the list of turns.
  - This means it's going to be hard to simulate fight based on the original.
  - Attributes, combat stats, and fight are already simulated now, but the accuracy isn't measured.
  - It will be harder if we consider that unique mechanism where fight goes very long and each player goes on rage mode.
- Gangwars opponent db is server-sided, which means we won't be able to produce same opponent attributes from the original game.
- There are no event as this needs to be started manually on server.
- There are no quests as this needs to be created by server. The original quests db don't exist, but there are template of quests in `Mafia_en.xml` (also added to `GameReference/GameDefinition`). Other implication is that we can give player of any level task (in contrast, the original game never give us more task after some levels).
- and many more...

As mentioned above, server contains many db of the game, so it's hard to accurately recreate the same experience.

# Server Manual

This guide assumes default settings set from the `venue.xml` file.

## Requirements

- **Java 25+**
- **MongoDB v8.0+**
- **Node v18.20.8 or v20.3.0, v22.0.0+** (only for docs)

## Setup

To run the server, ensure MongoDB is running on `mongodb://localhost:27017`. Then, run the following command:

```bash
.\gradlew run
```

- File and API server runs on `127.0.0.1:8080`
- Socket server runs on `127.0.0.1:7777`

You can also run the server from IntelliJ IDE run plugin on `Application.kt`.

## Build

To build the server, simply run the `build.bat/sh` script. Output will be in `deploy/`. Run the deployment server using `java -jar ggserver.jar`.

For manual build:

```bash
.\gradlew shadowJar
```

Server will be available on the same port as development mode. The documentation website, if built, will be available on `127.0.0.1:8080/docs`.

## Configuration

Various server settings can be configured from `venue.xml`. Secret version of the variables can be set from `venue.secret.xml`.

Every variables can be overriden from OS environment variables. For example, in PowerShell (Windows):

```ps1
$env:ENCORE_DEV_MODE = "false"
$env:ENCORE_SERVER_PORT = "1234"
java -jar ggserver.jar
```

More information in [Venue.kt](https://github.com/glennhenry/Encore/blob/main/src/main/kotlin/encore/venue/Venue.kt)

## Docs

Empty documentation template ([built with Starlight](https://starlight.astro.build/), based on [sl-obsidian-starter](https://github.com/glennhenry/sl-obsidian-starter)) is available on `docs/`

To run the website locally on development mode:

```bash
cd docs
npm install
npm run dev
```

Docs runs on `http://localhost:4321/docs`.

For more info on setup and configuration, please see
the [official Starlight documentation](https://starlight.astro.build/getting-started/).

### How to add new page:

1. A page must be `.md` file and is enforced to have this on top of them (frontmatter):

```
---
title: Subfolder Example
slug: folderA/folderB/example
description: example
---
```

2. Replace the title appropriately. The description is optional; you can set it to be the same as the title. Any images or videos should be placed in `src/assets/`.
3. The slug is produced from the directory structure. For instance, this page is named `example.md` and is under the `folderB` within the `folderA`.
4. Next, add the page to the sidebar.
   1. Begin by editing the `astro.config.mjs`.
   2. Follow the existing sidebar link
      format. [More details on official documentation](https://starlight.astro.build/guides/sidebar/).

## Structure

<details>
<summary>Open</summary>

```text
.
├── src/main/kotlin/
│   ├── bootstrap/                  # Framework startup and bootstrap components
│   ├── encore/                     # Core framework source
│   │   ├── account/                # Account management system
│   │   ├── acts/                   # Scheduled task system
│   │   ├── annotation/             # Custom application annotations
│   │   ├── auth/                   # Authentication components
│   │   ├── backstage/              # Developer tooling utilities
│   │   ├── context/                # Dependency container and player state management
│   │   ├── datastore/              # Persistence and database components
│   │   ├── definition/             # Gameplay rules and data abstractions
│   │   ├── fancam/                 # Logging system
│   │   ├── network/                # Server networking components
│   │   │   ├── fanchant/           # Game message abstractions
│   │   │   ├── handler/            # Message handler abstractions
│   │   │   ├── lifecycle/          # Connection lifecycle hooks
│   │   │   ├── stage/              # Game server implementation
│   │   │   └── transport/          # Network transport mechanisms
│   │   ├── presence/               # Player activity and presence tracking
│   │   ├── route/                  # REST API system
│   │   ├── security/               # Security components
│   │   ├── serialization/          # Serialization utilities
│   │   ├── session/                # User session management
│   │   ├── subunit/                # Service-repository layer abstractions
│   │   ├── time/                   # Centralized time utilities
│   │   ├── utils/                  # General utility functions
│   │   ├── venue/                  # Configuration system
│   │   ├── websocket/              # WebSocket communication components
│   │   ├── EncoreConfig.kt         # Encore configuration
│   │   └── EncoreIdentity.kt       # Encore version and flavor metadata
│   ├── game/                       # Game server implementation source
│   │   ├── config/                 # User-defined configuration
│   │   ├── FileRoutes.kt           # Static file serving routes
│   │   ├── GameIdentity.kt         # Implementation version and flavor metadata
│   │   ├── Globals.kt              # Global application constants
│   │   └── RealContextFactory.kt   # Player state factory
│   └── Application.kt              # Application entry point and wiring
│
├── src/test/kotlin/
│   ├── encoreTest/                 # Framework test suite
│   ├── example/                    # Example implementation samples
│   ├── gameTest/                   # Server implementation test suite
│   ├── testUtils/                  # Test utilities and helpers
│   ├── InitMongo.kt                # MongoDB test initialization
│   └── Playground.kt               # Quick experimentation and test runner
│
├── .logs/                          # Runtime log files
├── assets/                         # Game files and assets (untracked, use git subrepo)
├── backstage/                      # Developer tool assets
├── docs/                           # Documentation skeleton
├── deploy/                         # Build output directory
├── build.bat / build.sh            # Build scripts
├── SocketSimulation.ps1            # Socket connection simulation script
├── venue.xml                       # Framework and application configuration
└── venue.secret.xml                # Secret configuration
```

</details>
