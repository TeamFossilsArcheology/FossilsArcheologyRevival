# Cedar Mountain
### Breaking changes
- All bone items except for skull and unique bones will turn into regular Minecraft bones
- All Sturgeon will transform into the White Sturgeon

Both of these changes will not be reversible when downgrading

## Added
### Mobs
- Added 7 new mesozoic creatures
  - Acrocanthosaurus
  - Desmatosuchus
  - Falcarius
  - Gastonia
  - Hybodus (Aquatic ...)
  - Sauropelta
  - Tenontosaurus
- Added 3 new fish
  - Beluga Sturgeon (River)
  - Longnose Gar (River)
  - Shovelnose Sturgeon (River)
  - Renamed Sturgeon to White Sturgeon
  - Beluga and White Sturgeon now spawn in various sizes
- Reworked model and animations for 4 mobs
  - Mosasaurus
  - Spinosaurus
  - Triceratops
  - Tyrannosaurus
- Added new sounds for these mobs:
  - Allosaurus
  - Plesiosaurus
  - Sarcosuchus
  - Smilodon
  - Spinosaurus
  - Trilobite variants
  - Tyrannosaurus

### Items
- Added new prehistoric posters for 33 mobs
- Added Scarab Armor
  - Stats: Durability between diamond and netherite. Otherwise, slightly weaker than diamond 
  - Increased enchantability and +1 max level on enchantments (i.e. Protection V instead of IV)
  - Full armor set buffs nearby Friendly Piglins
- Added the Scarab Bow
  - Increased enchantability and +1 max level on enchantments (i.e. Protection V instead of IV)
  - Capable of piercing the hide of an apex creature (see Mechanics)
- whip removal (not yet done)

### Mechanics
#### Riding
- The riding system has been fully reworked
- Bigger mobs now have a larger turning radius and take longer to accelerate
- Turning is now only possible while moving and will slow down the mob
- All rideable mobs now have turning animations
- The riding speed of all mobs has been increased
- A hunger bar has been added to the riding UI
- The riding player can now direct their dino to attack all mobs in front of them
- A proper backwards walking animation will now play while walking backwards
- The player model is now attached to the mob. Animations like walking or breathing will cause the player model to follow
- Sprinting now works properly on multiplayer
- Changes to aquatic mobs:
  - Vertical movement now fully follows the players view direction
- Changes to flying mobs:
  - Vertical and horizontal movement now follow the players view direction
  - The camera can now be unlocked (alt key by default)
  - When not flying the mob will enter a gliding state. This works similar to elytra flying
  - The fly down and fly up keybindings have been removed
- Fixed some visual glitches
#### Scarab gear
- Apex mobs now block projectiles not from shot a Scarab Bow or that have low piercing
  - The same is true for Triceratops and Pachyrhinosaurus if they are shot from the front
- The max level of enchantments on Scarab Gear has been increased by 1
  - This can be achieved naturally through the enchanting table (but only if the math works out. Enchantment math is weird so no guarantees) 
  - or by combining 2 items in the anvil.

### Textures
- All mobs with sleeping textures will now periodically blink
- Added new texture for feathered Ceratosaurus
- Added 6 new mystery variants

### Misc
- Added new advancements that should help introduce some of the new features
- Added an icon in the dinopedia for mobs that can be ridden
- Added properly placed sound effects when a mob is walking or flying
- The displayed skeleton of the fossil entity can now be changed by right-clicking it with the unique bone of a mob

## Changed

### Blocks
- Some Sifter recipes no longer produce sand
- Some analyzer recipes for vanilla items have reduced drop rates of dna
- Analyzer, Culture Vat and Sifter now have a duration field in its recipes like the Worktable. It can be used to override the default "cooking" duration

### Items
- All bones except for the skull and unique bone have been removed. **All removed bone items will be turned into regular bones**
- The unique bone can now be used to change the skeleton displayed by a fossil entity
- Most spawn eggs have new colors matching the colors of the F&A dino eggs
- Lowered the piercing level of javelins. From 16 across all tiers to 1, 2, 4, 6, 8, 16

