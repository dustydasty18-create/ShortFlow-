package com.example.data.local

import com.example.data.model.AbVariants
import com.example.data.model.BrandProfile
import com.example.data.model.ComplianceFlag
import com.example.data.model.EditingStyle
import com.example.data.model.FluffFlag
import com.example.data.model.HookOption
import com.example.data.model.IdeaItem
import com.example.data.model.PackagingSeo
import com.example.data.model.PipelineStage
import com.example.data.model.PlatformType
import com.example.data.model.PostMortemLog
import com.example.data.model.ScriptBeat
import com.example.data.model.StoryboardShot
import com.example.data.model.VideoPackage
import com.example.data.model.VideoProject
import com.example.data.model.ViralityAudit
import java.util.concurrent.TimeUnit

object SeedData {

    const val TECH_BRAND_ID = "brand_creator_tech"
    const val FITNESS_BRAND_ID = "brand_fitness_coach"

    fun brands(): List<BrandProfile> = listOf(
        BrandProfile(
            id = TECH_BRAND_ID,
            name = "Creator Tech Tips",
            niche = "Creator Tech & Workflow",
            subNiche = "Mobile filming, editing shortcuts & AI workflows",
            audiencePersona = "Solo creators, freelancers, and side-hustlers filming on a phone after work",
            painPoints = "Videos look amateur, editing takes 4+ hours per clip, overwhelmed by too many apps and settings",
            languageContext = "English (US) · fast, tactile creator shorthand",
            voiceTone = "Sharp, calm authority with punchy myth-busting hooks",
            primaryPlatform = PlatformType.REELS,
            targetDurationSec = 30,
            pillarViralReach = 40,
            pillarAuthority = 30,
            pillarRelatability = 20,
            pillarConversion = 10,
            editingStyle = EditingStyle.SCREEN_RECORDING,
            bannedWords = listOf("game changer", "hack", "link in bio for free", "synergy", "utilize"),
            ctaStyle = "Save-worthy 3-step settings check + comment keyword",
            learnedRules = listOf(
                "Show the before/after frame in the first 1.2 seconds before explaining the setting."
            ),
            avatarKey = "tech",
            updatedAt = System.currentTimeMillis()
        ),
        BrandProfile(
            id = FITNESS_BRAND_ID,
            name = "IronPulse Coaching",
            niche = "Fitness Coaching",
            subNiche = "Busy-professional fat loss & hypertrophy without junk volume",
            audiencePersona = "Desk-bound adults 24–42 with 40 minutes to train 3–4 days per week",
            painPoints = "Doing random workouts with zero progress, sore lower backs, conflicting nutrition advice",
            languageContext = "English (US) · direct, encouraging coach tone",
            voiceTone = "Direct, slightly contrarian, science-backed without gym jargon",
            primaryPlatform = PlatformType.TIKTOK,
            targetDurationSec = 45,
            pillarViralReach = 35,
            pillarAuthority = 35,
            pillarRelatability = 20,
            pillarConversion = 10,
            editingStyle = EditingStyle.TALKING_HEAD,
            bannedWords = listOf("melt fat", "guaranteed", "miracle", "shred fast", "no excuses"),
            ctaStyle = "Bookmark for next gym session + polarizing form question",
            learnedRules = listOf(
                "Call out the specific common mistake in the opening 6 words to boost 3-second hold."
            ),
            avatarKey = "fitness",
            updatedAt = System.currentTimeMillis() - 10_000L
        )
    )

