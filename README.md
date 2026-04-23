# Rainbow Crab Trapping

RuneLite plugin that highlights rainbow crab traps by state:

- **Empty** trap: red
- **Baited** trap: yellow
- **Full** trap: green

## How state detection works

1. **Preferred:** configure exact object IDs for empty, baited, and full states in plugin settings.
2. **Fallback heuristic:** if IDs are not configured, the plugin inspects rainbow crab object names/actions:
   - names containing `empty`, `bait`, `full`
   - actions like `Bait`, `Check`, or `Loot`

For best accuracy, add the exact object IDs for your target traps in the config.
