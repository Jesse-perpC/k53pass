package com.perpcorp.k53pass.data

import com.perpcorp.k53pass.model.K53Question
import com.perpcorp.k53pass.model.K53Section
import com.perpcorp.k53pass.model.VehicleCode

object K53QuestionBank {

    private val allCodes = setOf(VehicleCode.CODE_1, VehicleCode.CODE_2, VehicleCode.CODE_3)
    private val code1Only = setOf(VehicleCode.CODE_1)
    private val code2Only = setOf(VehicleCode.CODE_2)
    private val code3Only = setOf(VehicleCode.CODE_3)
    private val code2And3 = setOf(VehicleCode.CODE_2, VehicleCode.CODE_3)

    private val rulesQuestions: List<K53Question> = listOf(
        K53Question(
            id = "rule_01",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "Unless otherwise indicated by a road sign, what is the general speed limit on a public road within an urban area in South Africa?",
            options = listOf("60 km/h", "80 km/h", "50 km/h", "70 km/h"),
            correctIndex = 0,
            explanation = "Under the National Road Traffic Act, the default general speed limit inside an urban area is 60 km/h unless posted otherwise."
        ),
        K53Question(
            id = "rule_02",
            section = K53Section.RULES,
            applicableCodes = setOf(VehicleCode.CODE_1, VehicleCode.CODE_2),
            prompt = "What is the general maximum speed limit for a light motor vehicle or motorcycle on a South African freeway?",
            options = listOf("120 km/h", "100 km/h", "130 km/h", "110 km/h"),
            correctIndex = 0,
            explanation = "Light motor vehicles (≤ 9,000 kg GVM) and motorcycles may travel up to 120 km/h on freeways unless lower signs are displayed."
        ),
        K53Question(
            id = "rule_03",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "What is the general speed limit on a rural public road outside an urban area that is NOT a freeway?",
            options = listOf("100 km/h", "120 km/h", "80 km/h", "90 km/h"),
            correctIndex = 0,
            explanation = "Outside urban areas on non-freeway public roads, the general speed limit is 100 km/h unless otherwise signposted."
        ),
        K53Question(
            id = "rule_04",
            section = K53Section.RULES,
            applicableCodes = code3Only,
            prompt = "What is the maximum legal speed limit for a heavy goods vehicle with a GVM exceeding 9,000 kg on any public road?",
            options = listOf("80 km/h", "100 km/h", "120 km/h", "90 km/h"),
            correctIndex = 0,
            explanation = "Heavy goods vehicles exceeding 9,000 kg GVM are legally restricted to a maximum speed of 80 km/h even on freeways."
        ),
        K53Question(
            id = "rule_05",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "Under normal dry daytime driving conditions, what is the minimum safe following distance behind the vehicle ahead?",
            options = listOf("A 2-second time gap", "A 1-second time gap", "10 metres regardless of speed", "A 5-second time gap"),
            correctIndex = 0,
            explanation = "K53 requires at least a 2-second following distance on dry roads so you have time to react and brake safely."
        ),
        K53Question(
            id = "rule_06",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "When driving in rain, mist, or on a slippery surface, how should you adjust your following distance?",
            options = listOf(
                "Increase it to at least 4 seconds",
                "Keep the usual 2-second gap",
                "Move closer to see the tail-lights ahead",
                "Drive with hazard lights flashing continuously"
            ),
            correctIndex = 0,
            explanation = "Wet or poor visibility conditions double your stopping distance, requiring at least a 4-second following gap."
        ),
        K53Question(
            id = "rule_07",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "At a 4-way stop intersection, which vehicle has the right to proceed first?",
            options = listOf(
                "The vehicle that stopped completely first",
                "The vehicle approaching from the right",
                "The largest heavy vehicle present",
                "The vehicle travelling straight ahead"
            ),
            correctIndex = 0,
            explanation = "At a 4-way stop, drivers must come to a complete stop and proceed strictly in the order in which they stopped."
        ),
        K53Question(
            id = "rule_08",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "When approaching a South African traffic circle (roundabout), to whom must you yield?",
            options = listOf(
                "Traffic already inside the circle approaching from your right",
                "Traffic waiting to enter from your left",
                "Only heavy vehicles and buses",
                "No one; vehicles entering always have priority"
            ),
            correctIndex = 0,
            explanation = "Traffic circulates clockwise in South Africa, so approaching drivers must yield to vehicles already in the circle from the right."
        ),
        K53Question(
            id = "rule_09",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "What is the legal blood alcohol concentration (BAC) limit for an ordinary private driver in South Africa?",
            options = listOf(
                "Less than 0.05 g per 100 ml of blood",
                "Less than 0.08 g per 100 ml of blood",
                "Less than 0.10 g per 100 ml of blood",
                "0.05 g per 10 ml of blood"
            ),
            correctIndex = 0,
            explanation = "For private drivers, blood alcohol must be strictly below 0.05 g per 100 ml (and below 0.02 g per 100 ml for professional PrDP drivers)."
        ),
        K53Question(
            id = "rule_10",
            section = K53Section.RULES,
            applicableCodes = code3Only,
            prompt = "What is the maximum legal blood alcohol limit for a professional driver holding a PrDP (heavy goods or passenger)?",
            options = listOf(
                "Less than 0.02 g per 100 ml",
                "Less than 0.05 g per 100 ml",
                "Less than 0.08 g per 100 ml",
                "Less than 0.04 g per 100 ml"
            ),
            correctIndex = 0,
            explanation = "Professional drivers (PrDP holders) have a stricter legal limit of less than 0.02 g of alcohol per 100 ml of blood."
        ),
        K53Question(
            id = "rule_11",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "How close to an intersection (measured from the corner) is parking prohibited?",
            options = listOf("Within 5 metres", "Within 2 metres", "Within 12 metres", "Within 15 metres"),
            correctIndex = 0,
            explanation = "You may not park within 5 metres of an intersection so sightlines for turning and crossing traffic remain unobstructed."
        ),
        K53Question(
            id = "rule_12",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "Within what distance of a marked pedestrian crossing is it illegal to park on the approach side?",
            options = listOf("Within 9 metres", "Within 3 metres", "Within 15 metres", "Within 1.5 metres"),
            correctIndex = 0,
            explanation = "You may not park within 9 metres on the approach side of a pedestrian crossing so pedestrians remain visible to approaching drivers."
        ),
        K53Question(
            id = "rule_13",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "How far from a fire hydrant must you leave clear space when parking?",
            options = listOf("At least 1.5 metres on either side", "At least 5 metres", "At least 0.5 metres", "At least 9 metres"),
            correctIndex = 0,
            explanation = "Vehicles may not be parked within 1.5 metres on either side of a fire hydrant."
        ),
        K53Question(
            id = "rule_14",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "Within what distance of a tunnel, bridge, or subway are you prohibited from parking?",
            options = listOf("Within 6 metres", "Within 2 metres", "Within 15 metres", "Within 1 metre"),
            correctIndex = 0,
            explanation = "Parking is prohibited within 6 metres of any tunnel, subway, or bridge."
        ),
        K53Question(
            id = "rule_15",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "When are you legally allowed to overtake another vehicle on the left-hand side?",
            options = listOf(
                "When the vehicle ahead is turning right and there is safe space on the left",
                "Whenever the right lane is moving slowly on a single-lane road",
                "By driving onto the gravel shoulder at any time",
                "Inside a pedestrian crossing zone"
            ),
            correctIndex = 0,
            explanation = "Overtaking on the left is only permitted if the vehicle ahead has signalled and moved to turn right, on multi-lane one-way roads, or when directed by an officer."
        ),
        K53Question(
            id = "rule_16",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "Under what limited circumstance may a driver cross onto the left of a yellow edge line to let faster traffic pass?",
            options = listOf(
                "On a single-lane road outside an urban area, during daylight, when clear for at least 150 m",
                "At night on any freeway",
                "Whenever you want to overtake a truck on the left",
                "In heavy mist to drive faster"
            ),
            correctIndex = 0,
            explanation = "Only on non-urban single-carriageway roads in clear daylight with at least 150 m visibility may you temporarily pull left to allow faster traffic to pass."
        ),
        K53Question(
            id = "rule_17",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "What is the minimum visibility distance required ahead before overtaking near a blind rise or curve?",
            options = listOf(
                "You must never overtake where you cannot see oncoming traffic clearly enough to complete the manoeuvre safely",
                "20 metres is sufficient",
                "Overtaking is permitted if you flash your brights",
                "Only during daytime hours"
            ),
            correctIndex = 0,
            explanation = "Never overtake near the summit of a rise or on a curve where sight distance is insufficient to complete the pass without endangering oncoming traffic."
        ),
        K53Question(
            id = "rule_18",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "When must your vehicle's headlamps (lights) be switched on?",
            options = listOf(
                "Between sunset and sunrise, and whenever visibility is under 150 metres",
                "Only after 20:00 in winter",
                "Only outside municipal street-lit areas",
                "Only when driving faster than 80 km/h"
            ),
            correctIndex = 0,
            explanation = "Headlamps must be lit from sunset to sunrise and at any time when persons or vehicles are not clearly visible at 150 metres."
        ),
        K53Question(
            id = "rule_19",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "At night, when approaching an oncoming vehicle or following closely behind another vehicle, when must you dip your bright beams?",
            options = listOf(
                "So as not to dazzle the oncoming or preceding driver",
                "Only within 10 metres of the other vehicle",
                "Never dip lights on rural roads",
                "Switch off all headlamps and use parking lights only"
            ),
            correctIndex = 0,
            explanation = "Bright (main) beams must be dipped to low beam in good time so they do not blind oncoming drivers or reflect in the mirrors of vehicles ahead."
        ),
        K53Question(
            id = "rule_20",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "What is the maximum distance your vehicle may be towed by another vehicle using a tow-rope or chain?",
            options = listOf(
                "The tow-rope must not exceed 3.5 metres in length",
                "Up to 8 metres is allowed",
                "Up to 10 metres on freeways",
                "There is no maximum length"
            ),
            correctIndex = 0,
            explanation = "When towing with a rope or bar, the space between the two vehicles may not exceed 3.5 metres."
        ),
        K53Question(
            id = "rule_21",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "At what maximum speed may a vehicle tow another vehicle using a tow-rope (not a rigid drawbar)?",
            options = listOf("30 km/h", "60 km/h", "80 km/h", "50 km/h"),
            correctIndex = 0,
            explanation = "If towing with a flexible rope or cable, the maximum legal speed is 30 km/h (and no passengers may ride in the towed vehicle)."
        ),
        K53Question(
            id = "rule_22",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "In the K53 defensive driving system, what is the correct sequence before changing lanes or turning?",
            options = listOf(
                "Check mirrors, check blind spot, signal, check mirrors/blind spot again, then steer",
                "Signal first, then steer immediately",
                "Sound your hooter and switch lanes",
                "Steer first, then cancel your indicator"
            ),
            correctIndex = 0,
            explanation = "K53 mandates checking mirrors and blind spots before signalling and verifying the blind spot again right before moving laterally."
        ),
        K53Question(
            id = "rule_23",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "When an emergency vehicle approaches sounding a siren and flashing red/blue/amber warning lights, what must you do?",
            options = listOf(
                "Give immediate right-of-way and move safely left to stop if necessary",
                "Speed up to stay ahead of the ambulance",
                "Stop dead in the middle of an intersection",
                "Follow closely behind it to clear traffic"
            ),
            correctIndex = 0,
            explanation = "All road users must yield immediate right-of-way to emergency vehicles displaying flashing lights and sounding a siren."
        ),
        K53Question(
            id = "rule_24",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "When driving on a freeway, which of the following is strictly prohibited?",
            options = listOf(
                "Reversing, making a U-turn, or stopping except in an emergency",
                "Overtaking in the right-hand lane",
                "Driving at 100 km/h in the left lane",
                "Using indicators before taking an off-ramp"
            ),
            correctIndex = 0,
            explanation = "Freeways strictly prohibit reversing, U-turns, learner pedestrians, bicycles, animals, and non-emergency stopping."
        ),
        K53Question(
            id = "rule_25",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "If you hold a South African Learner's Licence for a Code 2 or Code 3 vehicle, under what condition may you drive?",
            options = listOf(
                "Only when accompanied by a person holding a valid driving licence for that same vehicle class",
                "Alone during daytime hours only",
                "Only on quiet residential streets without supervision",
                "With any passenger over 18 years old"
            ),
            correctIndex = 0,
            explanation = "Code 2 and Code 3 learner drivers must be accompanied by a licensed driver seated beside them (or in the cab) holding a valid licence for that class."
        ),
        K53Question(
            id = "rule_26",
            section = K53Section.RULES,
            applicableCodes = code1Only,
            prompt = "As a Code 1 motorcycle learner's licence holder, are you legally allowed to carry a pillion passenger?",
            options = listOf(
                "No, a motorcycle learner's licence holder may NOT carry any passenger",
                "Yes, if the passenger wears a helmet",
                "Yes, if the passenger holds a full motorcycle licence",
                "Yes, during daylight only"
            ),
            correctIndex = 0,
            explanation = "Unlike Code 2/3 learners who require a supervisor, Code 1 motorcycle learners ride solo and may NOT carry any pillion passenger."
        ),
        K53Question(
            id = "rule_27",
            section = K53Section.RULES,
            applicableCodes = code1Only,
            prompt = "When riding a motorcycle on a South African public road, when must the motorcycle's headlamp be switched on?",
            options = listOf(
                "At all times—both day and night",
                "Only between sunset and sunrise",
                "Only when raining",
                "Only on freeways"
            ),
            correctIndex = 0,
            explanation = "Motorcycles must keep their headlamps lit at all times while riding on public roads to improve daytime conspicuity."
        ),
        K53Question(
            id = "rule_28",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "What is the minimum legal tyre tread depth across the main grooves of a motor vehicle tyre in South Africa?",
            options = listOf("1.0 mm", "0.5 mm", "3.0 mm", "2.5 mm"),
            correctIndex = 0,
            explanation = "Tyre tread pattern must be clearly visible and have a depth of at least 1 millimetre across the entire tread surface."
        ),
        K53Question(
            id = "rule_29",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "When are you allowed to use a handheld cell phone while driving a motor vehicle?",
            options = listOf(
                "Never while driving, unless parked safely out of the flow of traffic",
                "When stopped at a red traffic light",
                "When driving under 40 km/h",
                "Only to read navigation messages"
            ),
            correctIndex = 0,
            explanation = "Holding or operating a mobile phone while driving (including waiting at a red light) is illegal on South African public roads."
        ),
        K53Question(
            id = "rule_30",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "What colour retro-reflector or warning triangle must be carried in light and heavy motor vehicles for breakdowns?",
            options = listOf(
                "A red reflective emergency warning triangle placed at least 45 m behind the vehicle",
                "A yellow flag waved from the window",
                "A blue warning cone placed 5 m behind",
                "No emergency warning device is required"
            ),
            correctIndex = 0,
            explanation = "Vehicles (excluding motorcycles) must carry a standard red reflective warning triangle, placed at least 45 m behind during a breakdown."
        ),
        K53Question(
            id = "rule_31",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "For how long is a newly issued South African Learner's Licence valid?",
            options = listOf("24 months", "12 months", "18 months", "6 months"),
            correctIndex = 0,
            explanation = "A South African Learner's Licence is valid for 24 months from the date of issue."
        ),
        K53Question(
            id = "rule_32",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "When turning at a T-junction from a minor terminating road onto a through road, who has right-of-way?",
            options = listOf(
                "Traffic already travelling along the through road in both directions",
                "Traffic turning left from the terminating road",
                "Whichever vehicle arrives faster",
                "Vehicles turning right always have priority"
            ),
            correctIndex = 0,
            explanation = "At a T-junction, traffic on the terminating road must yield to all vehicles and pedestrians on the continuous through road."
        ),
        K53Question(
            id = "rule_33",
            section = K53Section.RULES,
            applicableCodes = code2And3,
            prompt = "When parking facing downhill on a road with a kerb, which way should you turn your front wheels?",
            options = listOf(
                "Toward the kerb (left in South Africa)",
                "Away from the kerb",
                "Straight ahead",
                "Leave the vehicle in neutral without handbrake"
            ),
            correctIndex = 0,
            explanation = "Facing downhill, turn your front wheels toward the kerb so if brakes fail, the kerb stops the car from rolling into traffic."
        ),
        K53Question(
            id = "rule_34",
            section = K53Section.RULES,
            applicableCodes = code3Only,
            prompt = "When a load on a heavy vehicle projects more than 150 mm to the side or more than 300 mm to the rear, what must mark it?",
            options = listOf(
                "A red flag (300x300 mm) by day and red/white reflectors or lamps at night",
                "Only hazard warning lights",
                "A green cloth tied to the bumper",
                "No marker is needed under 2 metres"
            ),
            correctIndex = 0,
            explanation = "Projecting loads require a 300x300 mm red flag during daytime and appropriate reflective/lit markers at night."
        ),
        K53Question(
            id = "rule_35",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "When driving on a public road outside an urban area, where must you NOT stop or park your vehicle?",
            options = listOf(
                "On the roadway itself, unless in an emergency or designated bay",
                "Inside a paved rest lay-by",
                "Completely off the roadway on a safe flat verge",
                "More than 15 metres clear of any junction"
            ),
            correctIndex = 0,
            explanation = "Outside urban areas, vehicles must not stop or park on the roadway itself where they obstruct traffic or sightlines."
        ),
        K53Question(
            id = "rule_36",
            section = K53Section.RULES,
            applicableCodes = allCodes,
            prompt = "What is the rule regarding pedestrians already crossing at a marked pedestrian crossing or intersection?",
            options = listOf(
                "Drivers must yield right-of-way and allow pedestrians to cross safely",
                "Pedestrians must sprint out of the way of turning traffic",
                "Drivers may sound their hooter to claim priority",
                "Yielding applies only at school crossings"
            ),
            correctIndex = 0,
            explanation = "Drivers must always yield to pedestrians who have entered a pedestrian crossing or are crossing in front of turning traffic."
        )
    )

