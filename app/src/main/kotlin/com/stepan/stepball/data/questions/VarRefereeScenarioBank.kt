package com.stepan.stepball.data

import com.stepan.stepball.ui.screens.PenaltySubCase
import com.stepan.stepball.ui.screens.VarCallType

enum class VarPitchLane {
    LEFT_WING,
    RIGHT_WING,
    CENTRAL_SPLIT,
    DIAGONAL_SWITCH,
    DEEP_TRAP
}

/**
 * Curated tactical VAR incident blueprint powering live 2D pitch scenarios.
 * 165 distinct football situations (105 Offside Checks + 60 Penalty Box Checks).
 */
data class VarScenarioBlueprint(
    val id: String,
    val callType: VarCallType,
    val headline: String,
    val lane: VarPitchLane,
    val preferredPenaltyCase: PenaltySubCase? = null
)

object VarRefereeScenarioBank {

    val allBlueprints: List<VarScenarioBlueprint> = buildList {
        // ── 105 OFFSIDE CHECK SCENARIOS ──
        val offsideEntries = listOf(
            // High-line traps & through-balls (25)
            Triple("var_off_001", "Through-ball slipped behind the high line", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_002", "Diagonal lofted pass into the right channel", VarPitchLane.RIGHT_WING),
            Triple("var_off_003", "Quick one-two on the edge of the box", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_004", "Counter-attack release from midfield", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_005", "Reverse pass splitting the center-backs", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_006", "Deep playmaker threads a needle pass", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_007", "Outside-of-the-boot trivela behind the back four", VarPitchLane.RIGHT_WING),
            Triple("var_off_008", "First-time cushioned flick into the left channel", VarPitchLane.LEFT_WING),
            Triple("var_off_009", "High defensive line steps up at the halfway arch", VarPitchLane.DEEP_TRAP),
            Triple("var_off_010", "Striker bends his sprint across the last defender", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_011", "No-look disguised pass into the penalty area", VarPitchLane.RIGHT_WING),
            Triple("var_off_012", "Fast breakaway after midfield interception", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_013", "Overlapping left-back released down the touchline", VarPitchLane.LEFT_WING),
            Triple("var_off_014", "Goalkeeper launches a long drop-kick behind the line", VarPitchLane.DEEP_TRAP),
            Triple("var_off_015", "Back-heel layoff to a surging shadow striker", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_016", "Chip over the center-back's head into space", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_017", "Inverted winger darts inside from the left touchline", VarPitchLane.LEFT_WING),
            Triple("var_off_018", "Stoppage-time equalizer drilled behind the defense", VarPitchLane.RIGHT_WING),
            Triple("var_off_019", "Quickly taken free kick catches the line napping", VarPitchLane.DEEP_TRAP),
            Triple("var_off_020", "Low driven pass through the half-space corridor", VarPitchLane.RIGHT_WING),
            Triple("var_off_021", "Target man nods down a long ball for his strike partner", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_022", "Full-back caught lagging behind the offside trap", VarPitchLane.LEFT_WING),
            Triple("var_off_023", "Midfielder scoops a lob over the retreating quartet", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_024", "Wing-back sprints onto a cross-field switch", VarPitchLane.RIGHT_WING),
            Triple("var_off_025", "Late third-man run into the right half-space", VarPitchLane.RIGHT_WING),
            // Set-pieces, rebounds & second phases (20)
            Triple("var_off_026", "Inswinging free kick skimmed toward the far post", VarPitchLane.LEFT_WING),
            Triple("var_off_027", "Rebound tap-in after keeper parries a fierce shot", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_028", "Second-phase cross recycled after a cleared corner", VarPitchLane.RIGHT_WING),
            Triple("var_off_029", "Near-post flick-on from a whipped corner delivery", VarPitchLane.LEFT_WING),
            Triple("var_off_030", "Free-kick routine clipped behind the defensive wall", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_031", "Shot deflects off a teammate on the 6-yard line", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_032", "Striker pounces after a thunderbolt hits the crossbar", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_033", "Deep free kick floated into a crowded back post", VarPitchLane.RIGHT_WING),
            Triple("var_off_034", "Short corner worked to the edge before a slipped ball", VarPitchLane.LEFT_WING),
            Triple("var_off_035", "Center-back stays up after a corner for the rebound", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_036", "Keeper's weak punch recycled straight back in", VarPitchLane.RIGHT_WING),
            Triple("var_off_037", "Deflected strike turns into an accidental through-ball", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_038", "Outswinging set piece met by a diving back-post run", VarPitchLane.LEFT_WING),
            Triple("var_off_039", "Quick throw-in sparks an instant pass into the box", VarPitchLane.RIGHT_WING),
            Triple("var_off_040", "Dummied free kick rolled past the surprised wall", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_041", "Blocked long shot falls kindly to a lurking poacher", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_042", "Far-post header cushioned across the face of goal", VarPitchLane.LEFT_WING),
            Triple("var_off_043", "Penalty-box scramble poked through to an open runner", VarPitchLane.RIGHT_WING),
            Triple("var_off_044", "Early curled cross from the deep right touchline", VarPitchLane.RIGHT_WING),
            Triple("var_off_045", "Lofted corner clearance headed straight back into danger", VarPitchLane.DEEP_TRAP),
            // Wing raids & overlapping runs (20)
            Triple("var_off_046", "Pace merchant sprints down the right wing on the break", VarPitchLane.RIGHT_WING),
            Triple("var_off_047", "Underlapping midfielder bursts into the left pocket", VarPitchLane.LEFT_WING),
            Triple("var_off_048", "Long diagonal sprayed from right-back to left winger", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_049", "Cutback pulled back across the 18-yard line", VarPitchLane.RIGHT_WING),
            Triple("var_off_050", "Back-post tap-in from a whipped low left-wing cross", VarPitchLane.LEFT_WING),
            Triple("var_off_051", "Winger checks his run before accelerating into space", VarPitchLane.RIGHT_WING),
            Triple("var_off_052", "Full-back overlaps right as the pass is struck", VarPitchLane.LEFT_WING),
            Triple("var_off_053", "Cross-field volleyed switch sends the winger clear", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_054", "False nine drops deep and releases the wide forward", VarPitchLane.LEFT_WING),
            Triple("var_off_055", "Touchline triangle frees the overlapping wing-back", VarPitchLane.RIGHT_WING),
            Triple("var_off_056", "Curved run from out to in beats the right-back", VarPitchLane.LEFT_WING),
            Triple("var_off_057", "Low laser cross skims across the six-yard corridor", VarPitchLane.RIGHT_WING),
            Triple("var_off_058", "Counter-press turnover leads to an instant wide ball", VarPitchLane.LEFT_WING),
            Triple("var_off_059", "Deep winger darts behind a ball-watching full-back", VarPitchLane.RIGHT_WING),
            Triple("var_off_060", "Outside-foot cross curled behind the back line", VarPitchLane.LEFT_WING),
            Triple("var_off_061", "Double overlap confuses the defending right flank", VarPitchLane.LEFT_WING),
            Triple("var_off_062", "Quick switch of play catches the far-side defender deep", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_063", "Striker drifts wide left to beat the center-back trap", VarPitchLane.LEFT_WING),
            Triple("var_off_064", "Fresh substitute sprints onto a first-time diagonal", VarPitchLane.RIGHT_WING),
            Triple("var_off_065", "Late overlapping surge from a box-to-box midfielder", VarPitchLane.RIGHT_WING),
            // Millimeter shoulders, heels & high-stakes calls (20)
            Triple("var_off_066", "Razor-thin shoulder lean on a Champions night break", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_067", "Defender's trailing boot could play the striker onside", VarPitchLane.DEEP_TRAP),
            Triple("var_off_068", "90th-minute derby winner checked by semi-automated VAR", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_069", "Attacker leans forward as the slide-rule pass leaves the boot", VarPitchLane.RIGHT_WING),
            Triple("var_off_070", "Center-back lunges backward, risking playing the runner on", VarPitchLane.LEFT_WING),
            Triple("var_off_071", "Two attackers sprint shoulder-to-shoulder past the line", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_072", "Tight offside call on a delicate dinked finish", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_073", "Last defender's heel sits millimeters from the striker's knee", VarPitchLane.DEEP_TRAP),
            Triple("var_off_074", "Striker freezes his sprint just as the killer pass arrives", VarPitchLane.RIGHT_WING),
            Triple("var_off_075", "High-tempo pressing trap springs at the exact release", VarPitchLane.DEEP_TRAP),
            Triple("var_off_076", "Extra-time cup winner paused for millimeter line check", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_077", "Far-side full-back steps late while teammates step up", VarPitchLane.LEFT_WING),
            Triple("var_off_078", "Split-second release from the number ten on the turn", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_079", "Striker curves back from an offside pocket just in time", VarPitchLane.RIGHT_WING),
            Triple("var_off_080", "Title-deciding breakaway checked to the nearest centimeter", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_081", "Center-back glances across the line as the pass fires", VarPitchLane.DEEP_TRAP),
            Triple("var_off_082", "Defender's outstretched boot complicates the offside line", VarPitchLane.LEFT_WING),
            Triple("var_off_083", "Late arrival from midfield times his burst to perfection", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_084", "Lightning vertical ball right after kick-off restart", VarPitchLane.DEEP_TRAP),
            Triple("var_off_085", "Close call as the forward drifts off the blind side", VarPitchLane.RIGHT_WING),
            // Creative tactical plays & transitions (20)
            Triple("var_off_086", "Goalkeeper sweeper clearance sparks an instant counter", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_087", "One-touch tiki-taka triangle unlocks the central lane", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_088", "Regista sprays a 50-yard laser from the center circle", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_089", "Striker peels off the left shoulder of the stopper", VarPitchLane.LEFT_WING),
            Triple("var_off_090", "Dummy over the ball leaves the runner clear on goal", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_091", "Quick vertical wall-pass breaks a stubborn low block", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_092", "Inverted full-back slips a disguised pass into the box", VarPitchLane.RIGHT_WING),
            Triple("var_off_093", "Overhead flick from midfield launches a solo sprint", VarPitchLane.DEEP_TRAP),
            Triple("var_off_094", "High-line gamble tested by a chipped pass into the D", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_095", "Winger cuts inside and threads a reverse ball to the #9", VarPitchLane.LEFT_WING),
            Triple("var_off_096", "Fast transition right after defending a rival corner", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_097", "Midfielder nutmegs his marker before releasing the runner", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_098", "Early driven diagonal from the left center-back", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_099", "Poacher gambles on a first-time volleyed pass", VarPitchLane.RIGHT_WING),
            Triple("var_off_100", "Attacking midfielder bursts through a narrow central seam", VarPitchLane.CENTRAL_SPLIT),
            Triple("var_off_101", "Low skimming ball zipped between full-back and stopper", VarPitchLane.LEFT_WING),
            Triple("var_off_102", "Long aerial pass drops behind a high defensive block", VarPitchLane.DEEP_TRAP),
            Triple("var_off_103", "Sharp give-and-go at the corner of the 18-yard area", VarPitchLane.RIGHT_WING),
            Triple("var_off_104", "Quick counter triggered by a sliding midfield tackle", VarPitchLane.DIAGONAL_SWITCH),
            Triple("var_off_105", "Final-minute heave forward flicked into the penalty box", VarPitchLane.CENTRAL_SPLIT)
        )
        offsideEntries.forEach { (id, headline, lane) ->
            add(VarScenarioBlueprint(id, VarCallType.OFFSIDE_CHECK, headline, lane))
        }

        // ── 60 PENALTY BOX CHECK SCENARIOS ──
        val penaltyEntries = listOf(
            // Fouls inside box (22)
            Triple("var_pen_001", "Late sliding challenge inside the penalty area", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_002", "Winger cuts inside and gets clipped by the full-back", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_003", "Last-ditch lunge misses the ball on a 1v1 breakaway", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_004", "Defender's trailing knee trips the striker in the box", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_005", "Step-over feint draws a reckless lunge inside the area", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_006", "Goalkeeper rushes out late and catches the forward's boot", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_007", "Stopper bundles the striker over from behind near the spot", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_008", "Clumsy shin-to-ankle contact after a sharp Cruyff turn", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_009", "Defender dives in blindly as the winger pokes the ball past", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_010", "Late tackle on the byline catches only the attacker's heels", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_011", "Center-back stamps on the forward's foot during a cutback", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_012", "Full-back panics and sweeps the winger's standing leg", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_013", "Contact just inches inside the white 18-yard box line", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_014", "Attacker rounds the sliding defender and gets hooked down", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_015", "Desperate recovery tackle clips the striker's back leg", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_016", "Quick nutmeg draws a trip inside the left side of the box", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_017", "Midfielder arrives a split-second late on a shooting motion", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_018", "Heavy lunge catches the attacker's ankle in stoppage time", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_019", "Defender misses the ball completely on a penalty-box slide", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_020", "Winger skips past one and gets felled right inside the line", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_021", "Reckless challenge inside the 6-yard corner during a scramble", PenaltySubCase.FOUL_INSIDE_BOX),
            Triple("var_pen_022", "Tripping contact right on the painted white 18-yard chalk", PenaltySubCase.FOUL_INSIDE_BOX),
            // Clean ball-first tackles (20)
            Triple("var_pen_023", "Textbook sliding tackle pokes the ball away cleanly", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_024", "Center-back times a razor-sharp recovery block in the box", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_025", "Defender hooks the ball first before any follow-through", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_026", "Crucial goal-saving toe-poke sends the ball out for a corner", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_027", "Full-back slides across and sweeps the ball cleanly aside", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_028", "Brave goalkeeper dive smothers the ball cleanly at the feet", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_029", "Stopper gets a firm touch on the ball before the striker falls", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_030", "Brilliant scissor-free block nicks the ball off the attacker's toe", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_031", "Last-man slide wins all ball in a heart-stopping derby moment", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_032", "Defender anticipates the feint and strips the ball cleanly", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_033", "Attacker goes down easily after defender cleanly clears the ball", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_034", "Clinical side-foot interception knocks the ball away in the box", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_035", "World-class recovery lunge catches only the football", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_036", "Clean block tackle right on the penalty spot stops a tap-in", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_037", "Center-back wraps his boot cleanly around the ball first", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_038", "Full-back matches the winger stride for stride and wins the ball", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_039", "Defender reaches ahead and flicks the ball clear of danger", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_040", "Clean sliding challenge deflects the shot away inside the area", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_041", "Textbook Maldini-style slide wins the ball with zero foul", PenaltySubCase.CLEAN_BALL_TACKLE),
            Triple("var_pen_042", "Crisp toe-poke dispossesses the striker before the shot", PenaltySubCase.CLEAN_BALL_TACKLE),
            // Fouls just OUTSIDE the 18-yard box (18)
            Triple("var_pen_043", "Tangled legs right on the edge of the penalty box", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_044", "Winger tumbles into the box after contact outside the line", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_045", "Defender clips the striker just outside the D-arc", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_046", "Initial trip occurs centimeters short of the 18-yard line", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_047", "Tactical foul right before the forward enters the area", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_048", "Attacker dives forward into the box after an outside trip", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_049", "Late sliding foul starts clearly outside the penalty box", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_050", "Free-kick territory! Contact happens outside the 18-yard chalk", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_051", "Midfielder drags back the runner just before the box line", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_052", "Close edge-of-the-area collision checked by VAR replay", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_053", "Defender catches the winger's ankle half a yard outside", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_054", "High-speed breakaway halted inches before the penalty box", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_055", "Momentum carries the striker over the line after an outside foul", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_056", "Center-back steps out and trips the forward in front of the D", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_057", "Tight VAR geometry check: inside the box or free kick?", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_058", "Full-back lunges near the corner of the 18-yard area", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_059", "Last-second cynic trip stops the striker right outside the box", PenaltySubCase.FOUL_OUTSIDE_BOX),
            Triple("var_pen_060", "Ankle clip occurs just short of the white box boundary", PenaltySubCase.FOUL_OUTSIDE_BOX)
        )
        penaltyEntries.forEach { (id, headline, subCase) ->
            add(
                VarScenarioBlueprint(
                    id = id,
                    callType = VarCallType.PENALTY_CHECK,
                    headline = headline,
                    lane = VarPitchLane.CENTRAL_SPLIT,
                    preferredPenaltyCase = subCase
                )
            )
        }
    }

    val totalCount: Int get() = allBlueprints.size
}