    fun projects(): List<VideoProject> {
        val now = System.currentTimeMillis()
        val day = TimeUnit.DAYS.toMillis(1)

        return listOf(
            VideoProject(
                id = "proj_phone_camera",
                brandId = TECH_BRAND_ID,
                title = "3 Phone Camera Settings Ruining Your Reels",
                topicBrief = "Quick settings fix for washed-out HDR, jittery exposure, and soft 4K compression.",
                platform = PlatformType.REELS,
                stage = PipelineStage.APPROVED,
                targetDurationSec = 30,
                scheduledDateMillis = now + day,
                isPostedComplete = false,
                updatedAt = now,
                videoPackage = VideoPackage(
                    hooks = listOf(
                        HookOption(
                            id = "h1",
                            archetype = "Stop Doing This",
                            text = "Your phone camera isn't bad—these 3 default toggles are wrecking every shot.",
                            clarityScore = 94,
                            curiosityScore = 89,
                            scrollStopScore = 92,
                            isSelected = true
                        ),
                        HookOption(
                            id = "h2",
                            archetype = "Visual Shock",
                            text = "Same phone. Same window. Watch the skin tone snap back in one tap.",
                            clarityScore = 91,
                            curiosityScore = 88,
                            scrollStopScore = 95
                        ),
                        HookOption(
                            id = "h3",
                            archetype = "Contrarian/Hot Take",
                            text = "Stop filming in 4K 60fps for Instagram—it's actually making your videos fuzzier.",
                            clarityScore = 90,
                            curiosityScore = 92,
                            scrollStopScore = 88
                        ),
                        HookOption(
                            id = "h4",
                            archetype = "Curiosity Gap",
                            text = "Hidden deep in your camera menu is a switch that fixes flickering lights instantly.",
                            clarityScore = 86,
                            curiosityScore = 91,
                            scrollStopScore = 82
                        ),
                        HookOption(
                            id = "h5",
                            archetype = "Pattern Interrupt",
                            text = "Wait—before you hit record today, check if HDR video is still turned on.",
                            clarityScore = 89,
                            curiosityScore = 80,
                            scrollStopScore = 84
                        )
                    ),
                    scriptBeats = listOf(
                        ScriptBeat(
                            id = "b1",
                            timeRange = "00:00–00:03",
                            beatLabel = "Hook",
                            spokenLine = "Your phone camera isn't bad—these three default toggles are wrecking every shot.",
                            visualCue = "Split-screen before/after clip slamming into crisp color contrast.",
                            isPatternInterrupt = true
                        ),
                        ScriptBeat(
                            id = "b2",
                            timeRange = "00:03–00:09",
                            beatLabel = "Stakes & Loop",
                            spokenLine = "Fix number one takes two seconds, but number three is why your uploads look blurry.",
                            visualCue = "Zoom punch into Settings icon, red circle ticks to 3.",
                            isPatternInterrupt = false
                        ),
                        ScriptBeat(
                            id = "b3",
                            timeRange = "00:09–00:15",
                            beatLabel = "Beat 1 · HDR Off",
                            spokenLine = "First, kill HDR Video. Social apps crush the highlights and turn faces neon orange.",
                            visualCue = "Screen recording toggling HDR Video OFF with side-by-side skin tone.",
                            isPatternInterrupt = true
                        ),
                        ScriptBeat(
                            id = "b4",
                            timeRange = "00:15–00:21",
                            beatLabel = "Beat 2 · AE/AF Lock",
                            spokenLine = "Second, hold your finger on your face until the lock bar pops up so brightness stops breathing.",
                            visualCue = "Thumb tap-and-hold on camera UI showing yellow AE/AF Lock banner.",
                            isPatternInterrupt = true
                        ),
                        ScriptBeat(
                            id = "b5",
                            timeRange = "00:21–00:27",
                            beatLabel = "Beat 3 · 4K 24fps",
                            spokenLine = "Third, drop from sixty to twenty-four frames for natural motion blur and double the low-light detail.",
                            visualCue = "Comparison of choppy 60fps hand wave vs cinematic 24fps motion.",
                            isPatternInterrupt = false
                        ),
                        ScriptBeat(
                            id = "b6",
                            timeRange = "00:27–00:30",
                            beatLabel = "Seamless Loop",
                            spokenLine = "Save this checklist before you film again—because honestly,",
                            visualCue = "Snap cut back to the opening split-screen frame.",
                            isSeamlessLoop = true
                        )
                    ),
                    storyboard = listOf(
                        StoryboardShot(
                            id = "s1",
                            timeRange = "00:00–00:03",
                            spokenLine = "Your phone camera isn't bad—these three default toggles are wrecking every shot.",
                            visualAction = "Hard split-screen wipe from blown-out footage to balanced studio look.",
                            aiPrompt = "Vertical 9:16 creator desk shot, side-by-side split screen comparing washed-out harsh HDR smartphone video vs crisp balanced cinema lighting, subtle violet rim light, photorealistic",
                            onScreenText = "3 TOGGLES = BLURRY",
                            safeZoneNote = "Upper center third · avoid right icon rail",
                            cameraMovement = "Quick whip wipe + 1.08x punch-in",
                            sfxCue = "Sub bass hit + camera shutter click",
                            musicMoodBpm = "Minimal dark electronic pulse · 118 BPM"
                        ),
                        StoryboardShot(
                            id = "s2",
                            timeRange = "00:03–00:15",
                            spokenLine = "First, kill HDR Video. Social apps crush the highlights...",
                            visualAction = "Over-the-shoulder smartphone screen capture highlighting HDR toggle.",
                            aiPrompt = "Close-up vertical macro shot of dark-mode smartphone camera settings screen, finger hovering over glowing toggle switch, moody obsidian desk aesthetic",
                            onScreenText = "1. HDR VIDEO: OFF",
                            safeZoneNote = "Centered mid-upper frame",
                            cameraMovement = "Smooth digital zoom 1.0x -> 1.25x",
                            sfxCue = "Crisp UI toggle snap",
                            musicMoodBpm = "Minimal dark electronic pulse · 118 BPM"
                        ),
                        StoryboardShot(
                            id = "s3",
                            timeRange = "00:15–00:27",
                            spokenLine = "Hold your finger on your face... drop from sixty to twenty-four frames.",
                            visualAction = "Thumb pressing screen for AE/AF lock, then 60fps vs 24fps wave test.",
                            aiPrompt = "Vertical studio B-roll of creator hand waving softly in warm key light against cool dark backdrop, shallow depth of field, cinematic motion blur",
                            onScreenText = "2. LOCK · 3. 24FPS",
                            safeZoneNote = "Above bottom 25% caption safe line",
                            cameraMovement = "Locked tripod with subtle shake on beat",
                            sfxCue = "Soft riser into low pop",
                            musicMoodBpm = "Minimal dark electronic pulse · 118 BPM"
                        )
                    ),
                    abVariants = AbVariants(
                        altHooks = listOf(
                            "I fixed my ugly Reels in 10 seconds without buying a single light.",
                            "Your iPhone ships with the worst possible settings for vertical video."
                        ),
                        midReHooks = listOf(
                            "Most creators miss toggle number two and wonder why the background strobes.",
                            "Wait—number three doubles your sharpness even in a dim bedroom."
                        ),
                        commentBaitCta = "Drop your phone model below—I'll tell you which bitrate toggle you're missing.",
                        saveTriggerCta = "Save this so you can flip all 3 switches right before your next shoot.",
                        shareTriggerCta = "Send this to the friend still posting crunchy HDR videos.",
                        followHookCta = "Follow for no-gear fixes that make phone footage look studio-lit."
                    ),
                    packaging = PackagingSeo(
                        caption = "You don't need a $2,000 camera—turn off these 3 default settings and watch your footage lock in. Which one was still switched ON for you?",
                        youtubeTitle = "3 Phone Camera Settings Ruining Your Shorts (Fix in 15s)",
                        hashtagsBroad = listOf("#contentcreator", "#videotips", "#filmmaking"),
                        hashtagsNiche = listOf("#mobilefilmmaking", "#reelsediting", "#camerasettings"),
                        hashtagsMicro = listOf("#phonevideotips", "#creatorworkflow", "#hdrvideo"),
                        pinnedComment = "Hot take: 24fps beats 60fps for talking-head videos every time. Agree or fight me in the replies?",
                        coverText = "STOP 4K 60FPS"
                    ),
                    audit = ViralityAudit(
                        overallScore = 91,
                        hookStrength = 93,
                        retentionPacing = 92,
                        emotionalTriggerScore = 88,
                        primaryEmotion = "Curiosity & Relief",
                        shareability = 86,
                        saveWorthiness = 96,
                        readingGradeLevel = "Grade 6",
                        fluffFlags = listOf(
                            FluffFlag(
                                excerpt = "natural motion blur and double the low-light detail",
                                issue = "Slightly technical phrasing at 00:24",
                                suggestion = "Swap to 'cleaner low-light footage that looks like a movie.'"
                            )
                        ),
                        complianceFlags = listOf(
                            ComplianceFlag("Banned Words", "OK", "Zero matches against Creator Tech Tips banned list."),
                            ComplianceFlag("Platform Claims", "OK", "No misleading guarantees or engagement-bait flags."),
                            ComplianceFlag("Safe Zones", "WARN", "Double-check split-screen caption doesn't touch Reels right-rail buttons.")
                        ),
                        readyToFilmSummary = "Strong 91/100 score. High save-worthiness checklist with clean 6s pattern interrupts and seamless loop."
                    )
                )
            ),
            VideoProject(
                id = "proj_ab_workouts",
                brandId = FITNESS_BRAND_ID,
                title = "Stop Doing 20-Minute Ab Workouts",
                topicBrief = "Why daily crunches stall core definition and the 2-move heavy progression that actually works.",
                platform = PlatformType.TIKTOK,
                stage = PipelineStage.SCRIPTING,
                targetDurationSec = 40,
                scheduledDateMillis = now + 2 * day,
                isPostedComplete = false,
                updatedAt = now - 5_000L,
                videoPackage = VideoPackage(
                    hooks = listOf(
                        HookOption(
                            id = "f1",
                            archetype = "Contrarian/Hot Take",
                            text = "Stop doing 20-minute ab workouts—you're training your core like cardio instead of muscle.",
                            clarityScore = 95,
                            curiosityScore = 90,
                            scrollStopScore = 94,
                            isSelected = true
                        ),
                        HookOption(
                            id = "f2",
                            archetype = "Stop Doing This",
                            text = "If you can do 100 crunches in a row, your abs have already stopped growing.",
                            clarityScore = 92,
                            curiosityScore = 88,
                            scrollStopScore = 91
                        ),
                        HookOption(
                            id = "f3",
                            archetype = "Story Cold Open",
                            text = "My client cut his ab work from 100 minutes a week to 8—and saw lines in 6 weeks.",
                            clarityScore = 88,
                            curiosityScore = 93,
                            scrollStopScore = 89
                        )
                    ),
                    scriptBeats = listOf(
                        ScriptBeat(
                            id = "fb1",
                            timeRange = "00:00–00:04",
                            beatLabel = "Hook",
                            spokenLine = "Stop doing 20-minute ab workouts—you're training your core like cardio instead of muscle.",
                            visualCue = "Close-up waving off a phone timer set to 20:00.",
                            isPatternInterrupt = true
                        ),
                        ScriptBeat(
                            id = "fb2",
                            timeRange = "00:04–00:11",
                            beatLabel = "Stakes",
                            spokenLine = "You wouldn't do 200 bodyweight curls for bigger arms, so why do it to your abs?",
                            visualCue = "Split graphic showing bicep curl vs crunch rep counter.",
                            isPatternInterrupt = true
                        ),
                        ScriptBeat(
                            id = "fb3",
                            timeRange = "00:11–00:25",
                            beatLabel = "Core Fix",
                            spokenLine = "Pick two loaded moves: cable crunches and hanging knee raises. Aim for 3 sets of 10 to 12 slow reps and add weight every week.",
                            visualCue = "Side-angle crisp demo of cable crunch rounding the spine slowly.",
                            isPatternInterrupt = false
                        ),
                        ScriptBeat(
                            id = "fb4",
                            timeRange = "00:25–00:34",
                            beatLabel = "Payoff",
                            spokenLine = "That builds thicker ab bricks that actually show through once your daily deficit does its job.",
                            visualCue = "Text overlay: MUSCLE + DEFICIT = VISIBLE ABS.",
                            isPatternInterrupt = true
                        ),
                        ScriptBeat(
                            id = "fb5",
                            timeRange = "00:34–00:39",
                            beatLabel = "Seamless Loop",
                            spokenLine = "So save those 12 minutes tomorrow and seriously—",
                            visualCue = "Whip back to phone timer shot.",
                            isSeamlessLoop = true
                        )
                    ),
                    storyboard = listOf(
                        StoryboardShot(
                            id = "fs1",
                            timeRange = "00:00–00:04",
                            spokenLine = "Stop doing 20-minute ab workouts...",
                            visualAction = "Coach holding phone stopwatch, shakes head and tosses onto bench.",
                            aiPrompt = "Vertical moody gym shot, athletic coach in black tee cancelling 20-minute stopwatch timer on phone, crisp directional overhead lighting, dark slate background",
                            onScreenText = "DUMP 20-MIN ABS",
                            safeZoneNote = "Upper third above face",
                            cameraMovement = "Handheld push-in",
                            sfxCue = "Record scratch + bass thump",
                            musicMoodBpm = "Driving hip-hop instrumental · 96 BPM"
                        )
                    ),
                    abVariants = AbVariants(
                        altHooks = listOf("You're wasting 15 minutes at the end of every gym session."),
                        midReHooks = listOf("Here's the exact rule that made my clients' abs pop."),
                        commentBaitCta = "Be honest—are you team heavy cable crunch or floor circuit?",
                        saveTriggerCta = "Bookmark this swap before your next upper-body day.",
                        shareTriggerCta = "Send this to your gym partner who still chases the burn.",
                        followHookCta = "Follow for science-backed lifts that fit a 40-minute lunch break."
                    ),
                    packaging = PackagingSeo(
                        caption = "Abs are a muscle like your chest or quads. Stop burning them with random 20-minute circuits—load them like you mean it.",
                        youtubeTitle = "Why 20-Minute Ab Workouts Don't Work (Do This Instead)",
                        hashtagsBroad = listOf("#fitness", "#gymtips", "#abs"),
                        hashtagsNiche = listOf("#coretraining", "#hypertrophy", "#fitnesstips"),
                        hashtagsMicro = listOf("#cablecrunch", "#busyprofessionalfitness", "#abprogression"),
                        pinnedComment = "How many minutes are you spending on abs per week right now?",
                        coverText = "STOP 20M ABS"
                    ),
                    audit = null
                )
            ),
            VideoProject(
                id = "proj_ai_workflow",
                brandId = TECH_BRAND_ID,
                title = "Batch 7 Shorts in 25 Minutes",
                topicBrief = "My 3-step Sunday creator batching system for writing, shooting, and scheduling a full week.",
                platform = PlatformType.SHORTS,
                stage = PipelineStage.PUBLISHED,
                targetDurationSec = 45,
                scheduledDateMillis = now - 2 * day,
                isPostedComplete = true,
                updatedAt = now - 20_000L,
                videoPackage = VideoPackage(
                    hooks = listOf(
                        HookOption(
                            id = "a1",
                            archetype = "Pattern Interrupt",
                            text = "I stopped filming every day—now a full week of Shorts takes 25 minutes on Sunday.",
                            clarityScore = 92,
                            curiosityScore = 88,
                            scrollStopScore = 90,
                            isSelected = true
                        )
                    ),
                    scriptBeats = listOf(
                        ScriptBeat(
                            id = "ab1",
                            timeRange = "00:00–00:03",
                            beatLabel = "Hook",
                            spokenLine = "I stopped filming every day—now a full week of Shorts takes 25 minutes on Sunday.",
                            visualCue = "Timer flips from 5:00 HRS to 0:25 MIN.",
                            isPatternInterrupt = true
                        ),
                        ScriptBeat(
                            id = "ab2",
                            timeRange = "00:03–00:18",
                            beatLabel = "System Steps",
                            spokenLine = "Minute one to ten: write seven curiosity hooks on one page. Minute ten to twenty: load them into a teleprompter and read all seven in one shirt swap. Final five: export your CSV schedule.",
                            visualCue = "Fast 3-beat desk montage with countdown overlay.",
                            isPatternInterrupt = true
                        ),
                        ScriptBeat(
                            id = "ab3",
                            timeRange = "00:18–00:24",
                            beatLabel = "Seamless Loop",
                            spokenLine = "Try it once this weekend and watch why",
                            visualCue = "Jump cut to Sunday timer opening.",
                            isSeamlessLoop = true
                        )
                    ),
                    storyboard = emptyList(),
                    abVariants = AbVariants(),
                    packaging = PackagingSeo(
                        caption = "Consistency is a workflow problem, not a willpower problem. Here's my 25-minute Sunday stack.",
                        youtubeTitle = "How I Batch 7 Viral Shorts in 25 Minutes",
                        hashtagsBroad = listOf("#shorts", "#creator", "#productivity"),
                        hashtagsNiche = listOf("#batchcontent", "#youtubeautomation", "#solocreator"),
                        hashtagsMicro = listOf("#sundayworkflow", "#shortformstrategy"),
                        pinnedComment = "Which step eats the most time for you: ideas, filming, or editing?",
                        coverText = "7 SHORTS / 25 MIN"
                    ),
                    audit = ViralityAudit(
                        overallScore = 86,
                        hookStrength = 88,
                        retentionPacing = 84,
                        emotionalTriggerScore = 85,
                        primaryEmotion = "Relief & Aspiration",
                        shareability = 82,
                        saveWorthiness = 90,
                        readingGradeLevel = "Grade 7",
                        fluffFlags = emptyList(),
                        complianceFlags = listOf(
                            ComplianceFlag("Banned Words", "OK", "Clean copy."),
                            ComplianceFlag("Platform Claims", "OK", "Realistic personal workflow framing.")
                        ),
                        readyToFilmSummary = "Balanced authority post with strong time-saving hook."
                    )
                )
            )
        )
    }

