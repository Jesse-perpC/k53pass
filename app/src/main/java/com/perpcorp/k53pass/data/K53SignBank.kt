package com.perpcorp.k53pass.data

import com.perpcorp.k53pass.model.RoadSign
import com.perpcorp.k53pass.model.SignCategory
import com.perpcorp.k53pass.model.SignVisualType

object K53SignBank {

    val allSigns: List<RoadSign> = listOf(
        // --- REGULATORY SIGNS ---
        RoadSign(
            id = "r1_stop",
            sartsCode = "R1",
            name = "Stop",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.STOP_OCTAGON,
            meaning = "Bring your vehicle to a complete standstill before the stop line or intersection.",
            driverAction = "Stop completely, check all directions for cross-traffic and pedestrians, and proceed only when safe."
        ),
        RoadSign(
            id = "r2_yield",
            sartsCode = "R2",
            name = "Yield",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.YIELD_TRIANGLE,
            meaning = "Give right-of-way to all traffic and pedestrians on the intersecting road.",
            driverAction = "Slow down, prepare to stop if necessary, and do not enter until the way is clear."
        ),
        RoadSign(
            id = "r201_speed_60",
            sartsCode = "R201-60",
            name = "Speed Limit 60 km/h",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.SPEED_LIMIT_60,
            meaning = "Indicates the maximum legal speed limit of 60 km/h (standard urban limit).",
            driverAction = "Do not exceed 60 km/h under any circumstances, and drive slower if conditions demand."
        ),
        RoadSign(
            id = "r201_speed_120",
            sartsCode = "R201-120",
            name = "Speed Limit 120 km/h",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.SPEED_LIMIT_120,
            meaning = "Maximum legal speed limit of 120 km/h for light vehicles on a freeway.",
            driverAction = "Maintain safe following distance; heavy vehicles remain bound to their lower legal limits."
        ),
        RoadSign(
            id = "r214_no_overtaking",
            sartsCode = "R214",
            name = "No Overtaking",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.NO_OVERTAKING,
            meaning = "Prohibits overtaking any motor vehicle on this stretch of road.",
            driverAction = "Stay in your lane behind slower traffic until the prohibition ends."
        ),
        RoadSign(
            id = "r213_no_u_turn",
            sartsCode = "R213",
            name = "No U-Turn",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.NO_U_TURN,
            meaning = "Turning around to travel in the opposite direction is strictly prohibited.",
            driverAction = "Continue forward and use a legal intersection or roundabout to reverse direction."
        ),
        RoadSign(
            id = "r3_no_entry",
            sartsCode = "R3",
            name = "No Entry",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.NO_ENTRY,
            meaning = "Entry into this road or carriageway is prohibited to all vehicular traffic.",
            driverAction = "Do not enter; this usually guards a one-way street or freeway off-ramp."
        ),
        RoadSign(
            id = "r218_no_stopping",
            sartsCode = "R218",
            name = "No Stopping",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.NO_STOPPING,
            meaning = "Stopping your vehicle for any reason (even briefly to drop off passengers) is prohibited.",
            driverAction = "Keep moving unless compelled to stop by traffic signals, congestion, or a traffic officer."
        ),
        RoadSign(
            id = "r101_keep_left",
            sartsCode = "R101",
            name = "Keep Left",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.COMMAND_KEEP_LEFT,
            meaning = "Command sign instructing all drivers to pass strictly to the left of the obstruction or island.",
            driverAction = "Steer to the left side of the median or traffic island."
        ),
        RoadSign(
            id = "r105_turn_right",
            sartsCode = "R105",
            name = "Proceed Right Only",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.COMMAND_TURN_RIGHT,
            meaning = "Mandatory direction command: traffic must turn right at the upcoming junction.",
            driverAction = "Signal right in good time and turn right only."
        ),
        RoadSign(
            id = "r116_motorcycles_only",
            sartsCode = "R116",
            name = "Motorcycles Only",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.COMMAND_MOTORCYCLES_ONLY,
            meaning = "This lane or road section is reserved exclusively for Code 1 motorcycles.",
            driverAction = "Code 2 and Code 3 vehicles must stay out of this reserved lane."
        ),
        RoadSign(
            id = "r4_pedestrian_priority",
            sartsCode = "R4.1",
            name = "Pedestrian Priority",
            category = SignCategory.REGULATORY,
            visualType = SignVisualType.PEDESTRIAN_PRIORITY,
            meaning = "Pedestrians have absolute right-of-way throughout this shared zone.",
            driverAction = "Reduce to walking pace, yield to all pedestrians, and avoid sounding your hooter."
        ),

        // --- WARNING SIGNS ---
        RoadSign(
            id = "w202_sharp_curve_right",
            sartsCode = "W202",
            name = "Sharp Curve to Right",
            category = SignCategory.WARNING,
            visualType = SignVisualType.WARN_SHARP_CURVE_RIGHT,
            meaning = "Warns of an abrupt, sharp bend to the right ahead.",
            driverAction = "Reduce speed before entering the curve and stay strictly within your lane."
        ),
        RoadSign(
            id = "w320_steep_descent",
            sartsCode = "W320",
            name = "Steep Descent",
            category = SignCategory.WARNING,
            visualType = SignVisualType.WARN_STEEP_DESCENT,
            meaning = "Alerts drivers to a steep downhill gradient ahead.",
            driverAction = "Select a lower gear before descending to use engine braking and avoid brake fade."
        ),
        RoadSign(
            id = "w306_pedestrian_crossing",
            sartsCode = "W306",
            name = "Pedestrian Crossing Ahead",
            category = SignCategory.WARNING,
            visualType = SignVisualType.WARN_PEDESTRIAN_CROSSING,
            meaning = "Warns that a marked pedestrian crossing lies ahead.",
            driverAction = "Scan both pavements, slow down, and be ready to stop for crossing pedestrians."
        ),
        RoadSign(
            id = "w301_traffic_signals",
            sartsCode = "W301",
            name = "Traffic Signals Ahead",
            category = SignCategory.WARNING,
            visualType = SignVisualType.WARN_TRAFFIC_SIGNALS,
            meaning = "Alerts you to an upcoming intersection controlled by traffic lights (robots).",
            driverAction = "Anticipate a possible red signal and check mirrors before braking."
        ),
        RoadSign(
            id = "w102_four_way_stop",
            sartsCode = "W102",
            name = "4-Way Stop Ahead",
            category = SignCategory.WARNING,
            visualType = SignVisualType.WARN_FOUR_WAY_STOP,
            meaning = "Warns that an intersection ahead is controlled by stop signs on all approaches.",
            driverAction = "Prepare to stop; vehicles proceed strictly in the order in which they came to a standstill."
        ),
        RoadSign(
            id = "w316_railway_crossing",
            sartsCode = "W316",
            name = "Railway Crossing Ahead",
            category = SignCategory.WARNING,
            visualType = SignVisualType.WARN_RAILWAY_CROSSING,
            meaning = "Indicates a level railway crossing ahead (possibly without booms).",
            driverAction = "Slow down, look and listen in both directions, and never cross if a train approaches."
        ),
        RoadSign(
            id = "w310_domestic_animals",
            sartsCode = "W310",
            name = "Domestic Animals Ahead",
            category = SignCategory.WARNING,
            visualType = SignVisualType.WARN_DOMESTIC_ANIMALS,
            meaning = "Cattle or livestock may wander across or along the roadway.",
            driverAction = "Slow down, pass animals slowly with wide clearance, and do not hoot abruptly."
        ),
        RoadSign(
            id = "w329_slippery_road",
            sartsCode = "W329",
            name = "Slippery Road Surface",
            category = SignCategory.WARNING,
            visualType = SignVisualType.WARN_SLIPPERY_ROAD,
            meaning = "Road surface ahead may have severely reduced tyre grip, especially when wet.",
            driverAction = "Double following distance to 4 seconds, avoid sudden braking, and steer smoothly."
        ),

        // --- GUIDANCE & INFORMATION SIGNS ---
        RoadSign(
            id = "g2_freeway_start",
            sartsCode = "G2",
            name = "Freeway Begins",
            category = SignCategory.GUIDANCE,
            visualType = SignVisualType.GUIDE_FREEWAY_START,
            meaning = "Marks the start of a national freeway where special freeway regulations apply.",
            driverAction = "No pedestrians, cycles, mopeds, animals, or stopping on the freeway are permitted."
        ),
        RoadSign(
            id = "g7_hospital",
            sartsCode = "GF2",
            name = "Hospital Ahead",
            category = SignCategory.GUIDANCE,
            visualType = SignVisualType.GUIDE_HOSPITAL,
            meaning = "Directs motorists to a nearby hospital or trauma care facility.",
            driverAction = "Drive attentively, watch for ambulances, and avoid unnecessary horn noise."
        ),
        RoadSign(
            id = "g11_dead_end",
            sartsCode = "IN11",
            name = "Cul-de-Sac (Dead End)",
            category = SignCategory.GUIDANCE,
            visualType = SignVisualType.GUIDE_DEAD_END,
            meaning = "Indicates that the road ahead has no through exit for vehicles.",
            driverAction = "Only enter if your destination is on this street."
        ),
        RoadSign(
            id = "g5_roundabout_ahead",
            sartsCode = "GD5",
            name = "Traffic Circle Layout",
            category = SignCategory.GUIDANCE,
            visualType = SignVisualType.GUIDE_ROUNDABOUT,
            meaning = "Displays upcoming exits on a roundabout / traffic circle.",
            driverAction = "Select your approach lane early and yield to traffic already circulating clockwise from the right."
        ),

        // --- TEMPORARY SIGNS ---
        RoadSign(
            id = "tw336_roadworks",
            sartsCode = "TW336",
            name = "Roadworks Ahead",
            category = SignCategory.TEMPORARY,
            visualType = SignVisualType.TEMP_ROADWORKS,
            meaning = "Temporary warning sign indicating construction crews and machinery ahead.",
            driverAction = "Slow down immediately and obey all temporary yellow signs, which override permanent signs."
        ),
        RoadSign(
            id = "tr201_temp_40",
            sartsCode = "TR201-40",
            name = "Temporary Speed Limit 40 km/h",
            category = SignCategory.TEMPORARY,
            visualType = SignVisualType.TEMP_SPEED_40,
            meaning = "Temporary mandatory speed limit of 40 km/h through a work or hazard zone.",
            driverAction = "Reduce speed to 40 km/h or below; this yellow sign overrides normal permanent limits."
        ),
        RoadSign(
            id = "tw341_lane_closed",
            sartsCode = "TW341",
            name = "Right Lane Closed Ahead",
            category = SignCategory.TEMPORARY,
            visualType = SignVisualType.TEMP_LANE_CLOSED_RIGHT,
            meaning = "The right-hand traffic lane ends temporarily ahead.",
            driverAction = "Check blind spots, indicate left, and merge safely into the open left lane early."
        ),
        RoadSign(
            id = "tw343_flagman",
            sartsCode = "TW343",
            name = "Flagman Ahead",
            category = SignCategory.TEMPORARY,
            visualType = SignVisualType.TEMP_FLAGMAN,
            meaning = "A traffic controller with flags or stop/go board is regulating traffic ahead.",
            driverAction = "Be prepared to stop on command and proceed only when signalled."
        ),

        // --- ROAD MARKINGS & TRAFFIC SIGNALS ---
        RoadSign(
            id = "rm1_solid_barrier",
            sartsCode = "RM4.1",
            name = "No-Overtaking Solid Line",
            category = SignCategory.MARKINGS_SIGNALS,
            visualType = SignVisualType.MARKING_SOLID_BARRIER,
            meaning = "Continuous white barrier line separating opposing lanes of traffic.",
            driverAction = "Never cross or straddle this solid line except to access property or avoid an obstacle."
        ),
        RoadSign(
            id = "rm4_yellow_edge",
            sartsCode = "RM4.2",
            name = "Left Yellow Edge Line",
            category = SignCategory.MARKINGS_SIGNALS,
            visualType = SignVisualType.MARKING_YELLOW_EDGE,
            meaning = "Marks the left shoulder edge of the carriageway; not a normal driving lane.",
            driverAction = "Do not drive left of the yellow line unless letting faster traffic pass safely on single-lane open roads in daylight."
        ),
        RoadSign(
            id = "rm7_painted_island",
            sartsCode = "RM7",
            name = "Painted Traffic Island",
            category = SignCategory.MARKINGS_SIGNALS,
            visualType = SignVisualType.MARKING_PEDESTRIAN_ISLAND,
            meaning = "Diagonal hatched markings separating lanes or protecting turning traffic.",
            driverAction = "Driving, stopping, or parking on a painted island is strictly illegal."
        ),
        RoadSign(
            id = "sig_flashing_arrow",
            sartsCode = "S10",
            name = "Flashing Green Arrow",
            category = SignCategory.MARKINGS_SIGNALS,
            visualType = SignVisualType.SIGNAL_FLASHING_GREEN_ARROW,
            meaning = "Permits turning in the direction of the arrow even if the main light is red.",
            driverAction = "Proceed carefully in the arrow direction while yielding to pedestrians in the crosswalk."
        )
    )

    fun byId(id: String?): RoadSign? = allSigns.firstOrNull { it.id == id }
}
