# MZCorpse
A Halloween plugin with decorative non-interactive corpses on death and on spawn. This is NOT an inventory corpse plugin, items still drops on the ground !

**REQUIRES [CITIZENS](https://www.spigotmc.org/resources/citizens.13811/) TO WORKS !**

## Commands
* `/corpse spawn <usename>` - Spawn a corpse under your position with `username` skin
* `/corpse clear [radius]` - Clear every corpse around you in `radius` blocks
* `/corpse clearall` - Clear all corpses on the server
* `/corpse reload` - Reload the plugin

## Config
```yml
# Time to live of the corpses (in seconds, 0 disable it)
corpse-ttl-seconds: 300

# Spawning corpses on death
spawn-on-death: true

# Default pose for corpse (SLEEPING or SWIMMING)
default-pose: SLEEPING

# Hide the NPC nameplate (recommended)
hide-nameplate: true

# Default /clear radius (in blocks)
default-clear-radius: 32
```

## Permissions
- `mzcorpse.use` (OP by default) - Use the `/corpse` commands
- `mzcorpse.ondeath` (true by default) - Allow the user corpse to be spawned on death