    fun ideas(): List<IdeaItem> = listOf(
        IdeaItem(
            id = "idea_1",
            brandId = TECH_BRAND_ID,
            title = "Why Wireless Mics Sound Echoey Indoors",
            angle = "Clip-on placement mistake causing room reverb vs collarbone trick",
            pillar = "Authority/Value",
            hookArchetype = "Stop Doing This",
            trendReason = "Rising search intent from bedroom creators upgrading audio"
        ),
        IdeaItem(
            id = "idea_2",
            brandId = TECH_BRAND_ID,
            title = "The 1-Light Setup That Beats a $400 Softbox",
            angle = "Bounce a cheap desk lamp off a white wall + lock exposure down -0.3",
            pillar = "Viral Reach",
            hookArchetype = "Visual Shock",
            trendReason = "High save-rate format: budget vs pro side-by-side"
        ),
        IdeaItem(
            id = "idea_3",
            brandId = FITNESS_BRAND_ID,
            title = "3 Desk Stretches That Fix Rounded Shoulders",
            angle = "Fast 30-second doorway + chin-tuck routine you can do between calls",
            pillar = "Viral Reach",
            hookArchetype = "Pattern Interrupt",
            trendReason = "High shareability in remote-work Slack and group chats"
        ),
        IdeaItem(
            id = "idea_4",
            brandId = FITNESS_BRAND_ID,
            title = "Why You're Hungry at 9 PM (Protein Math)",
            angle = "Show 25g breakfast vs 45g breakfast satiety curve visually",
            pillar = "Authority/Value",
            hookArchetype = "Curiosity Gap",
            trendReason = "Evergreen evening fat-loss pain point with high comment debate"
        )
    )

