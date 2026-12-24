# Cedar Mountain
### Breaking changes
- All bone items except for skull and unique bones will turn into regular Minecraft bones
- All Sturgeon will transform into the White Sturgeon
- All Failuresaurus will change how their variants are stored
- All Prehistoric Trees will change how their leaves are despawned

**All four of these changes will not be reversed when downgrading**

## Added
### Mobs
- Added 8 new mesozoic creatures
  - Acrocanthosaurus
  - Desmatosuchus
  - Falcarius
  - Gastonia
  - Hybodus
  - Sauropelta
  - Tenontosaurus
  - Utahraptor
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
  - Dodo
  - Ichthyosaurus
  - Parasaurolophus
  - Platybelodon
  - Plesiosaurus
  - Quetzalcoatlus
  - Sarcosuchus
  - Smilodon
  - Spinosaurus
  - Therizinosaurus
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
- Added new prehistoric posters for 33 mobs. To get them craft a blank poster and right click it with dna or craft it directly (in that case you will lose the dna)
- Added Scarab Armor
  - Stats: Durability between diamond and netherite. Otherwise, slightly weaker than diamond 
  - Increased enchantability and +1 max level on enchantments (i.e. Protection V instead of IV)
  - Full armor set buffs nearby Friendly Piglins
- Added the Scarab Bow
  - Increased enchantability and +1 max level on enchantments (i.e. Power VI instead of V)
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
  - To offset that existing Scarab Tools have had their speed and damage nerved and their enchantability raised
- Scarab gear now uses the Scarab Upgrade Smithing Template which can be found: (1.20.1+)
  - in Egyptian Academies
  - in Archeologist Houses
  - as a reward for defeating Anu
#### Peaceful mode
- The Culture Vat recipe now also accepts tar instead of slime balls
- The Bio Goo recipe now also accepts brown and red mushrooms instead of meat
- The Toy Ball recipe now also accepts tar instead of slime balls and feathers or leather instead of string
- Tar Slimes now spawn in Peaceful mode, however they will not attack the player. This can be disabled via config option

### Textures
- All mobs with sleeping textures will now periodically blink
- Added new texture for feathered Ceratosaurus
- Added 7 new mystery variants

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
- The maximum value for the config option `machineMaxEnergy` has been lowered to 32767

### Items
- All bones except for the skull and unique bone have been removed. **All removed bone items will be turned into regular bones**
- The unique bone can now be used to change the skeleton displayed by a fossil entity
- Most spawn eggs have new colors matching the colors of the F&A dino eggs
- Lowered the piercing level of javelins. From 16 across all tiers to 1, 2, 4, 6, 8, 16
- Updated the texture for Megaloceros and Quagga Embryo
- The crafting recipe for Bone Armor has been changed to only use skull, unique and vanilla bones
- Failuresaurus Flesh is now edible (if you consider Rotten Flesh to be edible...)
- The following dna sources have been added or changed:
  - Bamboo: Panda 2.5%
  - Chicken: Ocelot 2.5%. Chicken 100% -> 97.5%
  - Cod: Dolphin 5%. Polar Bear 10% -> 2.5%
  - Feather: Chicken 95% -> 90%. Parrot 5% -> 10%
  - Glow Berries: Bat 2.5%
  - Mutton: Wolf 2.5%. Sheep 100% -> 97.5%
  - Pufferfish: Pufferfish 90% -> 97.5%. Polar Bear 10% -> 2.5%
  - Salmon: Salmon 90% -> 97.5%. Polar Bear 10% -> 2.5%
  - String: Cat 2.5%. Strider 5% -> 2.5%
  - Sweet Berries: Fox 5%
  - Tropical Fish: Axolotl 2.5%. Tropical Fish 90% -> 95%. Polar Bear 10% -> 2.5%
  - Lilypad: Frog: 5% -> 0% (1.19.2+)
  - Froglight blocks: Frog: 50% (1.19.2+)
  - Cactus: Camel 2.5% (1.19.3+)
  - Sniffer Egg: Sniffer 100% -> 0%
  - Snort Pottery Sherd: Sniffer 25%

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
- Added a few more new easter egg sounds and textures
- Friendly Zombie Piglin Changes:
  - They are now spawned when killing a pig or piglin and no longer just on any hit
  - They will no longer be able to attack their owners other tames
  - They will receive a regeneration buff if the owner is wearing full scarab gear
- The amount of meat and bones dropped now depends on the size of the mob, not the age
- Burning fish now drop cooked meat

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
- Multiple changes to advancements:
  - 9 new advancements have been added
  - 5 advancements have been changed to goals
  - 18 advancements have updated titles or descriptions
  - Some advancements have been moved around
- The Creative Tabs have been resorted. The mob items are now sorted by mobs (use the filter to sort by category)
- Some of the names of blocks, advancements and items have fixed

