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
- Many new particles that will help visualize the mobs' status. A clientside config option has been added to disable them
  - Breathing puffs during sleep
  - Stars for a knocked out apex mob
  - Particles for increased/decreased mood
  - Beached aquatic mobs drip water
  - Mobs coming out of the water will drip water for a short time
- Turning animations for all mobs
  - All mobs now have a turning radius depending on their size
  - They will move their head and tail accordingly using procedural animations
  - Mobs will now use their head to look at targets
  - Aquatic mobs will additionally be able to change their pitch when swimming up and down

### Items
- Added new prehistoric posters for 33 mobs
- Added Scarab Armor
  - Stats: Durability between diamond and netherite. Otherwise, slightly weaker than diamond 
  - Increased enchantability and +1 max level on enchantments (i.e. Protection V instead of IV)
  - Full armor set buffs nearby Friendly Piglins
- Added the Scarab Bow
  - Increased enchantability and +1 max level on enchantments (i.e. Protection V instead of IV)
  - Capable of piercing the hide of an apex creature (see Mechanics)

### Mechanics
#### Riding
- The riding system has been fully reworked
- Bigger mobs now have a larger turning radius and take longer to accelerate
- Turning is now only possible while moving and will slow down the mob
- The riding speed of all mobs has been increased
- A hunger bar has been added to the riding UI
- The riding player can now direct their dino to attack all mobs in front of them
- A proper backwards walking animation will now play while walking backwards
- The player model is now attached to the mob. Animations like walking or breathing will cause the player model to follow
- Sprinting now works properly on multiplayer
- Mobs are now mounted by right-clicking with an empty hand instead of using the whip
  - The new client config option `sneakToRide` lets each player choose to require sneaking while right-clicking instead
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
- Culture Vat recipes no longer have a `fuel` field and accept any Culture Vat fuel
- Machine recipes are now cached, improving performance
- Using Bonemeal on Ferns is more reliable
- Our custom tree leaves now count their neigbours diagonally which will prevent despawning if only connected on the corners. The previous method of spawning invisible leaves has been removed

### Items
- All bones except for the skull and unique bone have been removed. **All removed bone items will be turned into regular bones**
- The unique bone can now be used to change the skeleton displayed by a fossil entity
- Most spawn eggs have new colors matching the colors of the F&A dino eggs
- Lowered the piercing level of javelins. From 16 across all tiers to 1, 2, 4, 6, 8, 16

### Mobs
- Aquilolamna is now a passive feeder
- Diplocaulus is now an amphibian and has a walking animation
- Halved the damage taken from grab attacks
- Changed the eye height and swim height of most mobs
- Mobs now have an improved algorithm for finding food blocks
- Mobs that are too hungry can no longer be ridden
- The White Sturgeon and Beluga Sturgeon can spawn in different sizes
- Improved the performance of larger mobs. Server lag due to crowded mobs should now be fixed
- Flying mobs can now eat while flying
- Flying mobs that can swim will no longer avoid water
- Flying mobs that can't swim (Quetz) will now try to find land further away or else fly out of the current area
- It is no longer possible to ride a flying mob if the server disables flight
- Parts of the mob navigation has been reworked. This should fix the following bugs:
  - Mobs moving into south-east corners over time
  - Mobs getting stuck on fences
  - Small mobs falling into holes
- Made various changes to bounding box sizes and more conditional bounding boxes
- Improved hitboxes for many mobs
- Mammals will now get tamed on birth if the parents owner was nearby
- Elasmotherium now also gets the weakness debuff if it not sheared and in a warm biome

### Animations
- Added support for Catmull-Rom/Smooth easing in animations. GeckoLib only added this in version 4 so until now the 1.18.2 version only ran "limited" animations
- Eating animations can now play on top of other animations like walking
- Fixed multiple issues with animation transitions and additive animations. These should now run smoother
- Fixed animations sometimes not looping
- Some animations will now fade out instead of ending instantly which should help with additive animations
- The walking animation speed of a ridden mob is now properly lined up with its movement speed
- The following mobs have new animations
  - Aquilolamna: swim
  - Brachiosaurus: run, walk
  - Ceratosaurus: run, walk
  - Dimetrodon: run, walk
  - Dodo: walk
  - Edaphosaurus: run, walk
  - Psittacosaurus: walk
  - Tiktaalik: swim, walk
  - Titanis: run, walk
- The sleep animations of Pachyrhinosaurus and Therizinosaurus are now sleep_adult and sleep_baby