    fun postMortems(): List<PostMortemLog> = listOf(
        PostMortemLog(
            id = "pm_seed_1",
            projectId = "proj_ai_workflow",
            projectTitle = "Batch 7 Shorts in 25 Minutes",
            brandId = TECH_BRAND_ID,
            platform = PlatformType.SHORTS,
            views = 18400,
            avgWatchTimeSec = 19.2f,
            percentViewed = 78f,
            threeSecHoldPercent = 69f,
            likes = 1240,
            comments = 96,
            saves = 812,
            shares = 214,
            primaryBottleneck = "Moderate 3-Second Hold (31% Swipe-Away)",
            diagnosisSummary = "Retention after second 3 is elite (78% viewed) and save rate is a strong 4.4%, meaning the system resonated. However, nearly a third swiped before the payoff—tighten the first frame with a bold visual timer jump.",
            actionSteps = listOf(
                "Open immediately on the 5:00 -> 0:25 graphic while speaking word 1.",
                "Cut 'I stopped filming every day' down to '7 Shorts. 25 minutes. Zero daily burnout.'",
                "Test the Share Trigger CTA in the pinned comment to double reshares."
            ),
            extractedBrandRule = "Open workflow videos with a stark visual number-contrast (old time vs new time) in frame 1.",
            ruleSavedToProfile = false,
            createdAt = System.currentTimeMillis() - TimeUnit.HOURS.toMillis(18)
        )
    )
}