    private val signsQuestions: List<K53Question> = listOf(
        K53Question(
            id = "sign_q_01",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r1_stop",
            prompt = "What does this octagonal red regulatory sign instruct you to do?",
            options = listOf(
                "Bring your vehicle to a complete standstill and yield to cross-traffic",
                "Slow down and roll through if no cars are visible",
                "Stop only when a pedestrian is waiting",
                "Mandatory speed reduction to 20 km/h"
            ),
            correctIndex = 0,
            explanation = "R1 (Stop) requires a complete standstill behind the stop line before proceeding safely."
        ),
        K53Question(
            id = "sign_q_02",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r2_yield",
            prompt = "Identify the meaning of this inverted red-bordered triangle:",
            options = listOf(
                "Yield right-of-way to all traffic on the intersecting road",
                "Sharp hazard warning ahead",
                "Come to a mandatory full stop in all cases",
                "No entry for heavy vehicles"
            ),
            correctIndex = 0,
            explanation = "R2 (Yield) requires you to give way to cross-traffic and stop if necessary to avoid interference."
        ),
        K53Question(
            id = "sign_q_03",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r201_speed_60",
            prompt = "What does this regulatory circular sign indicate?",
            options = listOf(
                "Maximum legal speed limit of 60 km/h",
                "Minimum compulsory speed of 60 km/h",
                "Recommended advisory speed of 60 km/h",
                "Distance of 60 km to the next town"
            ),
            correctIndex = 0,
            explanation = "R201-60 sets a mandatory maximum speed limit of 60 km/h."
        ),
        K53Question(
            id = "sign_q_04",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r201_speed_120",
            prompt = "When you see this sign on a South African freeway, what does it signify?",
            options = listOf(
                "Light motor vehicles may travel up to 120 km/h maximum",
                "All vehicles including heavy trucks must drive at 120 km/h",
                "Freeway ends in 120 metres",
                "Minimum speed is 120 km/h"
            ),
            correctIndex = 0,
            explanation = "R201-120 sets the general 120 km/h maximum limit; heavy vehicles over 9,000 kg remain capped at 80 km/h."
        ),
        K53Question(
            id = "sign_q_05",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r214_no_overtaking",
            prompt = "What prohibition is shown by this sign?",
            options = listOf(
                "No overtaking of any motor vehicle allowed",
                "Two-way traffic ahead",
                "No heavy vehicles in the right lane",
                "Passing allowed on the left only"
            ),
            correctIndex = 0,
            explanation = "R214 prohibits overtaking any motor vehicle along the marked section."
        ),
        K53Question(
            id = "sign_q_06",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r213_no_u_turn",
            prompt = "What manoeuvre does this sign forbid?",
            options = listOf(
                "Making a U-turn",
                "Turning right at the next street",
                "Reversing into a parking bay",
                "Hairpin bend ahead"
            ),
            correctIndex = 0,
            explanation = "R213 strictly prohibits turning around (U-turn) on the roadway."
        ),
        K53Question(
            id = "sign_q_07",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r3_no_entry",
            prompt = "What does this solid red circle with a horizontal white bar indicate?",
            options = listOf(
                "No entry to any vehicular traffic",
                "Road closed for 100 metres ahead",
                "Toll gate or boom ahead",
                "No parking between 06:00 and 18:00"
            ),
            correctIndex = 0,
            explanation = "R3 (No Entry) forbids all vehicles from entering the road from this direction."
        ),
        K53Question(
            id = "sign_q_08",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r218_no_stopping",
            prompt = "What does the red X inside a blue/red circle (R218) mean?",
            options = listOf(
                "No stopping at any time (not even to drop off passengers)",
                "No parking longer than 5 minutes",
                "Railway level crossing closed",
                "End of speed restriction"
            ),
            correctIndex = 0,
            explanation = "R218 (No Stopping) forbids stopping for any reason except when forced by traffic signals, congestion, or an officer."
        ),
        K53Question(
            id = "sign_q_09",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r101_keep_left",
            prompt = "Why is this command sign blue with a white downward-left arrow?",
            options = listOf(
                "You are legally commanded to keep to the left of the island or obstruction",
                "Left lane ends ahead",
                "Recommended tourist detour to the left",
                "Only bicycles may keep left"
            ),
            correctIndex = 0,
            explanation = "Blue circular signs are mandatory command signs. R101 orders all drivers to pass strictly to the left."
        ),
        K53Question(
            id = "sign_q_10",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r105_turn_right",
            prompt = "What does this blue circular command sign require at the next junction?",
            options = listOf(
                "You must proceed right only",
                "One-way street begins to the right",
                "Warning of a sharp curve to the right",
                "Right lane merges left"
            ),
            correctIndex = 0,
            explanation = "R105 (Proceed Right Only) is a mandatory command requiring traffic to turn right."
        ),
        K53Question(
            id = "sign_q_11",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r116_motorcycles_only",
            prompt = "Who is permitted to use a lane marked with this blue circular sign?",
            options = listOf(
                "Only motorcycles (Code 1)",
                "All two-wheeled vehicles including bicycles only",
                "Motorcycles prohibited",
                "Delivery vans and motorcycles"
            ),
            correctIndex = 0,
            explanation = "R116 reserves the carriageway or lane exclusively for motorcycles."
        ),
        K53Question(
            id = "sign_q_12",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "r4_pedestrian_priority",
            prompt = "What does this rectangular/diamond-bordered pedestrian zone sign signify?",
            options = listOf(
                "Pedestrian priority area—drive at walking pace and yield to all pedestrians",
                "Pedestrians are prohibited from entering",
                "School playground 500 m ahead",
                "Marked crosswalk ends here"
            ),
            correctIndex = 0,
            explanation = "R4.1 designates a pedestrian priority zone where pedestrians have absolute right-of-way."
        ),
        K53Question(
            id = "sign_q_13",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "w202_sharp_curve_right",
            prompt = "What hazard does this warning triangle alert you to?",
            options = listOf(
                "Sharp curve to the right ahead",
                "Mandatory right turn ahead",
                "Side road joining from the right",
                "Slippery road when turning"
            ),
            correctIndex = 0,
            explanation = "W202 warns drivers to slow down before entering a sharp bend to the right."
        ),
        K53Question(
            id = "sign_q_14",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "w320_steep_descent",
            prompt = "What should a driver prepare for upon seeing this warning sign?",
            options = listOf(
                "A steep downhill descent ahead—select a lower gear early",
                "Steep uphill climb ahead",
                "Uneven speed bumps ahead",
                "Low-flying aircraft zone"
            ),
            correctIndex = 0,
            explanation = "W320 warns of a steep downhill gradient; engaging a lower gear prevents brake overheating."
        ),
        K53Question(
            id = "sign_q_15",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "w306_pedestrian_crossing",
            prompt = "What does this triangular warning sign indicate?",
            options = listOf(
                "A marked pedestrian crossing lies ahead",
                "Pedestrians prohibited beyond this point",
                "Pedestrian priority mall zone",
                "Hiking trail parking ahead"
            ),
            correctIndex = 0,
            explanation = "W306 alerts drivers to prepare to yield or stop at an upcoming marked pedestrian crossing."
        ),
        K53Question(
            id = "sign_q_16",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "w301_traffic_signals",
            prompt = "Identify this SARTSM warning sign:",
            options = listOf(
                "Traffic signals (robots) ahead",
                "Overhead gantry cameras ahead",
                "Level railway warning lights ahead",
                "4-way stop intersection ahead"
            ),
            correctIndex = 0,
            explanation = "W301 warns of an upcoming signalized intersection so drivers can adjust speed early."
        ),
        K53Question(
            id = "sign_q_17",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "w102_four_way_stop",
            prompt = "What intersection control lies ahead when you see this warning sign?",
            options = listOf(
                "A 4-way stop ahead",
                "A crossroad with no traffic control",
                "A hospital emergency entrance",
                "A dual-carriageway interchange"
            ),
            correctIndex = 0,
            explanation = "W102 warns of a 4-way stop intersection ahead where all approaches must stop."
        ),
        K53Question(
            id = "sign_q_18",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "w316_railway_crossing",
            prompt = "What does this warning sign depict?",
            options = listOf(
                "A railway level crossing ahead",
                "A bridge under construction",
                "Cattle grid ahead",
                "Road narrows on both sides"
            ),
            correctIndex = 0,
            explanation = "W316 warns of a railway crossing ahead; slow down, look both ways, and listen for trains."
        ),
        K53Question(
            id = "sign_q_19",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "w310_domestic_animals",
            prompt = "How should you respond when you encounter this warning sign?",
            options = listOf(
                "Slow down and watch for domestic livestock on or near the road",
                "Sound your hooter continuously to chase animals off",
                "Accelerate past before animals cross",
                "This indicates a wild game reserve only"
            ),
            correctIndex = 0,
            explanation = "W310 warns of domestic animals (such as cattle). Slow down and avoid startling them with your hooter."
        ),
        K53Question(
            id = "sign_q_20",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "w329_slippery_road",
            prompt = "What condition does this warning sign alert drivers to?",
            options = listOf(
                "Slippery road surface ahead—avoid harsh braking or sharp steering",
                "Winding mountain pass for 10 km",
                "Lane switching permitted ahead",
                "Gravel road starts immediately"
            ),
            correctIndex = 0,
            explanation = "W329 indicates reduced tyre grip ahead; increase following distance and brake gently."
        ),
        K53Question(
            id = "sign_q_21",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "g2_freeway_start",
            prompt = "What does this green rectangular guidance sign mark?",
            options = listOf(
                "Beginning of a freeway where freeway rules apply",
                "Overpass bridge weight limit",
                "National toll plaza 1 km ahead",
                "Urban arterial bypass"
            ),
            correctIndex = 0,
            explanation = "G2 indicates the start of a dual-carriageway freeway; pedestrians, bicycles, and stopping are prohibited."
        ),
        K53Question(
            id = "sign_q_22",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "g7_hospital",
            prompt = "What facility does this guidance sign indicate?",
            options = listOf(
                "Hospital or trauma care facility nearby",
                "4-way intersection ahead",
                "Emergency breakdown telephone",
                "Pharmacy open 24 hours"
            ),
            correctIndex = 0,
            explanation = "The white 'H' on a blue/green panel directs motorists toward a hospital."
        ),
        K53Question(
            id = "sign_q_23",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "g11_dead_end",
            prompt = "What does this guidance sign tell drivers about the street ahead?",
            options = listOf(
                "Cul-de-sac (dead end)—no through road for vehicles",
                "Road closed due to flooding",
                "Stop line 50 metres ahead",
                "T-junction with stop control"
            ),
            correctIndex = 0,
            explanation = "IN11 warns that the road terminates ahead with no through route."
        ),
        K53Question(
            id = "sign_q_24",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "g5_roundabout_ahead",
            prompt = "What does this guidance diagram indicate?",
            options = listOf(
                "Upcoming traffic circle (roundabout) layout and exits",
                "U-turn bay exclusively for trucks",
                "Passing loop for slow vehicles",
                "End of dual carriageway"
            ),
            correctIndex = 0,
            explanation = "GD5 previews the geometry and exits of an upcoming roundabout so you can choose the correct lane early."
        ),
        K53Question(
            id = "sign_q_25",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "tw336_roadworks",
            prompt = "Why does this warning sign have a bright yellow background?",
            options = listOf(
                "It is a temporary sign for roadworks and overrides permanent signs while active",
                "It applies only to tourist buses",
                "It is purely advisory and optional to obey",
                "It applies only at night"
            ),
            correctIndex = 0,
            explanation = "Yellow-backed signs in South Africa are Temporary signs (e.g. TW336 Roadworks) and legally override permanent signs."
        ),
        K53Question(
            id = "sign_q_26",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "tr201_temp_40",
            prompt = "If you see a yellow-backed 40 km/h sign next to a permanent 80 km/h sign, what speed must you obey?",
            options = listOf(
                "40 km/h—temporary regulatory signs override permanent signs",
                "80 km/h—permanent signs always take priority",
                "60 km/h average between both signs",
                "40 km/h applies only if workers are visible"
            ),
            correctIndex = 0,
            explanation = "Temporary yellow regulatory signs (TR201) legally supersede permanent speed limits while roadworks are active."
        ),
        K53Question(
            id = "sign_q_27",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "tw341_lane_closed",
            prompt = "What does this temporary yellow sign warn drivers to prepare for?",
            options = listOf(
                "The right-hand lane is closed ahead; merge safely left",
                "Two-way traffic ends ahead",
                "Overtaking lane opens on the right",
                "Freeway on-ramp joining from left"
            ),
            correctIndex = 0,
            explanation = "TW341 warns that the right lane terminates temporarily; check mirrors/blind spot and merge left early."
        ),
        K53Question(
            id = "sign_q_28",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "tw343_flagman",
            prompt = "What does this temporary warning sign alert you to?",
            options = listOf(
                "A flagman / traffic controller is regulating traffic ahead",
                "Pedestrian school patrol crossing",
                "Cycling race in progress",
                "Toll collector booth ahead"
            ),
            correctIndex = 0,
            explanation = "TW343 warns of a flagman ahead; reduce speed and obey all hand or stop/go signals."
        ),
        K53Question(
            id = "sign_q_29",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "rm1_solid_barrier",
            prompt = "What rule applies to the continuous white barrier line shown in this road marking?",
            options = listOf(
                "No vehicle may cross or straddle the line to overtake",
                "You may cross it if driving faster than 80 km/h",
                "It marks a parking bay boundary",
                "It applies only to heavy vehicles"
            ),
            correctIndex = 0,
            explanation = "RM4.1 (continuous barrier line) prohibits crossing or straddling the line to overtake."
        ),
        K53Question(
            id = "sign_q_30",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "rm4_yellow_edge",
            prompt = "What does a continuous yellow line painted along the left edge of the road indicate?",
            options = listOf(
                "The left shoulder boundary—not a normal driving lane",
                "Reserved bus and taxi lane at all hours",
                "Freeway fast overtaking lane",
                "Permitted all-day kerbside parking"
            ),
            correctIndex = 0,
            explanation = "The solid yellow line marks the left edge of the carriageway; driving left of it is restricted to emergencies or safe daylight yield."
        ),
        K53Question(
            id = "sign_q_31",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "rm7_painted_island",
            prompt = "May you drive across or stop on a hatched painted traffic island (RM7)?",
            options = listOf(
                "No—driving, stopping, or parking on a painted island is strictly prohibited",
                "Yes, when turning right at an intersection",
                "Yes, if no traffic is approaching",
                "Only motorcycles may ride across it"
            ),
            correctIndex = 0,
            explanation = "Painted islands act as physical curbs in law—never drive, stop, or park on them."
        ),
        K53Question(
            id = "sign_q_32",
            section = K53Section.SIGNS,
            applicableCodes = allCodes,
            signId = "sig_flashing_arrow",
            prompt = "What does a flashing green arrow signal next to a red traffic light allow you to do?",
            options = listOf(
                "Turn cautiously in the arrow direction while yielding to pedestrians and cross-traffic",
                "Drive straight through the red light",
                "Proceed without yielding to pedestrians",
                "Stop until the arrow turns solid amber"
            ),
            correctIndex = 0,
            explanation = "A flashing green arrow allows turning in the indicated direction, provided you yield to pedestrians and any conflicting traffic."
        )
    )

