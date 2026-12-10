# Monopoly — Java

**Object-oriented programming · Computer Engineering · USC**

A console-based academic implementation of the Monopoly board game. This repository contains the original source code of the second coursework submission, rather than a decompiled copy of the later compiled version.

## Features

- A configurable 40-square board, loaded from the `tablero` file.
- Players, avatars, dice and turn management.
- Property purchases, rent, mortgages and bankruptcy.
- Chance and Community Chest cards.
- Buildings, player statistics and text-based game commands.

## Project structure

| Package | Responsibility |
| --- | --- |
| `monopoly_core` | Players, avatars, board squares, buildings, dice and console colors |
| `monopoly_game` | Game logic, board, cards, command prompt and application entry point |

## Build and run

Requires JDK 17 or newer. From the repository root on macOS/Linux:

```bash
mkdir -p build
javac -encoding UTF-8 --release 17 -d build $(find src -name '*.java')
java -cp build monopoly_game.Main
```

Keep `tablero` in the working directory. The game runs in the terminal; use `comandos` to see the available commands.

## Verification

The 12 original Java files compiled successfully with JDK 21 targeting Java 17. Startup with the original board file and the exit command were checked. Full gameplay has not been tested.

The original IDE metadata, Git metadata and compiled outputs are excluded. This is the earlier source-code submission; the later bytecode-only submission is not included.

**Technologies:** Java · OOP · Collections · Enums · Console I/O · File parsing
