# REStatic

A stamina system for my modpack

## Features

- **Stamina System**: Sprinting consumes stamina instead of hunger
- **Stamina Bar**: Displays above the hunger bar using icons from (https://www.curseforge.com/minecraft/texture-packs/feathers-dash-bar-revamped)
- **Exhaustion Effects**: When stamina is empty:
  - Cannot sprint
  - Walking speed is reduced
  - Taking damage while moving when exhausted
- **No Hunger Drain from Running**: Sprinting only affects stamina

## Requirements

- Minecraft 1.12.2
- Forge 14.23.5.2847+
- MixinBooter 10.2+

---

## API for Mod Support

REStatic provides a comprehensive API for other mods to interact with the stamina system.

### Dependency Setup

Add REStatic as a dependency in your `build.gradle`:

```gradle
dependencies {
    compileOnly "com.github.yyyumeniku:restatic:VERSION"
}
```

Add to your `@Mod` annotation:
```java
@Mod(modid = "yourmod", dependencies = "after:restatic")
```

### Using the API

Import the API classes:
```java
import com.github.yyyumeniku.restatic.api.StaminaAPI;
import com.github.yyyumeniku.restatic.capability.stamina.IStamina;
```

#### Basic Operations

```java
// Get current stamina
float stamina = StaminaAPI.getStamina(player);

// Get max stamina
float maxStamina = StaminaAPI.getMaxStamina(player);

// Get stamina as percentage (0.0 to 1.0)
float percentage = StaminaAPI.getStaminaPercentage(player);

// Set stamina directly
StaminaAPI.setStamina(player, 5.0f);

// Set max stamina
StaminaAPI.setMaxStamina(player, 15.0f);
```

#### Consuming Stamina

```java
// Check if player has enough stamina
if (StaminaAPI.hasStamina(player, IStamina.HALF)) {
    // Consume stamina (triggers regen cooldown)
    boolean success = StaminaAPI.consumeStamina(player, IStamina.HALF);
    if (success) {
        // Perform stamina-consuming action
    }
}

// Remove stamina without triggering cooldown
StaminaAPI.removeStamina(player, 1.0f);
```

#### Adding Stamina

```java
// Add stamina (e.g., from food, potion, or item)
StaminaAPI.addStamina(player, 2.5f);

// Fully restore stamina
StaminaAPI.setStamina(player, StaminaAPI.getMaxStamina(player));
```

#### Status Checks

```java
// Check if exhausted (0 stamina)
if (StaminaAPI.isExhausted(player)) {
    // Player cannot sprint, may be slowed
}

// Check if stamina is full
if (StaminaAPI.isFull(player)) {
    // Player at max stamina
}
```

#### Regeneration Control

```java
// Set regeneration cooldown (in ticks)
StaminaAPI.setRegenCooldown(player, 60); // 3 second delay

// Get current cooldown
int cooldown = StaminaAPI.getRegenCooldown(player);

// Set regeneration rate (ticks per 0.25 stamina)
StaminaAPI.setRegenRate(player, 4); // Faster regen

// Get current regen rate
int rate = StaminaAPI.getRegenRate(player);
```

#### Advanced: Direct Capability Access

For more control, access the capability directly:

```java
IStamina stamina = StaminaAPI.getStaminaCapability(player);
if (stamina != null) {
    // Get total quarters (useful for precise calculations)
    int quarters = stamina.getTotalQuarters(); // e.g., 40 quarters = 10.0 stamina
    
    // Get full points and fractional part separately
    int fullPoints = stamina.getFullPoints();
    float fraction = stamina.getFractionalPart();
}
```

### Server vs Client Side

Use `StaminaHelper` for side-aware operations:

```java
import com.github.yyyumeniku.restatic.api.StaminaHelper;

// Server side (EntityPlayerMP)
float serverStamina = StaminaHelper.getStamina(playerMP);
StaminaHelper.spendStamina(playerMP, 1.0f); // Auto-syncs to client

// Client side
float clientStamina = StaminaHelper.getClientStamina();
float percentage = StaminaHelper.getClientStaminaPercentage();

// Generic (works on both sides)
float stamina = StaminaHelper.getStamina(player);
boolean exhausted = StaminaHelper.isExhausted(player);
```

### Example: Custom Stamina-Consuming Ability

```java
public boolean useAbility(EntityPlayer player) {
    float cost = IStamina.FULL + IStamina.HALF; // 1.5 stamina cost
    
    if (StaminaAPI.hasStamina(player, cost)) {
        StaminaAPI.consumeStamina(player, cost);
        
        // Perform ability
        performAbilityEffect(player);
        
        return true;
    }
    
    // Not enough stamina
    player.sendMessage(new TextComponentString("Not enough stamina!"));
    return false;
}
```

### Example: Stamina Restoration Item

```java
@Override
public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
    if (!world.isRemote) {
        // Restore 3 stamina points
        StaminaAPI.addStamina(player, 3.0f);
        
        // Optional: Clear any regen cooldown for instant effect
        StaminaAPI.setRegenCooldown(player, 0);
        
        // Consume the item
        player.getHeldItem(hand).shrink(1);
    }
    return ActionResult.newResult(EnumActionResult.SUCCESS, player.getHeldItem(hand));
}
```

---

## Credits

- **Author**: yyyumeniku
- **Icons**: https://www.curseforge.com/minecraft/texture-packs/feathers-dash-bar-revamped

## License

MIT License