    private val controlsQuestions: List<K53Question> = listOf(
        // --- CODE 2: LIGHT MOTOR VEHICLE CONTROLS (10 questions) ---
        K53Question(
            id = "ctrl_c2_01",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "In a manual Code 2 light motor vehicle, which foot operates the clutch pedal?",
            options = listOf(
                "The left foot only",
                "The right foot only",
                "Either foot depending on slope",
                "The clutch is operated by hand"
            ),
            correctIndex = 0,
            explanation = "In a manual car, the left foot operates only the clutch pedal, while the right foot alternates between brake and accelerator."
        ),
        K53Question(
            id = "ctrl_c2_02",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "Which foot controls both the service brake pedal and the accelerator pedal in a Code 2 car?",
            options = listOf(
                "The right foot",
                "The left foot",
                "Left foot for brake, right foot for accelerator",
                "Both feet simultaneously"
            ),
            correctIndex = 0,
            explanation = "The right foot operates both the accelerator and the service (foot) brake pedal so you cannot press both at once."
        ),
        K53Question(
            id = "ctrl_c2_03",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "What is the primary purpose of the clutch pedal in a manual Code 2 vehicle?",
            options = listOf(
                "To disengage the engine from the gearbox when changing gears or stopping",
                "To slow the rear wheels on steep hills",
                "To increase fuel injection during overtaking",
                "To lock the steering column"
            ),
            correctIndex = 0,
            explanation = "Depressing the clutch disconnects engine drive from the transmission so gears can be selected smoothly or the car can stop without stalling."
        ),
        K53Question(
            id = "ctrl_c2_04",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "When pulling away uphill in a manual Code 2 car, which control prevents the vehicle from rolling backward until clutch bite is reached?",
            options = listOf(
                "The parking brake (handbrake)",
                "The hazard light switch",
                "The windscreen wiper stalk",
                "The differential lock"
            ),
            correctIndex = 0,
            explanation = "K53 requires using the handbrake on uphill starts until the clutch reaches friction point (bite) to prevent rolling back."
        ),
        K53Question(
            id = "ctrl_c2_05",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "In the K53 method, where should your hands ideally be positioned on the steering wheel during straight driving?",
            options = listOf(
                "At the ten-to-two or quarter-to-three position",
                "One hand at twelve o'clock",
                "Both hands resting at the bottom six o'clock",
                "Resting on the gear lever between turns"
            ),
            correctIndex = 0,
            explanation = "Holding the steering wheel at ten-to-two or quarter-to-three provides balanced control and allows pull-push steering."
        ),
        K53Question(
            id = "ctrl_c2_06",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "If the red oil pressure warning light illuminates on your dashboard while driving, what must you do?",
            options = listOf(
                "Pull over safely as soon as possible and switch off the engine",
                "Continue driving until the next scheduled service",
                "Rev the engine to build oil pressure",
                "Top up windscreen washer fluid"
            ),
            correctIndex = 0,
            explanation = "A red oil pressure warning light signals dangerous loss of engine lubrication; continuing to drive risks severe engine damage."
        ),
        K53Question(
            id = "ctrl_c2_07",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "Which mirror gives you the most accurate judgment of the true distance of vehicles directly behind your car?",
            options = listOf(
                "The flat interior rear-view mirror",
                "The convex left side mirror",
                "Both exterior mirrors equally",
                "The vanity mirror on the sun visor"
            ),
            correctIndex = 0,
            explanation = "The interior rear-view mirror is flat and shows true distance, whereas exterior mirrors are often convex ('objects are closer than they appear')."
        ),
        K53Question(
            id = "ctrl_c2_08",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "Even after checking all three mirrors before changing lanes in a Code 2 car, why must you still look over your shoulder?",
            options = listOf(
                "To check the blind spot areas not covered by the mirrors",
                "To verify that rear passengers have seatbelts fastened",
                "To inspect rear tyre tread",
                "To check whether brake lights are working"
            ),
            correctIndex = 0,
            explanation = "Mirrors leave lateral blind spots beside the rear quarters; a quick shoulder check (blind spot check) is mandatory in K53."
        ),
        K53Question(
            id = "ctrl_c2_09",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "When should you activate your hazard warning lights on a light motor vehicle?",
            options = listOf(
                "When your vehicle is broken down or creating an unexpected traffic obstruction",
                "Whenever you double-park to run into a shop",
                "While driving through light rain on a freeway",
                "When overtaking slower trucks"
            ),
            correctIndex = 0,
            explanation = "Hazard lights warn approaching drivers of a stationary breakdown or emergency hazard—not illegal parking."
        ),
        K53Question(
            id = "ctrl_c2_10",
            section = K53Section.CONTROLS,
            applicableCodes = code2Only,
            prompt = "What does the red battery/alternator warning light on the instrument panel indicate when the engine is running?",
            options = listOf(
                "The battery is not being charged by the alternator",
                "Headlamps are switched to bright beam",
                "The parking brake is partially released",
                "Fuel reserve is below 10%"
            ),
            correctIndex = 0,
            explanation = "If the battery icon remains lit while driving, the charging system (alternator/belt) has failed and electrical power may run out."
        ),

        // --- CODE 1: MOTORCYCLE CONTROLS (10 questions) ---
        K53Question(
            id = "ctrl_c1_01",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "On a standard Code 1 manual motorcycle, which control operates the front wheel brake?",
            options = listOf(
                "The hand lever on the right handlebar",
                "The hand lever on the left handlebar",
                "The foot pedal by the right foot",
                "The foot lever by the left foot"
            ),
            correctIndex = 0,
            explanation = "On a standard motorcycle, the right hand lever controls the front brake, which provides roughly 70% of stopping power."
        ),
        K53Question(
            id = "ctrl_c1_02",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "Which control on a manual motorcycle operates the clutch?",
            options = listOf(
                "The hand lever on the left handlebar",
                "The hand lever on the right handlebar",
                "The right foot pedal",
                "The twist grip on the left bar"
            ),
            correctIndex = 0,
            explanation = "The left hand lever operates the motorcycle clutch, while the left foot operates the gear shift lever."
        ),
        K53Question(
            id = "ctrl_c1_03",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "How is the rear brake operated on a standard Code 1 motorcycle?",
            options = listOf(
                "By depressing the pedal with your right foot",
                "By squeezing the left handlebar lever",
                "By pushing the gear lever downward",
                "By twisting the right grip forward"
            ),
            correctIndex = 0,
            explanation = "The rear brake pedal sits at the rider's right foot."
        ),
        K53Question(
            id = "ctrl_c1_04",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "Which limb operates the gear shift lever on a standard Code 1 motorcycle?",
            options = listOf(
                "The left foot",
                "The right foot",
                "The left hand",
                "The right hand"
            ),
            correctIndex = 0,
            explanation = "The gear selector lever is positioned by the left foot (typically 1-down, N-half-up, 2-3-4-5-up)."
        ),
        K53Question(
            id = "ctrl_c1_05",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "Where is the throttle (accelerator) located on a motorcycle?",
            options = listOf(
                "The twist grip on the right handlebar",
                "The twist grip on the left handlebar",
                "A pedal next to the rear brake",
                "A thumb trigger near the clutch"
            ),
            correctIndex = 0,
            explanation = "Rolling the right-hand twist grip toward you increases engine speed."
        ),
        K53Question(
            id = "ctrl_c1_06",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "What is the purpose of the red engine cut-off (kill) switch on the right handlebar?",
            options = listOf(
                "To shut off the engine immediately in an emergency without taking hands off the bars",
                "To switch headlamps between bright and dipped",
                "To activate the hazard indicators",
                "To engage neutral gear automatically"
            ),
            correctIndex = 0,
            explanation = "The kill switch lets you cut ignition instantaneously with your right thumb while keeping both hands on the handlebars."
        ),
        K53Question(
            id = "ctrl_c1_07",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "Why should you apply both front and rear brakes progressively on a motorcycle rather than grabbing the front brake abruptly?",
            options = listOf(
                "To prevent front-wheel lockup and maintain stability",
                "Because the rear brake alone stops faster on dry tar",
                "To keep the engine revving higher",
                "To avoid draining the battery"
            ),
            correctIndex = 0,
            explanation = "Progressive braking transfers weight smoothly onto the front tyre without locking the wheel or causing a skid."
        ),
        K53Question(
            id = "ctrl_c1_08",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "Before riding off on a motorcycle, what must you verify about the sidestand?",
            options = listOf(
                "That it is fully retracted upward so it cannot catch the road in a left turn",
                "That it hangs halfway down for balance",
                "That it is locked with a padlock",
                "Only the centre stand needs retracting"
            ),
            correctIndex = 0,
            explanation = "A deployed sidestand can dig into the tarmac on a left lean and throw the rider off balance."
        ),
        K53Question(
            id = "ctrl_c1_09",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "How does a motorcycle rider cancel the turn indicators after completing a turn?",
            options = listOf(
                "Push the left-thumb indicator switch inward (manual cancel)",
                "Turn the handlebars straight—all motorcycles self-cancel",
                "Tap the rear brake pedal",
                "Pull the clutch lever twice"
            ),
            correctIndex = 0,
            explanation = "Most motorcycles do not self-cancel indicators; failing to press the cancel button leaves a misleading signal."
        ),
        K53Question(
            id = "ctrl_c1_10",
            section = K53Section.CONTROLS,
            applicableCodes = code1Only,
            prompt = "When stopping at an intersection on a Code 1 motorcycle, which foot should you place on the ground first in K53 riding?",
            options = listOf(
                "Left foot down while keeping the right foot on the rear brake",
                "Right foot down while releasing both brakes",
                "Both feet dangling before stopping",
                "No foot down—balance upright"
            ),
            correctIndex = 0,
            explanation = "Keeping your right foot on the rear brake while supporting the bike with your left foot prevents rolling on slopes."
        ),

        // --- CODE 3: HEAVY MOTOR VEHICLE CONTROLS (10 questions) ---
        K53Question(
            id = "ctrl_c3_01",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "Before moving a Code 3 heavy vehicle fitted with air brakes, what must you verify on the dashboard gauges?",
            options = listOf(
                "That air reservoir pressure has reached safe operating level and warning buzzers/lights are off",
                "That air pressure reads zero before starting",
                "Only the fuel gauge needs checking",
                "That the trailer hand-control valve is disconnected"
            ),
            correctIndex = 0,
            explanation = "Air brakes rely on compressed air reservoirs; driving before full operating pressure builds causes brake failure."
        ),
        K53Question(
            id = "ctrl_c3_02",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "What is the main purpose of an exhaust brake or retarder on a Code 3 heavy truck or bus?",
            options = listOf(
                "To assist slowing the heavy vehicle on long descents without overheating the wheel service brakes",
                "To lock the trailer wheels when parked",
                "To boost acceleration when overtaking uphill",
                "To drain water from the air tanks"
            ),
            correctIndex = 0,
            explanation = "An exhaust brake or driveline retarder provides auxiliary retardation on steep descents, preventing service brake fade."
        ),
        K53Question(
            id = "ctrl_c3_03",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "When descending a steep mountain pass in a Code 3 heavy vehicle, what happens if you overuse the foot service brakes instead of gearing down + retarder?",
            options = listOf(
                "Brake fade from overheating and loss of air pressure",
                "Increased fuel economy",
                "Automatic engagement of the differential lock",
                "Improved steering responsiveness"
            ),
            correctIndex = 0,
            explanation = "Repeated heavy foot-braking overheats drums/linings (brake fade) and depletes compressed air faster than the compressor refills it."
        ),
        K53Question(
            id = "ctrl_c3_04",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "On a Code 3 articulated truck-tractor and semi-trailer, what does the fifth wheel (turntable) do?",
            options = listOf(
                "Couples the semi-trailer kingpin securely to the truck-tractor while allowing articulation",
                "Serves as the spare wheel mounted behind the cab",
                "Steers the rear axle of the trailer",
                "Measures axle load weight electronically"
            ),
            correctIndex = 0,
            explanation = "The fifth-wheel coupling locks onto the semi-trailer kingpin and pivots during turns."
        ),
        K53Question(
            id = "ctrl_c3_05",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "Why do Code 3 heavy vehicles feature both wide-angle convex mirrors and flat main side mirrors?",
            options = listOf(
                "To eliminate blind spots along the long vehicle sides and monitor trailer wheel tracking during turns",
                "For aesthetic symmetry on wide cabs",
                "Because the interior rear-view mirror shows the cargo box",
                "Only for reversing at loading bays"
            ),
            correctIndex = 0,
            explanation = "Heavy vehicles lack a useful interior rear view; dual flat and wide-angle mirrors track trailer cut-in and lane blind spots."
        ),
        K53Question(
            id = "ctrl_c3_06",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "What happens automatically in a spring-brake heavy vehicle system if air pressure drops dangerously low?",
            options = listOf(
                "Heavy mechanical springs apply the emergency/parking brakes automatically",
                "The vehicle accelerates freely in neutral",
                "Only the front axle brakes remain active",
                "The engine doubles its idle speed"
            ),
            correctIndex = 0,
            explanation = "Air pressure holds spring brakes released; a critical drop in air pressure causes the springs to clamp the brakes on for safety."
        ),
        K53Question(
            id = "ctrl_c3_07",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "What does the range-change / splitter switch on a Code 3 heavy truck gear lever allow the driver to do?",
            options = listOf(
                "Select high/low gear ranges and split gear ratios to match heavy loads and gradients",
                "Engage four-wheel drive at freeway speed",
                "Release the trailer air hoses from inside the cab",
                "Adjust suspension ride height"
            ),
            correctIndex = 0,
            explanation = "Heavy commercial gearboxes use range and splitter switches to provide 8 to 16+ closely spaced ratios for heavy loads."
        ),
        K53Question(
            id = "ctrl_c3_08",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "When coupling a trailer to a Code 3 vehicle, why must you perform a tug test and visually inspect the kingpin jaws?",
            options = listOf(
                "To verify the locking jaws are fully closed around the kingpin before driving",
                "To warm up the rear differential oil",
                "To bleed air out of the fuel line",
                "To calibrate the speedometer"
            ),
            correctIndex = 0,
            explanation = "Visual inspection of the locked fifth-wheel jaws plus a gentle tug test prevents catastrophic trailer separation."
        ),
        K53Question(
            id = "ctrl_c3_09",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "Why should wheel chocks be placed when parking a heavily laden Code 3 truck on a steep gradient?",
            options = listOf(
                "As an extra mechanical safeguard in case parking brakes cool or slip",
                "To prevent tyre flat-spotting overnight",
                "To keep mud flaps off the ground",
                "Only required when tyres are under-inflated"
            ),
            correctIndex = 0,
            explanation = "Wheel chocks provide redundant physical restraint on steep inclines for heavy vehicles."
        ),
        K53Question(
            id = "ctrl_c3_10",
            section = K53Section.CONTROLS,
            applicableCodes = code3Only,
            prompt = "How should a Code 3 driver manage wide turns at urban intersections?",
            options = listOf(
                "Check mirrors for trailer cut-in and take sufficient space safely without mounting kerbs or squeezing cyclists",
                "Cut tightly across the inside kerb to clear the intersection faster",
                "Turn without indicating until halfway through",
                "Drive into oncoming lanes without checking"
            ),
            correctIndex = 0,
            explanation = "Long wheelbases and trailers track inside the front axle path ('off-tracking'); careful mirror monitoring avoids kerb strikes and blind-spot collisions."
        )
    )

