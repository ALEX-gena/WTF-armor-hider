# WTF Armor Hider

Client-side Fabric mod. Your own armor isn't rendered on your screen (third person, inventory preview), either all of it or just the pieces you pick. Other players' armor renders as usual. Nothing changes for other people, they still see your armor.

Elytra, held items and things worn on the head like pumpkins and skulls are left alone.

Branches:

- `main` - Minecraft 26.2
- `1.21.11` - Minecraft 1.21.11

## Build

    ./gradlew build

Needs JDK 25 for 26.2, JDK 21 or newer for 1.21.11. The jar ends up in `build/libs/`.

## Usage

Put the jar in `mods/`. Only Fabric Loader is required, no Fabric API.

- `K` turns hiding on and off
- `J` opens the settings: which pieces to hide, the PvP option, and a preview of your skin and your full look

Both keys can be changed under Options > Controls > Key Binds.

With "Show in PvP" on, your armor comes back for a few seconds whenever you hit another player or get hit by one. It is off by default.

Settings are saved in `config/wtfarmorhider.properties`.