### Mobs
- Aquilolamna is now a passive feeder
- Halved the damage taken from grab attacks
- Changed the eye height and swim height of most mobs
- Mobs now have an improved algorithm for finding food blocks
- Mobs that are too hungry can no longer be ridden
- The White Sturgeon and Beluga Sturgeon can spawn in different sizes

### Animations
- Added support for Catmull-Rom/Smooth easing in animations. GeckoLib only added this in version 4 so until now the 1.18.2 version only ran "limited" animations
- Eating animations can now play on top of other animations like walking
- Fixed multiple issues with animation transitions and additive animations. These should now run smoother
- Fixed animations sometimes not looping
- The walking animation speed of a ridden mob is now properly lined up with its movement speed
- Dodo has a new walk animation

### Misc
- Various changes to bounding box sizes
- It is no longer possible to place blocks in the Anu Lair before defeating Anu
- Almost all texture and sound files have been optimized with [PackSquash](https://github.com/ComunidadAylas/PackSquash) and as a result the file size has been reduced from 29MB to 20MB

## Fixed
- Berry items not placing their bush
- Fixed some blocks having incorrect particles
- Blocks without a BlockItem will no longer show up as air in the dinopedia
- Wood logs now have the #logs_that_burn data tag
- Plant blocks can now be added to the Composter
- Worktable "cooking" duration now changes correctly on recipe change
- Tar slimes now actually spawn from tar. Previously they would only be able to spawn on the tick the fluid was newly placed
- Villagers in our tent structures no longer spawn with fixed trades and poi sites
- Fossil entities now properly sync their correct model and age on load
- Apex mobs now correctly adjust their bounding box when knocked out
- Mobs can no longer sit at the bottom of the ocean
- Mobs will no longer play their swimming animation while actually standing in water
- Mobs no longer look at the ground while moving (thanks Collinvht)
- Quagga can now drop more than one meat or bone item
- Mobs spawned with their spawn egg now have full food
- Fixed mobs being unable to follow a moving food item
- Fixed food item entities not updating correctly after a mob ate from it
- Fixed various issues in many goals
- Passive feeding mobs no longer eat 100 food/s
- Config variants now no longer stay around after disabling the corresponding config option
- Mobs can now have multiple variants of the same type
- Fixed Mammoths not displaying their variants
- Fixed mob buckets not saving the mob variant
- The player can no longer fall while dismounting from a large mob
- Outdated player configs now properly update their outdated values

## Internal/datapack/resourcepack
- Sleeping textures have been cropped to the size of the head cube
- Each mob is now expected to have only one cube in its `head` (or `eyes`) bone (otherwise don't use cropped sleeping textures)
- Multiple custom DataFixers have been added. One maps the old bone items to minecraft:bone and the other renames the sturgeon
- Due to the removal of most bone items the lang keys for the skull bones have re-added for each mob (instead of just `"item.fossil.bone_skull": "%s Skull"`)
- Variants can now set a different render type via the `renderType` field. Most entity render types are supported (See `VariantRenderTypes#TYPES`)
- Date variants can now be marked as permanent or temporary with the `permanent` field. Temporary variants will disappear once the date condition is no longer met
- Improved some of the debug screens
- Fixed debug renderers not working
- Any gear with the `#fossil:extra_enchant_levels` tag will now have its maximum enchantment level increase by one
- Most item and block textures have been moved into new folders
- Inside the entity_info file of a mob the `canBeRidden` field has been moved to a `riding` block. 
- Additionally, a `moveCamera` field has been added to the `riding` block. If set to true the game while move the camera outwards depending on the size of the mob
- Added a Blockbench plugin for exporting the `assets/animation_data` files responsible for the walk animation speed

## Mod Compatibility
- Farmers delight compat has been reintegrated into our food system via datapack files. In the future conflicts due to missing items will no longer cause a crash and instead will simply be ignored