### Misc
- It is no longer possible to place blocks in the Anu Lair before defeating Anu
- Almost all texture and sound files have been optimized with [PackSquash](https://github.com/ComunidadAylas/PackSquash) and as a result the file size has been reduced from 29MB to 20MB

## Fixed
- Berry items can now place their bush
- Fixed the loot tables for some plant blocks
- Fixed GrowableFlowerBlock removing blocks above it when bonemealed
- Fixed TallBerryBushBlock being dropped twice when destroyed
- Fixed some blocks having incorrect particles
- Fixed AmphoraVaseBlock dropping its item when destroyed without a tool
- Fixed Permafrost not running its tick logic
- Fixed Fortune 1 not applying on FossilBlock
- Fixed an issue where the Anu Barrier would not render if on the edge of the screen
- Fixed Chicken Soup being consumed twice
- Fixed Chicken Essence being consumed even if the aging as disabled
- Fixed a crash with the thrown bird egg
- Fixed Frozen Meat never returning Rabbit in an Analyzer
- Blocks without a BlockItem will no longer show up as air in the dinopedia
- Wood logs now have the #logs_that_burn data tag
- Plant blocks can now be added to the Composter
- Comparators attached to a Feeder now return their output based on the percentage of food filled 
- Worktable "cooking" duration now changes correctly on recipe change
- Worktables now correctly save which fuel they're using
- Tar slimes now actually spawn from tar. Previously they would only be able to spawn on the tick the fluid was newly placed
- Villagers in our tent structures no longer spawn with fixed trades and poi sites
- Structures will no longer spawn in rivers
- Fossil entities now properly sync their correct model and age on load
- Mobs (including Meganeura) should no longer be able to glitch through walls (hopefully) (~~this is the third or fourth attempt~~)
- Meganeura will no longer keep moving if their navigation fails
- Fixed dinosaur eggs not spawning particles when hatching
- Fixed aquatic eggs not working in water
- Apex mobs now correctly adjust their bounding box when knocked out
- Mobs can no longer sit at the bottom of the ocean
- Mobs will no longer play their swimming animation while actually standing in water
- Mobs no longer look at the ground while moving (thanks Collinvht)
- Quagga can now drop more than one meat or bone item
- Mobs spawned with their spawn egg now have full food
- Mobs will no longer get stuck when hunting an unreachable target
- Mobs will no longer get stuck on incorrect targets. This should hopefully fix the bug where tamed mobs would not help the player
- Mobs will no longer get stuck running to and from a feeder
- Mobs will no longer get stuck when trying to reach an unreachable mating partner
- Flying mobs will no longer get stuck trying to reach a feeder when flying
- Amphibian mobs will no longer get stuck trying to leave the water
- Amphibian mobs will no longer get stuck in an upright rotation
- Fixed navigation issues with the LeaveWater and EnterWater goals
- Fixed mobs moving into south-east corners over time (This will not fix the vanilla bug of mobs climbing to higher places. See https://www.curseforge.com/minecraft/mc-mods/stupid-cow-stop-climbing instead)
- Fixed mobs getting stuck on fences
- Fixed small mobs falling into holes
- The swimming height of mobs will now properly reset
- Fixed Deinonychus and Velociraptor being able to attach themselves to the laser point
- Fixed baby Gallimimus and Megaloceros not being scared when attacked
- Fixed flocking mobs not following the player if they had a nearby leader
- Fixed flocking leaders not finding new if their followers die
- Fixed Mammoth weakness not applying correctly
- Fixed animation issues when flying mobs were taking off from water
- Fixed mobs being unable to follow a moving food item
- Fixed food item entities not updating correctly after a mob ate from it
- Fixed various issues in many goals
- Mobs with cathermal sleep behaviour (day and night) will no longer only sleep once
- Passive feeding mobs no longer eat 100 food/s
- Config variants now no longer stay around after disabling the corresponding config option
- Mobs can now have multiple variants of the same type
- Fixed Mammoths not displaying their variants
- Fixed mob buckets not saving the mob variant
- The player can no longer fall while dismounting from a large mob
- Outdated player configs now properly update their outdated values
- Configs now properly reset to the players values when leaving a server
- Fixed a memory leak in creative tab filters that kept the world loaded
- Fixed tiny aquatic mobs suffocating on mud (1.19.2+)

## Internal/datapack/resourcepack
- Sleeping textures have been cropped to the size of the head cube
- Each mob is now expected to have only one cube in its `head` (or `eyes`) bone (otherwise don't use cropped sleeping textures)
- Multiple custom DataFixers have been added. One maps the old bone items to minecraft:bone and the other renames the sturgeon
- Due to the removal of most bone items the lang keys for the skull bones have re-added for each mob (instead of just `"item.fossil.bone_skull": "%s Skull"`)
- Variants can now set a different render type via the `renderType` field. Most entity render types are supported (See `VariantRenderTypes#TYPES`)
- Date variants can now be marked as permanent or temporary with the `permanent` field. Temporary variants will disappear once the date condition is no longer met
- Improved some of the debug screens
- Fixed debug renderers not working
- Debug actions on a server now require the user to be an operator even if the server allows them
- Any gear with the `#fossil:extra_enchant_levels` tag will now have its maximum enchantment level increase by one
- Most item and block textures have been moved into new folders
- Inside the entity_info file of a mob the `canBeRidden` field has been moved to a `riding` block. 
- Additionally, a `moveCamera` field has been added to the `riding` block. If set to true the game while move the camera outwards depending on the size of the mob
- Added a Blockbench plugin for exporting the `assets/animation_data` files responsible for the walk animation speed
- Dependency management has been to Gradle catalog 
- Culture Vat and Worktable fuels are now data driven with the new `fossil:culture_vat_fuel` and `fossil:worktable_fuel` recipe types (`fuel` ingredient and `duration` in ticks)
- The remaining analyzer recipes are now data driven (bones, eggs, meat)
- Spawning a mob without nbt will no longer spawn a starving male baby
- Added some GameEvent calls that were previously missing. Mostly EAT and ENTITY_PLACE

## Mod Compatibility
- Modded food compat has been reintegrated into our food system via datapack files. In the future conflicts due to missing items will no longer cause a crash and instead will simply be ignored
  - The repo can be found here https://github.com/TeamFossilsArcheology/FossilsArcheologyCompat
  - All Farmer's Delight addons
  - Alex Mobs
  - Create
  - Prehistoric Fauna
- Fixed other mods not being able to set dinos as babys using vanilla methods (For example Mob Control)
- JEI/REI/EMI now show fuel and recipe duration for our recipes