    val allQuestions: List<K53Question> = rulesQuestions + signsQuestions + controlsQuestions

    fun generateMockExam(code: VehicleCode): List<K53Question> {
        val rules = rulesQuestions
            .filter { code in it.applicableCodes }
            .shuffled()
            .take(K53Section.RULES.examQuestions)
            .map { shuffleOptions(it) }

        val signs = signsQuestions
            .filter { code in it.applicableCodes }
            .shuffled()
            .take(K53Section.SIGNS.examQuestions)
            .map { shuffleOptions(it) }

        val controls = controlsQuestions
            .filter { code in it.applicableCodes }
            .shuffled()
            .take(K53Section.CONTROLS.examQuestions)
            .map { shuffleOptions(it) }

        return rules + signs + controls
    }

    fun generateQuickQuiz(code: VehicleCode, section: K53Section): List<K53Question> {
        val targetCount = when (section) {
            K53Section.RULES -> 12
            K53Section.SIGNS -> 12
            K53Section.CONTROLS -> 8
        }
        val pool = when (section) {
            K53Section.RULES -> rulesQuestions
            K53Section.SIGNS -> signsQuestions
            K53Section.CONTROLS -> controlsQuestions
        }
        return pool
            .filter { code in it.applicableCodes }
            .shuffled()
            .take(targetCount)
            .map { shuffleOptions(it) }
    }

    private fun shuffleOptions(question: K53Question): K53Question {
        val indexed = question.options.mapIndexed { idx, text -> idx to text }.shuffled()
        val newCorrectIdx = indexed.indexOfFirst { it.first == question.correctIndex }
        return question.copy(
            options = indexed.map { it.second },
            correctIndex = newCorrectIdx
        )
    }
}
