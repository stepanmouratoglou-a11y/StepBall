package com.stepan.stepball.model

/**
 * Catalog of 320+ distinct, real-time trackable Daily Matchday Objectives across every StepHub
 * mode, arcade challenge, StepCard milestone, and classic quiz activity.
 */
object DailyObjectivesCatalog {

    val allTemplates: List<DailyObjectiveSpec> by lazy {
        buildList {
            fun addBatch(
                type: DailyObjectiveType,
                entries: List<Triple<String, String, Pair<Int, DailyObjectiveReward>>>
            ) {
                entries.forEachIndexed { idx, (title, subtitle, targetAndReward) ->
                    add(
                        DailyObjectiveSpec(
                            id = "${type.id}_v${idx + 1}",
                            type = type,
                            title = title,
                            subtitle = subtitle,
                            target = targetAndReward.first,
                            reward = targetAndReward.second
                        )
                    )
                }
            }

            // 1. StepDraft XI (18 templates)
            addBatch(
                DailyObjectiveType.DRAFT_XI,
                listOf(
                    Triple("Build 1 StepDraft XI", "Draft a full 11 & play a 60s match", 1 to DailyObjectiveReward.Coins(50)),
                    Triple("Tactical Architect", "Complete 1 StepDraft XI matchday", 1 to DailyObjectiveReward.Xp(80)),
                    Triple("Double Draft Day", "Build and simulate 2 StepDraft XIs", 2 to DailyObjectiveReward.Coins(95)),
                    Triple("Squad Mastermind", "Complete 2 StepDraft XI simulations", 2 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Draft Hat-Trick", "Finish 3 StepDraft XI squads today", 3 to DailyObjectiveReward.Coins(140)),
                    Triple("Chemistry Lab", "Enter StepDraft XI and finish 1 match", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Formation Tinkerer", "Test your tactics in 2 StepDraft XIs", 2 to DailyObjectiveReward.Xp(120)),
                    Triple("Starting XI Specialist", "Complete 1 full 11-player draft", 1 to DailyObjectiveReward.Coins(50)),
                    Triple("Transfer Draft Sprint", "Play 2 quick StepDraft XI runs", 2 to DailyObjectiveReward.Coins(90)),
                    Triple("Lineup Builder", "Lock in a StepDraft XI and kick off", 1 to DailyObjectiveReward.Xp(75)),
                    Triple("Pre-Season Prep", "Sim 3 StepDraft XI matches today", 3 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Matchday XI Routine", "Complete 1 StepDraft XI fixture", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Midfield Link-Up", "Draft 2 squads with full chemistry", 2 to DailyObjectiveReward.Coins(100)),
                    Triple("Attacking Blueprint", "Simulate 1 StepDraft XI match", 1 to DailyObjectiveReward.Xp(85)),
                    Triple("Captain's Selection", "Assemble 2 StepDraft XI teams", 2 to DailyObjectiveReward.Xp(130)),
                    Triple("Club Director Draft", "Complete 1 StepDraft XI challenge", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Back-to-Back Drafts", "Finish 2 StepDraft XI games today", 2 to DailyObjectiveReward.Coins(95)),
                    Triple("Ultimate Draft Marathon", "Complete 3 StepDraft XI runs", 3 to DailyObjectiveReward.Xp(175))
                )
            )

            // 2. Higher or Lower Streak (18 templates)
            addBatch(
                DailyObjectiveType.HIGHER_LOWER_STREAK,
                listOf(
                    Triple("Hit a 3-Streak in Higher or Lower", "Chain 3 right stat calls in one run", 3 to DailyObjectiveReward.Coins(45)),
                    Triple("Warm-Up Streak (4)", "Reach a 4-streak in Higher or Lower", 4 to DailyObjectiveReward.Xp(70)),
                    Triple("Hit a 5-Streak in Higher or Lower", "Reach 5+ correct in a single run", 5 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Six in a Row", "Hit a 6-streak in Higher or Lower", 6 to DailyObjectiveReward.Coins(85)),
                    Triple("Lucky Seven Streak", "Reach 7 consecutive Higher or Lower calls", 7 to DailyObjectiveReward.Coins(100)),
                    Triple("Unstoppable 8-Streak", "Chain 8 right calls in Higher or Lower", 8 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Stat Scout Warmup", "Get a 3-streak in Higher or Lower", 3 to DailyObjectiveReward.Xp(65)),
                    Triple("Stat Comparison Pro", "Reach a 5-streak in Higher or Lower", 5 to DailyObjectiveReward.Coins(75)),
                    Triple("Heat Check (6)", "Push Higher or Lower to a 6-streak", 6 to DailyObjectiveReward.Xp(110)),
                    Triple("Hot Hand (4)", "Score 4 straight in Higher or Lower", 4 to DailyObjectiveReward.Coins(60)),
                    Triple("OVR Instinct", "Reach a 5-streak comparing StepCards", 5 to DailyObjectiveReward.Xp(95)),
                    Triple("Double-Digit Chase (9)", "Reach a 9-streak in Higher or Lower", 9 to DailyObjectiveReward.Coins(135)),
                    Triple("Master of Stats (10)", "Hit an epic 10-streak in Higher or Lower", 10 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Quick Fire Trio", "Chain 3 answers in Higher or Lower", 3 to DailyObjectiveReward.Coins(45)),
                    Triple("Momentum Builder (4)", "Reach 4 in a row in Higher or Lower", 4 to DailyObjectiveReward.Xp(75)),
                    Triple("Sharp Eye (5)", "Nail 5 straight Higher or Lower picks", 5 to DailyObjectiveReward.Coins(75)),
                    Triple("Fire Streak (7)", "Hit a 7-streak in Higher or Lower", 7 to DailyObjectiveReward.Xp(125)),
                    Triple("Elite Intuition (8)", "Reach an 8-streak in Higher or Lower", 8 to DailyObjectiveReward.Coins(120))
                )
            )

            // 3. StepCard Clash Wins (18 templates)
            addBatch(
                DailyObjectiveType.CLASH_WIN,
                listOf(
                    Triple("Win 1 StepCard Clash", "Beat the AI in a 5-round stat duel", 1 to DailyObjectiveReward.Xp(75)),
                    Triple("Clash Champion", "Claim 1 StepCard Clash victory", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Double Clash Victory", "Win 2 StepCard Clash duels today", 2 to DailyObjectiveReward.Coins(100)),
                    Triple("Card Duelist", "Defeat the AI in 2 Clash matches", 2 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Clash Hat-Trick", "Win 3 StepCard Clash battles today", 3 to DailyObjectiveReward.Coins(145)),
                    Triple("Stat Warfare", "Outsmart the AI in 1 StepCard Clash", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Binder Battle", "Win 1 StepCard Clash match", 1 to DailyObjectiveReward.Xp(80)),
                    Triple("Tactical Duel", "Take 2 StepCard Clash wins today", 2 to DailyObjectiveReward.Xp(125)),
                    Triple("Arena Dominance", "Win 3 StepCard Clash fixtures", 3 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("First Blood in Clash", "Secure 1 StepCard Clash victory", 1 to DailyObjectiveReward.Coins(50)),
                    Triple("Back-to-Back Duels", "Win 2 StepCard Clash matches", 2 to DailyObjectiveReward.Coins(95)),
                    Triple("Clutch Stat Pick", "Win 1 StepCard Clash duel", 1 to DailyObjectiveReward.Xp(85)),
                    Triple("Card Tactician", "Win 2 StepCard Clash games", 2 to DailyObjectiveReward.Coins(105)),
                    Triple("Unbeatable Deck", "Win 3 StepCard Clash duels", 3 to DailyObjectiveReward.Xp(165)),
                    Triple("ATK vs DEF Mastery", "Claim 1 StepCard Clash win", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Midweek Duel", "Beat the AI once in StepCard Clash", 1 to DailyObjectiveReward.Xp(75)),
                    Triple("Rival Sweeper", "Win 2 StepCard Clash rounds", 2 to DailyObjectiveReward.Xp(120)),
                    Triple("Clash Legend", "Win 3 StepCard Clash battles", 3 to DailyObjectiveReward.Coins(150))
                )
            )

            // 4. Mystery StepCard Solves (18 templates)
            addBatch(
                DailyObjectiveType.MYSTERY_SOLVE,
                listOf(
                    Triple("Identify 2 Mystery StepCards", "Unmask 2 hidden cards from stat bars", 2 to DailyObjectiveReward.Coins(50)),
                    Triple("Identify 3 Mystery StepCards", "Solve 3 hidden cards today", 3 to DailyObjectiveReward.Coins(65)),
                    Triple("Mystery Detective (4)", "Unmask 4 Mystery StepCards today", 4 to DailyObjectiveReward.Xp(100)),
                    Triple("Clean Sweep Detective (5)", "Identify 5 Mystery StepCards today", 5 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Stat-Bar Sleuth (6)", "Solve 6 Mystery StepCards today", 6 to DailyObjectiveReward.Coins(115)),
                    Triple("Master Profiler (8)", "Identify 8 Mystery StepCards today", 8 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("First Clue Solver", "Solve 2 Mystery StepCards", 2 to DailyObjectiveReward.Xp(70)),
                    Triple("Hidden Gem Hunter", "Identify 3 Mystery StepCards", 3 to DailyObjectiveReward.Xp(90)),
                    Triple("No-Face Expert", "Solve 4 Mystery StepCards", 4 to DailyObjectiveReward.Coins(85)),
                    Triple("Scout's Intuition", "Unmask 3 Mystery StepCards", 3 to DailyObjectiveReward.Coins(70)),
                    Triple("Five-Card Sweep", "Solve 5 Mystery StepCards today", 5 to DailyObjectiveReward.Coins(100)),
                    Triple("Shadow Striker ID", "Identify 2 Mystery StepCards", 2 to DailyObjectiveReward.Coins(50)),
                    Triple("Deep Dossier", "Solve 6 Mystery StepCards", 6 to DailyObjectiveReward.Xp(140)),
                    Triple("Rapid Recognition", "Identify 3 Mystery StepCards", 3 to DailyObjectiveReward.Coins(65)),
                    Triple("Card Silhouette Pro", "Solve 4 Mystery StepCards today", 4 to DailyObjectiveReward.Xp(105)),
                    Triple("Mystery Marathon", "Unmask 7 Mystery StepCards", 7 to DailyObjectiveReward.Coins(130)),
                    Triple("Radar & Stats", "Identify 5 Mystery StepCards", 5 to DailyObjectiveReward.Xp(120)),
                    Triple("Grand Unmasker", "Solve 10 Mystery StepCards today", 10 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack"))
                )
            )

            // 5. Open StepPacks (16 templates)
            addBatch(
                DailyObjectiveType.OPEN_PACK,
                listOf(
                    Triple("Open 1 StepPack", "Claim your Free Daily Pack or buy one", 1 to DailyObjectiveReward.Xp(55)),
                    Triple("Daily Pack Ritual", "Rip open 1 StepPack today", 1 to DailyObjectiveReward.Coins(45)),
                    Triple("Double Pack Drop", "Open 2 StepPacks today", 2 to DailyObjectiveReward.Coins(85)),
                    Triple("Binder Expansion", "Open 2 StepPacks to grow your squad", 2 to DailyObjectiveReward.Xp(105)),
                    Triple("Pack Frenzy (3)", "Open 3 StepPacks today", 3 to DailyObjectiveReward.Coins(130)),
                    Triple("Fresh Signing", "Open 1 StepPack in the Vault or Binder", 1 to DailyObjectiveReward.Coins(50)),
                    Triple("Walkout Hunter", "Open 2 StepPacks chasing a StepLegend", 2 to DailyObjectiveReward.Coins(90)),
                    Triple("Morning Pack Pull", "Claim or open 1 StepPack", 1 to DailyObjectiveReward.Xp(60)),
                    Triple("Collector's Habit", "Open 1 StepPack today", 1 to DailyObjectiveReward.Coins(45)),
                    Triple("Scout Delivery", "Open 2 StepPacks today", 2 to DailyObjectiveReward.Xp(110)),
                    Triple("Triple Walkout Hunt", "Open 3 StepPacks today", 3 to DailyObjectiveReward.Xp(150)),
                    Triple("Binder Boost", "Rip 1 StepPack today", 1 to DailyObjectiveReward.Coins(50)),
                    Triple("Squad Depth", "Open 2 StepPacks", 2 to DailyObjectiveReward.Coins(95)),
                    Triple("Pack Collector", "Open 1 StepPack from any tier", 1 to DailyObjectiveReward.Xp(65)),
                    Triple("Gold Rush", "Open 3 StepPacks today", 3 to DailyObjectiveReward.Coins(135)),
                    Triple("New Recruit", "Open 1 StepPack", 1 to DailyObjectiveReward.Coins(45))
                )
            )

            // 6. Road to the Final Stages (16 templates)
            addBatch(
                DailyObjectiveType.ROAD_TO_FINAL_STAGE,
                listOf(
                    Triple("Play 1 Road to the Final Stage", "Complete any Cup knockout stage", 1 to DailyObjectiveReward.Coins(65)),
                    Triple("Knockout Challenger", "Finish 1 stage in Road to the Final", 1 to DailyObjectiveReward.Xp(90)),
                    Triple("Cup Momentum (2)", "Complete 2 Road to the Final stages", 2 to DailyObjectiveReward.Coins(115)),
                    Triple("Deep Cup Run (3)", "Play 3 stages in Road to the Final", 3 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("European Night", "Play 1 Road to the Final fixture", 1 to DailyObjectiveReward.Coins(65)),
                    Triple("Bracket Climber", "Complete 2 Road to the Final stages", 2 to DailyObjectiveReward.Xp(140)),
                    Triple("Floodlight Focus", "Finish 1 Road to the Final quiz", 1 to DailyObjectiveReward.Xp(85)),
                    Triple("Road to Glory", "Play 2 Cup stages today", 2 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Group Stage Grind", "Play 1 Road to the Final stage", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Semi-Final Spirit", "Complete 2 Road to the Final stages", 2 to DailyObjectiveReward.Coins(110)),
                    Triple("Cup Specialist", "Finish 3 stages in Road to the Final", 3 to DailyObjectiveReward.Coins(160)),
                    Triple("Stadium Tour", "Complete 1 Road to the Final venue", 1 to DailyObjectiveReward.Coins(65)),
                    Triple("Knockout Pressure", "Play 1 Road to the Final stage", 1 to DailyObjectiveReward.Xp(95)),
                    Triple("Double Leg Hero", "Play 2 Road to the Final stages", 2 to DailyObjectiveReward.Coins(120)),
                    Triple("Trophy Chase", "Complete 1 Road to the Final match", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Cup Contender", "Finish 3 Road to the Final stages", 3 to DailyObjectiveReward.Xp(190))
                )
            )

            // 7. StepShootout Matches (18 templates)
            addBatch(
                DailyObjectiveType.SHOOTOUT_MATCH,
                listOf(
                    Triple("Play 1 StepShootout", "Step up to the spot vs the AI keeper", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Penalty Nerves", "Complete 1 StepShootout match", 1 to DailyObjectiveReward.Xp(80)),
                    Triple("Double Shootout", "Play 2 StepShootout matches today", 2 to DailyObjectiveReward.Coins(100)),
                    Triple("Spot-Kick Marathon", "Complete 3 StepShootout matches", 3 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Floodlight Spot-Kick", "Play 1 StepShootout duel", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Cool Under Pressure", "Finish 2 StepShootout games", 2 to DailyObjectiveReward.Xp(125)),
                    Triple("12-Zone Sniper", "Complete 1 StepShootout match", 1 to DailyObjectiveReward.Xp(85)),
                    Triple("Keeper's Nightmare", "Play 3 StepShootouts today", 3 to DailyObjectiveReward.Coins(145)),
                    Triple("Sudden Death Ready", "Complete 1 StepShootout session", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Back-to-Back Penalties", "Play 2 StepShootouts", 2 to DailyObjectiveReward.Coins(95)),
                    Triple("Penalty Box Ice", "Finish 1 StepShootout round", 1 to DailyObjectiveReward.Xp(75)),
                    Triple("Five-Kick Focus", "Complete 2 StepShootout duels", 2 to DailyObjectiveReward.Xp(130)),
                    Triple("Stadium Spotlight", "Play 1 StepShootout match", 1 to DailyObjectiveReward.Coins(50)),
                    Triple("Shootout Regular", "Play 3 StepShootouts today", 3 to DailyObjectiveReward.Xp(170)),
                    Triple("Spot-Kick Specialist", "Complete 2 StepShootouts", 2 to DailyObjectiveReward.Coins(105)),
                    Triple("Net Ripper", "Play 1 StepShootout game", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Night-Game Finisher", "Play 2 StepShootout matches", 2 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Penalty Legend", "Play 4 StepShootout matches today", 4 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack"))
                )
            )

            // 8. StepShootout Top Bins (16 templates)
            addBatch(
                DailyObjectiveType.SHOOTOUT_TOP_BINS,
                listOf(
                    Triple("Score 1 Top Bins", "Answer under 2s in StepShootout", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Score 2 Top Bins", "Hit 2 rapid Top Bins finishes today", 2 to DailyObjectiveReward.Coins(85)),
                    Triple("Top Bins Hat-Trick (3)", "Fire 3 Top Bins goals in StepShootout", 3 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Postage Stamp Sniper (4)", "Score 4 Top Bins strikes today", 4 to DailyObjectiveReward.Coins(130)),
                    Triple("Lightning Finisher (5)", "Nail 5 Top Bins penalties today", 5 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Quick Draw Finish", "Hit 1 Top Bins shot under 2 seconds", 1 to DailyObjectiveReward.Xp(80)),
                    Triple("Upper-90 Precision", "Score 2 Top Bins in StepShootout", 2 to DailyObjectiveReward.Xp(115)),
                    Triple("Rapid Reflexes (3)", "Score 3 Top Bins today", 3 to DailyObjectiveReward.Coins(110)),
                    Triple("Unsaveable Corner", "Land 1 Top Bins finish", 1 to DailyObjectiveReward.Coins(50)),
                    Triple("Double Upper-90", "Score 2 Top Bins goals", 2 to DailyObjectiveReward.Coins(85)),
                    Triple("Golden Flash (3)", "Trigger 3 Top Bins flashes today", 3 to DailyObjectiveReward.Xp(140)),
                    Triple("Blistering Pace (4)", "Score 4 Top Bins strikes", 4 to DailyObjectiveReward.Xp(165)),
                    Triple("Instant Strike", "Nail 1 Top Bins penalty", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Corner Specialist (2)", "Hit 2 Top Bins finishes", 2 to DailyObjectiveReward.Coins(90)),
                    Triple("Clinical Cannon (3)", "Score 3 Top Bins in StepShootout", 3 to DailyObjectiveReward.Coins(115)),
                    Triple("Worldie Machine (5)", "Hit 5 Top Bins finishes today", 5 to DailyObjectiveReward.Coins(160))
                )
            )

            // 9. StepRadar Wins (16 templates)
            addBatch(
                DailyObjectiveType.RADAR_WIN,
                listOf(
                    Triple("Lock On 1 StepRadar Target", "Deduce the hidden star in StepRadar", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Radar Scout", "Win 1 round of StepRadar", 1 to DailyObjectiveReward.Xp(85)),
                    Triple("Double Radar Lock", "Identify 2 hidden stars in StepRadar", 2 to DailyObjectiveReward.Coins(110)),
                    Triple("Master Scout (3)", "Win 3 StepRadar rounds today", 3 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Chief Scout (4)", "Lock onto 4 StepRadar targets today", 4 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Transfer Clues Pro", "Win 1 StepRadar puzzle", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Global Scouting", "Solve 2 StepRadar targets", 2 to DailyObjectiveReward.Xp(135)),
                    Triple("Daily Radar Check", "Lock onto 1 StepRadar footballer", 1 to DailyObjectiveReward.Xp(80)),
                    Triple("Sharp Radar", "Win 2 StepRadar rounds today", 2 to DailyObjectiveReward.Coins(105)),
                    Triple("Attribute Analyst", "Identify 1 footballer in StepRadar", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Triple Target Lock", "Solve 3 StepRadar puzzles today", 3 to DailyObjectiveReward.Coins(150)),
                    Triple("Nation & League Pro", "Win 1 StepRadar game", 1 to DailyObjectiveReward.Xp(90)),
                    Triple("Scouting Network", "Lock on 2 StepRadar targets", 2 to DailyObjectiveReward.Coins(110)),
                    Triple("Hidden Star Finder", "Solve 3 StepRadar rounds", 3 to DailyObjectiveReward.Xp(175)),
                    Triple("Clean Deduction", "Win 1 StepRadar puzzle", 1 to DailyObjectiveReward.Coins(65)),
                    Triple("Elite Radar Sweep", "Identify 4 footballers in StepRadar", 4 to DailyObjectiveReward.Coins(180))
                )
            )

            // 10. VAR Referee Accurate Calls (18 templates)
            addBatch(
                DailyObjectiveType.VAR_CALLS,
                listOf(
                    Triple("Make 5 Accurate VAR Calls", "Nail 5 offside or penalty calls in VAR Referee", 5 to DailyObjectiveReward.Coins(55)),
                    Triple("Sharp Linesman (8)", "Get 8 accurate decisions in VAR Referee", 8 to DailyObjectiveReward.Coins(85)),
                    Triple("Stockley Park Ace (10)", "Make 10 accurate VAR calls today", 10 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Millimeter Vision (15)", "Rack up 15 accurate VAR Referee calls", 15 to DailyObjectiveReward.Coins(135)),
                    Triple("Chief VAR Official (20)", "Make 20 accurate VAR calls today", 20 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Offside Trap Watcher", "Get 6 accurate calls in VAR Referee", 6 to DailyObjectiveReward.Xp(85)),
                    Triple("Freeze-Frame Focus", "Make 8 accurate VAR calls", 8 to DailyObjectiveReward.Xp(110)),
                    Triple("Penalty Box Judge", "Make 5 accurate VAR Referee calls", 5 to DailyObjectiveReward.Coins(55)),
                    Triple("Zero Controversy", "Reach 10 accurate VAR decisions today", 10 to DailyObjectiveReward.Coins(100)),
                    Triple("Golden Whistle Form", "Make 12 accurate VAR calls today", 12 to DailyObjectiveReward.Xp(140)),
                    Triple("Quick Whistle (6)", "Call 6 incidents accurately in VAR", 6 to DailyObjectiveReward.Coins(65)),
                    Triple("Laser Line Expert", "Get 14 accurate VAR Referee calls", 14 to DailyObjectiveReward.Coins(125)),
                    Triple("Match Official Shift", "Make 8 accurate VAR calls", 8 to DailyObjectiveReward.Coins(85)),
                    Triple("Booth Perfection", "Nail 16 accurate VAR calls today", 16 to DailyObjectiveReward.Xp(165)),
                    Triple("Clean Tackle Spotter", "Make 7 accurate VAR decisions", 7 to DailyObjectiveReward.Coins(75)),
                    Triple("VAR Marathon (18)", "Make 18 accurate VAR calls today", 18 to DailyObjectiveReward.Coins(155)),
                    Triple("Touchline Assistant", "Get 5 accurate VAR calls", 5 to DailyObjectiveReward.Xp(75)),
                    Triple("Referee of the Day", "Reach 12 accurate VAR Referee calls", 12 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack"))
                )
            )

            // 11. Touchline Manager Matches (16 templates)
            addBatch(
                DailyObjectiveType.MANAGER_MATCH,
                listOf(
                    Triple("Coach 1 Touchline Match", "Manage a full 90' match in Touchline Manager", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Dugout Debut", "Complete 1 Touchline Manager fixture", 1 to DailyObjectiveReward.Xp(85)),
                    Triple("Double Matchweek", "Coach 2 Touchline Manager matches", 2 to DailyObjectiveReward.Coins(110)),
                    Triple("Gegenpress Masterclass", "Finish 2 Touchline Manager games", 2 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Manager's Treble (3)", "Coach 3 Touchline Manager fixtures today", 3 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Touchline Tactician", "Play 1 Touchline Manager game", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Super-Sub Strategist", "Manage 2 Touchline matches today", 2 to DailyObjectiveReward.Xp(130)),
                    Triple("Low Block Specialist", "Complete 1 Touchline Manager match", 1 to DailyObjectiveReward.Xp(80)),
                    Triple("Rival Coach Duel", "Coach 2 Touchline Manager games", 2 to DailyObjectiveReward.Coins(115)),
                    Triple("Set-Piece General", "Play 1 Touchline Manager fixture", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Full 90' Focus", "Complete 3 Touchline Manager matches", 3 to DailyObjectiveReward.Coins(155)),
                    Triple("Identity Club Pride", "Lead your club in 1 Touchline match", 1 to DailyObjectiveReward.Coins(65)),
                    Triple("Derby Day Gaffer", "Manage 2 Touchline matches today", 2 to DailyObjectiveReward.Coins(110)),
                    Triple("Tactical Flexibility", "Finish 1 Touchline Manager game", 1 to DailyObjectiveReward.Xp(90)),
                    Triple("Manager of the Match", "Complete 3 Touchline Manager matches", 3 to DailyObjectiveReward.Xp(180)),
                    Triple("Clubhouse Boss", "Coach 1 Touchline Manager fixture", 1 to DailyObjectiveReward.Coins(60))
                )
            )

            // 12. The Treble Challenge (14 templates)
            addBatch(
                DailyObjectiveType.TREBLE_MATCH,
                listOf(
                    Triple("Enter The Treble Challenge", "Play 1 run of The Treble Challenge", 1 to DailyObjectiveReward.Coins(65)),
                    Triple("Three-Life Survivor", "Complete 1 Treble Challenge attempt", 1 to DailyObjectiveReward.Xp(90)),
                    Triple("Treble Double Attempt", "Play 2 Treble Challenge runs today", 2 to DailyObjectiveReward.Coins(120)),
                    Triple("Continental Chase", "Enter The Treble Challenge once", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Cup & League Grit", "Play 2 Treble Challenge runs", 2 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Treble Persistence", "Attempt 3 Treble Challenge runs today", 3 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Shield Hunter", "Play 1 run of The Treble Challenge", 1 to DailyObjectiveReward.Xp(85)),
                    Triple("Champions Finalist", "Complete 2 Treble runs today", 2 to DailyObjectiveReward.Xp(140)),
                    Triple("Domestic Double Push", "Play 1 Treble Challenge run", 1 to DailyObjectiveReward.Coins(65)),
                    Triple("Marathon Mentality", "Play 2 Treble Challenge runs", 2 to DailyObjectiveReward.Coins(115)),
                    Triple("Silverware Seeker", "Enter The Treble Challenge once", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("No Surrender", "Play 3 Treble runs today", 3 to DailyObjectiveReward.Coins(165)),
                    Triple("Treble Contender", "Finish 1 Treble Challenge run", 1 to DailyObjectiveReward.Xp(95)),
                    Triple("Historic Campaign", "Play 2 Treble Challenge runs", 2 to DailyObjectiveReward.Coins(120))
                )
            )

            // 13. Step d'Or Gauntlet Correct Answers (16 templates)
            addBatch(
                DailyObjectiveType.GAUNTLET_CORRECT,
                listOf(
                    Triple("Score 4 in Step d'Or Gauntlet", "Answer 4 era questions right in Gauntlet", 4 to DailyObjectiveReward.Coins(55)),
                    Triple("Gauntlet Climber (6)", "Answer 6 Step d'Or Gauntlet questions right", 6 to DailyObjectiveReward.Coins(80)),
                    Triple("Boss Slayer (8)", "Get 8 correct answers in Step d'Or Gauntlet", 8 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Legends Scholar (10)", "Answer 10 Gauntlet questions right today", 10 to DailyObjectiveReward.Coins(125)),
                    Triple("Gala Mastermind (15)", "Get 15 correct answers in Step d'Or Gauntlet", 15 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("1990s & 2000s Historian", "Answer 5 Gauntlet questions right", 5 to DailyObjectiveReward.Xp(85)),
                    Triple("Golden Era Ace", "Get 7 right in Step d'Or Gauntlet", 7 to DailyObjectiveReward.Xp(110)),
                    Triple("Boss Round Nerves", "Answer 6 Step d'Or Gauntlet questions", 6 to DailyObjectiveReward.Coins(80)),
                    Triple("Football Encyclopedia", "Reach 12 correct Gauntlet answers today", 12 to DailyObjectiveReward.Coins(140)),
                    Triple("Gala Contender", "Answer 4 Gauntlet questions right", 4 to DailyObjectiveReward.Xp(75)),
                    Triple("Era Jumper (8)", "Score 8 right in Step d'Or Gauntlet", 8 to DailyObjectiveReward.Coins(100)),
                    Triple("Crown Chaser (10)", "Get 10 correct Gauntlet answers today", 10 to DailyObjectiveReward.Xp(145)),
                    Triple("Legends Warmup", "Answer 5 Gauntlet questions right", 5 to DailyObjectiveReward.Coins(65)),
                    Triple("Quick-Fire History", "Get 9 right in Step d'Or Gauntlet", 9 to DailyObjectiveReward.Coins(115)),
                    Triple("Hall of Fame Mind", "Answer 14 Gauntlet questions right today", 14 to DailyObjectiveReward.Xp(175)),
                    Triple("Step d'Or Finalist", "Get 7 correct answers in Gauntlet", 7 to DailyObjectiveReward.Coins(90))
                )
            )

            // 14. Career Auction Signings (14 templates)
            addBatch(
                DailyObjectiveType.AUCTION_SIGN,
                listOf(
                    Triple("Sign 3 Players in Career Auction", "Win 3 auction lots under budget", 3 to DailyObjectiveReward.Coins(55)),
                    Triple("Complete a 5-a-Side Auction", "Sign 5 players in Career Auction", 5 to DailyObjectiveReward.Coins(80)),
                    Triple("Transfer Window Shark (8)", "Sign 8 auction players today", 8 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Sporting Director (10)", "Complete 10 signings in Career Auction", 10 to DailyObjectiveReward.Coins(130)),
                    Triple("Deadline Day King (15)", "Win 15 Career Auction lots today", 15 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Smart Bidder (5)", "Sign 5 players in Career Auction", 5 to DailyObjectiveReward.Xp(95)),
                    Triple("Bargain Hunter (4)", "Win 4 lots in Career Auction", 4 to DailyObjectiveReward.Coins(70)),
                    Triple("Bidding War Winner", "Sign 5 players in Career Auction", 5 to DailyObjectiveReward.Coins(85)),
                    Triple("Squad Architect (8)", "Sign 8 mystery stars in Career Auction", 8 to DailyObjectiveReward.Xp(130)),
                    Triple("Gavel Master (6)", "Win 6 Career Auction signings today", 6 to DailyObjectiveReward.Coins(95)),
                    Triple("Club Recruiter", "Sign 3 players in Career Auction", 3 to DailyObjectiveReward.Xp(75)),
                    Triple("Transfer Room Pro", "Sign 10 players across auctions today", 10 to DailyObjectiveReward.Xp(155)),
                    Triple("Value Finder (5)", "Build a full 5-player auction squad", 5 to DailyObjectiveReward.Coins(80)),
                    Triple("Mega Window (12)", "Sign 12 players in Career Auction today", 12 to DailyObjectiveReward.Coins(150))
                )
            )

            // 15. Any StepHub Match Played (18 templates)
            addBatch(
                DailyObjectiveType.ANY_STEPHUB_MATCH,
                listOf(
                    Triple("Play 1 StepHub Game", "Finish any Exclusive Arena game", 1 to DailyObjectiveReward.Coins(45)),
                    Triple("Play 2 StepHub Games", "Complete 2 matches in StepHub", 2 to DailyObjectiveReward.Coins(75)),
                    Triple("StepHub Hat-Trick (3)", "Play 3 StepHub games today", 3 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Arena Regular (4)", "Finish 4 StepHub matches today", 4 to DailyObjectiveReward.Coins(125)),
                    Triple("StepHub Marathon (5)", "Play 5 Exclusive Arena games today", 5 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Warm-Up Arena", "Complete 1 StepHub match", 1 to DailyObjectiveReward.Xp(70)),
                    Triple("Double Shift", "Play 2 StepHub modes today", 2 to DailyObjectiveReward.Xp(105)),
                    Triple("Matchday Grind (3)", "Finish 3 StepHub games", 3 to DailyObjectiveReward.Coins(105)),
                    Triple("Exclusive Explorer", "Play 2 different or repeat StepHub games", 2 to DailyObjectiveReward.Coins(75)),
                    Triple("Crown Chaser Session", "Play 4 StepHub games today", 4 to DailyObjectiveReward.Xp(155)),
                    Triple("Daily Kick-Off", "Finish 1 StepHub game", 1 to DailyObjectiveReward.Coins(45)),
                    Triple("Three-Match Form", "Complete 3 StepHub matches", 3 to DailyObjectiveReward.Xp(130)),
                    Triple("Arena All-Rounder", "Play 5 StepHub matches today", 5 to DailyObjectiveReward.Coins(160)),
                    Triple("Quick Matchday", "Play 2 StepHub games", 2 to DailyObjectiveReward.Coins(80)),
                    Triple("Six-Pack Session", "Finish 6 StepHub matches today", 6 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("StepHub Striker", "Play 3 StepHub matches", 3 to DailyObjectiveReward.Coins(105)),
                    Triple("Weekend Form", "Play 4 StepHub matches today", 4 to DailyObjectiveReward.Coins(130)),
                    Triple("Evening Kickabout", "Complete 2 StepHub games", 2 to DailyObjectiveReward.Xp(110))
                )
            )

            // 16. Any Classic / Offline Quiz (16 templates)
            addBatch(
                DailyObjectiveType.ANY_OFFLINE_QUIZ,
                listOf(
                    Triple("Finish 1 Classic Quiz", "Complete any Home tab quiz mode", 1 to DailyObjectiveReward.Coins(45)),
                    Triple("Classic Double (2)", "Complete 2 Home tab quizzes today", 2 to DailyObjectiveReward.Coins(80)),
                    Triple("Trivia Hat-Trick (3)", "Finish 3 classic quizzes today", 3 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Quiz Grinder (4)", "Complete 4 Home tab quizzes today", 4 to DailyObjectiveReward.Coins(130)),
                    Triple("Football Trivia Buff", "Finish 1 classic quiz", 1 to DailyObjectiveReward.Xp(70)),
                    Triple("Home Pitch Warmup", "Play 2 Home tab quizzes", 2 to DailyObjectiveReward.Xp(110)),
                    Triple("Classic Challenge", "Complete 3 classic quizzes today", 3 to DailyObjectiveReward.Coins(110)),
                    Triple("Quick Quiz Sprint", "Finish 1 Home tab quiz", 1 to DailyObjectiveReward.Coins(50)),
                    Triple("Daily Study Session", "Play 2 classic quizzes today", 2 to DailyObjectiveReward.Coins(85)),
                    Triple("Five-Quiz Marathon", "Complete 5 classic quizzes today", 5 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("All-Around Fan", "Play 2 Home tab quizzes", 2 to DailyObjectiveReward.Xp(105)),
                    Triple("Quiz Specialist", "Finish 3 Home tab quizzes", 3 to DailyObjectiveReward.Xp(140)),
                    Triple("Trivia Kick-Off", "Complete 1 classic quiz", 1 to DailyObjectiveReward.Coins(45)),
                    Triple("Back-to-Back Quizzes", "Play 2 classic quizzes", 2 to DailyObjectiveReward.Coins(80)),
                    Triple("Classic Mastery", "Complete 4 Home tab quizzes", 4 to DailyObjectiveReward.Xp(165)),
                    Triple("Daily Football Fix", "Finish 1 Home tab quiz", 1 to DailyObjectiveReward.Xp(75))
                )
            )

            // 17. Total Correct Answers Today (18 templates)
            addBatch(
                DailyObjectiveType.CORRECT_ANSWERS,
                listOf(
                    Triple("Answer 5 Questions Right", "Get 5 correct answers across any mode", 5 to DailyObjectiveReward.Coins(45)),
                    Triple("Answer 8 Questions Right", "Hit 8 correct answers today", 8 to DailyObjectiveReward.Coins(60)),
                    Triple("Perfect Ten (10 Correct)", "Get 10 correct answers across any modes", 10 to DailyObjectiveReward.Xp(95)),
                    Triple("Sharp Mind (12 Correct)", "Reach 12 correct answers today", 12 to DailyObjectiveReward.Coins(85)),
                    Triple("Fifteen Right (15)", "Answer 15 questions right today", 15 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Score Twenty (20 Correct)", "Rack up 20 correct answers today", 20 to DailyObjectiveReward.Coins(125)),
                    Triple("Trivia Machine (25)", "Get 25 correct answers today", 25 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Clinical Finisher (30)", "Hit 30 correct answers today", 30 to DailyObjectiveReward.Coins(165)),
                    Triple("Warm-Up Accuracy (6)", "Get 6 right answers across any mode", 6 to DailyObjectiveReward.Xp(70)),
                    Triple("Consistent Form (10)", "Score 10 right answers today", 10 to DailyObjectiveReward.Coins(75)),
                    Triple("Knowledge Surge (15)", "Answer 15 questions right", 15 to DailyObjectiveReward.Xp(130)),
                    Triple("Football IQ Test (18)", "Reach 18 right answers today", 18 to DailyObjectiveReward.Coins(115)),
                    Triple("Relentless Accuracy (22)", "Answer 22 questions right today", 22 to DailyObjectiveReward.Xp(160)),
                    Triple("Quick Five", "Get 5 right answers in any game", 5 to DailyObjectiveReward.Xp(65)),
                    Triple("Dozen Correct (12)", "Score 12 right answers today", 12 to DailyObjectiveReward.Xp(105)),
                    Triple("Precision Play (16)", "Get 16 right answers across any mode", 16 to DailyObjectiveReward.Coins(105)),
                    Triple("Unstoppable Run (28)", "Hit 28 correct answers today", 28 to DailyObjectiveReward.Coins(155)),
                    Triple("Forty-Goal Legend (35)", "Reach 35 correct answers today", 35 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack"))
                )
            )

            // 18. StepCrowns Earned Today (18 templates)
            addBatch(
                DailyObjectiveType.CROWNS_EARNED,
                listOf(
                    Triple("Earn 40 StepCrowns", "Gather 40 StepCrowns in StepHub today", 40 to DailyObjectiveReward.Coins(50)),
                    Triple("Earn 60 StepCrowns", "Collect 60 StepCrowns today", 60 to DailyObjectiveReward.Coins(65)),
                    Triple("Earn 80 StepCrowns", "Build up 80 StepCrowns today", 80 to DailyObjectiveReward.Xp(95)),
                    Triple("Century of Crowns (100)", "Earn 100 StepCrowns today", 100 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("Division Climber (125)", "Collect 125 StepCrowns today", 125 to DailyObjectiveReward.Coins(110)),
                    Triple("Crown Surge (150)", "Earn 150 StepCrowns today", 150 to DailyObjectiveReward.Coins(130)),
                    Triple("Promotion Push (200)", "Gather 200 StepCrowns today", 200 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Royal Haul (250)", "Collect 250 StepCrowns in one day", 250 to DailyObjectiveReward.Coins(175)),
                    Triple("Ranked Warmup (35)", "Earn 35 StepCrowns today", 35 to DailyObjectiveReward.Xp(65)),
                    Triple("Leaderboard Climb (75)", "Gain 75 StepCrowns today", 75 to DailyObjectiveReward.Coins(75)),
                    Triple("Step d'Or Pace (120)", "Collect 120 StepCrowns today", 120 to DailyObjectiveReward.Xp(130)),
                    Triple("Title Form (160)", "Earn 160 StepCrowns today", 160 to DailyObjectiveReward.Coins(135)),
                    Triple("First Crowns (50)", "Earn 50 StepCrowns in StepHub", 50 to DailyObjectiveReward.Coins(55)),
                    Triple("Crown Hunter (90)", "Collect 90 StepCrowns today", 90 to DailyObjectiveReward.Coins(85)),
                    Triple("Elite Push (180)", "Gather 180 StepCrowns today", 180 to DailyObjectiveReward.Xp(165)),
                    Triple("Gold Standard (110)", "Earn 110 StepCrowns today", 110 to DailyObjectiveReward.Coins(100)),
                    Triple("Legendary Pace (220)", "Earn 220 StepCrowns today", 220 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Steady Climber (70)", "Collect 70 StepCrowns today", 70 to DailyObjectiveReward.Xp(90))
                )
            )

            // 19. XP Earned Today (18 templates)
            addBatch(
                DailyObjectiveType.XP_EARNED,
                listOf(
                    Triple("Earn 100 XP Today", "Gain 100 XP across any modes", 100 to DailyObjectiveReward.Coins(45)),
                    Triple("Earn 150 XP Today", "Collect 150 XP in any games", 150 to DailyObjectiveReward.Coins(60)),
                    Triple("Earn 200 XP Today", "Reach 200 XP earned today", 200 to DailyObjectiveReward.Coins(75)),
                    Triple("Level Grinder (250 XP)", "Gain 250 XP across any games", 250 to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack")),
                    Triple("XP Surge (350 XP)", "Earn 350 XP today", 350 to DailyObjectiveReward.Coins(115)),
                    Triple("XP Powerhouse (500 XP)", "Rack up 500 XP today", 500 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Training Ground (120 XP)", "Earn 120 XP today", 120 to DailyObjectiveReward.Coins(50)),
                    Triple("Match Fitness (180 XP)", "Collect 180 XP today", 180 to DailyObjectiveReward.Coins(70)),
                    Triple("Peak Condition (300 XP)", "Earn 300 XP across all modes", 300 to DailyObjectiveReward.Coins(100)),
                    Triple("Heavy Session (450 XP)", "Gather 450 XP today", 450 to DailyObjectiveReward.Coins(140)),
                    Triple("Daily XP Target (160)", "Gain 160 XP today", 160 to DailyObjectiveReward.Coins(65)),
                    Triple("Fast Promotion (280 XP)", "Earn 280 XP today", 280 to DailyObjectiveReward.Coins(95)),
                    Triple("Overtime Grind (400 XP)", "Earn 400 XP today", 400 to DailyObjectiveReward.Coins(130)),
                    Triple("Six Hundred Club (600 XP)", "Hit 600 XP earned today", 600 to DailyObjectiveReward.Pack(StepPackTier.ELITE, "All-Star StepPack")),
                    Triple("Quick Warmup (80 XP)", "Earn 80 XP in any mode", 80 to DailyObjectiveReward.Coins(40)),
                    Triple("Captain's Effort (220 XP)", "Earn 220 XP today", 220 to DailyObjectiveReward.Coins(80)),
                    Triple("All-Day Football (320 XP)", "Collect 320 XP today", 320 to DailyObjectiveReward.Coins(105)),
                    Triple("Superstar Shift (550 XP)", "Earn 550 XP today", 550 to DailyObjectiveReward.Coins(160))
                )
            )

            // 20. Match of the Day (14 templates)
            addBatch(
                DailyObjectiveType.DAILY_MATCH,
                listOf(
                    Triple("Play Match of the Day", "Complete today's 5-card seeded puzzle", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Daily Seed Challenger", "Finish today's Match of the Day", 1 to DailyObjectiveReward.Xp(85)),
                    Triple("Beat Your Friends Daily", "Log a score on Match of the Day", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Wordle-Style Scout", "Complete today's 5 Mystery Cards", 1 to DailyObjectiveReward.Xp(80)),
                    Triple("Daily Puzzle Routine", "Finish Match of the Day", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Global Daily Grid", "Post your score on Match of the Day", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("Midnight Reset Ready", "Play today's Match of the Day", 1 to DailyObjectiveReward.Xp(90)),
                    Triple("Friend Board Rival", "Complete Match of the Day", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Five-Card Daily Test", "Finish today's seeded puzzle", 1 to DailyObjectiveReward.Xp(85)),
                    Triple("Daily Streak Keeper", "Complete Match of the Day today", 1 to DailyObjectiveReward.Coins(65)),
                    Triple("Same Pool Showdown", "Play Match of the Day", 1 to DailyObjectiveReward.Coins(55)),
                    Triple("Today's Spotlight", "Complete today's 5-card challenge", 1 to DailyObjectiveReward.Xp(80)),
                    Triple("Daily Bragging Rights", "Finish Match of the Day", 1 to DailyObjectiveReward.Coins(60)),
                    Triple("24-Hour Puzzle", "Play today's Match of the Day", 1 to DailyObjectiveReward.Coins(55))
                )
            )
        }
    }

    val totalCount: Int get() = allTemplates.size
}