## Fixed
- Fixed berry items not placing their bush block when used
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
- Fixed blocks without a BlockItem showing up as air in the Dinopedia
- Fixed wood logs missing the #logs_that_burn data tag
- Fixed plant blocks not being accepted by the Composter
- Fixed Comparators attached to a Feeder not outputting correctly. They now return their output based on the percentage of food filled 
- Fixed Worktable "cooking" duration not updating when the recipe changes
- Fixed Worktables not saving which fuel they're using
- Fixed Tar Slimes never really spawning from tar. Previously they would only be able to spawn on the tick the fluid was newly placed
- Fixed villagers in our tent structures spawning with fixed trades and poi sites
- Fixed our structures spawning in rivers
- Fixed Hell Ships/Nether Ships spawning in terrain
- Fixed fossil entities not syncing their model and age on load
- Fixed mobs (including Meganeura) glitching through walls (hopefully) (~~this is the third or fourth attempt~~)
- Fixed Meganeura continuing to move when their navigation fails
- Fixed dinosaur eggs not spawning particles when hatching
- Fixed aquatic eggs not working in water
- Fixed dinosaur eggs not saving their `golden egg` status
- Fixed Apex mobs not adjusting their bounding box when knocked out
- Fixed the loot tables for fish
- Fixed mobs being able to sit at the bottom of the ocean
- Fixed mobs playing their swimming animation while standing in water
- Fixed amphibian mobs sometimes not playing their sit animation
- Fixed mobs looking at the ground while moving (thanks Collinvht)
- Fixed Quagga dropping at most one meat or bone item
- Fixed mobs spawned from a spawn egg not having full food
- Fixed mobs getting stuck when hunting an unreachable target
- Fixed mobs getting stuck on incorrect targets. This should hopefully fix the bug where tamed mobs would not help the player
- Fixed mobs getting stuck running to and from a Feeder
- Fixed mobs getting stuck when trying to reach an unreachable mating partner
- Fixed flying mobs getting stuck when trying to reach a Feeder
- Fixed amphibian mobs getting stuck when trying to leave the water
- Fixed amphibian mobs getting stuck in an upright rotation
- Fixed amphibian mobs getting stuck when trying to reach disconnected water
- Fixed amphibian mobs getting stuck on walls and in narrow passages
- Fixed navigation issues with the LeaveWater and EnterWater goals
- Fixed mobs moving into south-east corners over time (This will not fix the vanilla bug of mobs climbing to higher places. See https://www.curseforge.com/minecraft/mc-mods/stupid-cow-stop-climbing instead)
- Fixed mobs getting stuck on fences
- Fixed small mobs falling into holes
- Fixed the swimming height of mobs not resetting
- Fixed aquatic mobs teleporting onto land when following their owner
- Fixed Deinonychus and Velociraptor being able to attach themselves to the laser point
- Fixed baby Gallimimus and Megaloceros not being scared when attacked
- Fixed flocking mobs not following the player if they had a nearby leader
- Fixed flocking leaders not finding new if their followers die
- Fixed Mammoth weakness not applying correctly
- Fixed animation issues when flying mobs were taking off from water
- Fixed mobs being unable to follow a moving food item
- Fixed food item entities not updating correctly after a mob ate from it
- Fixed various issues in many goals
- Fixed mobs with cathemeral sleep behaviour (day and night) only ever sleeping once
- Fixed passive feeding mobs eating 100 food/s
- Fixed config variants staying around after disabling the corresponding config option
- Fixed mobs not being able to have multiple variants of the same type
- Fixed Mammoths not displaying their variants
- Fixed mob buckets not saving the mob variant
- Fixed the player falling when dismounting from a large mob
- Fixed outdated player configs not updating their outdated values
- Fixed configs not resetting to the player's values when leaving a server
- Fixed a memory leak in creative tab filters that kept the world loaded
- Fixed time in Anu Lair and Treasure Room dimension
- Fixed some issues when teleporting out from the Anu Lair using the portal
- Fixed mobs still being able to sit or sleep with their AI disabled
- Fixed P**sit**tacosaurus playing a random animation while sitting
- Fixed tiny aquatic mobs suffocating on mud (1.19.2+)
- Fixed the rarity of aztec temples (1.19.3+)
- Fixed structures generating in the ground (1.19.3+)

## Internal/API
- Multiple custom DataFixers have been added:
  - ItemBoneFix maps the old bone items to minecraft:bone
  - SturgeonRenameFix renames the sturgeon to white_sturgeon
  - InvisibleLeavesFix removes the old invisible leaves
  - FailuresaurusVariantFix maps the failuresaurus variants to the new data driven schema
- Improved some of the debug screens
- Fixed debug renderers not working
- Debug actions on a server now require the user to be an operator even if the server allows them
- Dependency management has been moved to Gradle catalog
- Spawning a mob without nbt will no longer spawn a starving male baby
- Added some GameEvent calls that were previously missing. Mostly EAT and ENTITY_PLACE
- Some methods have been deprecated

## Datapack/Resourcepack
- Sleeping textures have been cropped to the size of the head cube
  - Each mob is now expected to have only one cube in its `head` (or `eyes`) bone (otherwise don't use cropped sleeping textures)
- Due to the removal of most bone items the lang keys for the skull bones have re-added for each mob (instead of just `"item.fossil.bone_skull": "%s Skull"`)
- Variants can now set a different render type via the `renderType` field. Most entity render types are supported (See `VariantRenderTypes#TYPES`)
- Date variants can now be marked as permanent or temporary with the `permanent` field. Temporary variants will disappear once the date condition is no longer met
- Variants now also work for Fish, Quagga and Trilobite
- Broken Variant will now be logged instead of breaking loading
- Variants have been moved to `data/<namespace>/fossil/variants/<entity>/<variant>.json`. Files in the old `data/fossil/variants` folder are still loaded
  - Variants can now be added outside the `fossil` namespace and in subfolders
- Temporary date variants are now also applied when a mob spawns and are only rolled again after reloading the world
- The `nbt` variant condition now also works with `/summon`
- Any gear with the `#fossil:extra_enchant_levels` tag will now have its maximum enchantment level increase by one
- Most item and block textures have been moved into new folders
- Most machine textures have been renamed and Sifter is now a `HorizontalDirectionalBlock`
- The `entity_info` file has new entries:
  - The `canBeRidden` field has been moved to a `riding` block
  - The order item of a mob can now be set with `orderItem`
  - The turn speed of a mob can be set with `turnSpeedBase` and `turnSpeedMax`. If the value is 0 or not set it will be calculated based on size
- Additionally, a `moveCamera` field has been added to the `riding` block. If set to true the game while move the camera outwards depending on the size of the mob
- Added a Blockbench plugin for exporting the `assets/animation_data` files responsible for the walk animation speed
- Culture Vat and Worktable fuels are now data driven with the new `fossil:culture_vat_fuel` and `fossil:worktable_fuel` recipe types (`fuel` ingredient and `duration` in ticks)
- The remaining analyzer recipes are now data driven (bones, eggs, meat)
- The tags `#fossil:meat_uncooked` and `#fossil:meat_cooked` no longer hold the fish meat which have been moved into `#fossil:fish_uncooked` and `#fossil:fish_cooked`
- The tags `#fossil:bio_goo_organics` and `#fossil:sticky_binders` have been added which are the flesh and slime ball replacements for our recipes
- The tags `#fossil:bones_all`, `#fossil:bones_arm`, `#fossil:bones_foot`, `#fossil:bones_leg`, `#fossil:bones_ribcage`, `#fossil:bones_tail` and `#fossil:bones_vertebrae` have been removed
- Failuresaurus variants are now data driven with item tags. Each dna item tag in the `failuresaurus_variants/` folder will have a matching failuresaurus variant
  - The model, texture and animation files will be based on the name of the tag so `#namespace:name.json` in `data/namespace/tags/items/failuresaurus_variants/name.json` will be
    - `assets/namespace/geo/entity/failuresaurus_name.geo.json`
    - `assets/namespace/textures/entity/failuresaurus/failuresaurus_name.png`
    - `assets/namespace/animations/failuresaurus_name.animation.json` (Or `animations/entity/` in GeckoLib 4 ie 1.19.3+)
  - I would recommend putting new variants/item tags outside the `fossil` namespace
- The food system has received a major overhaul and now uses a new data format
  - Datapacks using the old format will still load for now however I recommend switching to the new format
  - For a detailed explanation see https://github.com/TeamFossilsArcheology/FossilsArcheologyRevival/wiki/food-and-diets
- Our [Developer Wiki](https://github.com/TeamFossilsArcheology/FossilsArcheologyRevival/wiki) has updated pages on Mob data, recipes, resource packs, tags and texture variants

## Mod Compatibility
- Modded food compat has been reintegrated into our food system via datapack files. In the future conflicts due to missing items will no longer cause a crash and instead will simply be ignored
  - The repo can be found here https://github.com/TeamFossilsArcheology/FossilsArcheologyCompat
  - All Farmer's Delight addons
  - Alex Mobs
  - Create
  - Prehistoric Fauna
  - Untamed Wilds
- Fixed other mods not being able to set dinos as babys using vanilla methods (For example Mob Control)
- JEI/REI/EMI now show fuel and recipe duration for our recipes
- The minimum version for geckolib has been increased to 3.0.73 (Fabric) and 3.0.55 (Forge)
