package com.spotapp.personal

// The built-in asanas (yoga poses), stretches and Pilates moves. One per line: name | group | Sanskrit name (optional).
// Your own asanas are added in Settings and sit in the same A to Z list. Keep this list the same on both phones.
private val RAW = """
Mountain pose|Standing|Tadasana
Chair pose|Standing|Utkatasana
Standing forward fold|Forward folds|Uttanasana
Half forward fold|Standing|Ardha Uttanasana
Warrior I|Standing|Virabhadrasana I
Warrior II|Standing|Virabhadrasana II
Warrior III|Balance|Virabhadrasana III
Reverse warrior|Standing|Viparita Virabhadrasana
Humble warrior|Standing|Baddha Virabhadrasana
Triangle|Standing|Trikonasana
Revolved triangle|Twists|Parivrtta Trikonasana
Extended side angle|Standing|Utthita Parsvakonasana
Revolved side angle|Twists|Parivrtta Parsvakonasana
Wide-legged forward fold|Forward folds|Prasarita Padottanasana
Pyramid|Forward folds|Parsvottanasana
Goddess|Standing|Utkata Konasana
Crescent lunge|Standing|Anjaneyasana
Low lunge|Hip openers|Anjaneyasana
High lunge|Standing|Ashta Chandrasana
Lizard|Hip openers|Utthan Pristhasana
Half moon|Balance|Ardha Chandrasana
Revolved half moon|Balance|Parivrtta Ardha Chandrasana
Standing split|Balance|Urdhva Prasarita Eka Padasana
Garland squat|Hip openers|Malasana
Gate|Standing|Parighasana
Side lunge|Hip openers|Skandasana
Horse stance|Standing|Vatayanasana
Five-pointed star|Standing|Utthita Tadasana
Chair twist|Twists|Parivrtta Utkatasana
Upward salute|Standing|Urdhva Hastasana
Standing side bend|Standing|Parsva Urdhva Hastasana
Standing backbend|Backbends|Anuvittasana
Rag doll|Forward folds|
Tree|Balance|Vrksasana
Eagle|Balance|Garudasana
Dancer|Balance|Natarajasana
Standing hand-to-big-toe|Balance|Utthita Hasta Padangusthasana
Standing knee to chest|Balance|
Flamingo|Balance|
Half lord of the fishes|Twists|Ardha Matsyendrasana
Boat|Core|Navasana
Half boat|Core|Ardha Navasana
Plank|Core|Phalakasana
Forearm plank|Core|Makara Adho Mukha Svanasana
Side plank|Core|Vasisthasana
Side plank on forearm|Core|
Four-limbed staff|Core|Chaturanga Dandasana
Low plank|Core|
Reverse plank|Core|Purvottanasana
Reverse tabletop|Core|Ardha Purvottanasana
Tabletop|Core|Bharmanasana
Cat|Backbends|Marjaryasana
Cow|Backbends|Bitilasana
Cat-cow|Backbends|Marjaryasana-Bitilasana
Thread the needle|Twists|Parsva Balasana
Child's pose|Breath and rest|Balasana
Extended child's pose|Breath and rest|
Wide-knee child's pose|Breath and rest|
Downward-facing dog|Inversions|Adho Mukha Svanasana
Three-legged dog|Inversions|Eka Pada Adho Mukha Svanasana
Upward-facing dog|Backbends|Urdhva Mukha Svanasana
Dolphin|Inversions|Ardha Pincha Mayurasana
Dolphin plank|Core|
Cobra|Backbends|Bhujangasana
Baby cobra|Backbends|
Sphinx|Backbends|Salamba Bhujangasana
Locust|Backbends|Salabhasana
Half locust|Backbends|
Bow|Backbends|Dhanurasana
Camel|Backbends|Ustrasana
Bridge|Backbends|Setu Bandha Sarvangasana
Supported bridge|Backbends|
One-legged bridge|Backbends|
Wheel|Backbends|Urdhva Dhanurasana
Fish|Backbends|Matsyasana
Supported fish|Backbends|
Bound angle|Hip openers|Baddha Konasana
Reclining bound angle|Hip openers|Supta Baddha Konasana
Pigeon|Hip openers|Eka Pada Rajakapotasana
Sleeping pigeon|Hip openers|
Reclining pigeon|Hip openers|Supta Kapotasana
Figure four|Hip openers|
Cow face|Hip openers|Gomukhasana
Fire log|Hip openers|Agnistambhasana
Happy baby|Hip openers|Ananda Balasana
Frog|Hip openers|Mandukasana
Butterfly|Hip openers|Baddha Konasana
Straddle|Hip openers|Upavistha Konasana
Seated wide-angle forward fold|Forward folds|Upavistha Konasana
Easy seat|Seated|Sukhasana
Hero|Seated|Virasana
Reclining hero|Seated|Supta Virasana
Thunderbolt|Seated|Vajrasana
Lotus|Seated|Padmasana
Half lotus|Seated|Ardha Padmasana
Staff|Seated|Dandasana
Seated forward fold|Forward folds|Paschimottanasana
Head-to-knee forward fold|Forward folds|Janu Sirsasana
Revolved head-to-knee|Twists|Parivrtta Janu Sirsasana
Seated twist|Twists|Ardha Matsyendrasana
Simple seated twist|Twists|Parivrtta Sukhasana
Seated side bend|Seated|Parsva Sukhasana
Cow face arms|Seated|Gomukhasana arms
Eagle arms|Seated|Garudasana arms
Neck rolls|Stretches|
Shoulder rolls|Stretches|
Wrist circles|Stretches|
Cross-body shoulder stretch|Stretches|
Overhead triceps stretch|Stretches|
Chest opener|Stretches|
Doorway chest stretch|Stretches|
Hamstring stretch|Stretches|
Standing hamstring stretch|Stretches|
Seated hamstring stretch|Stretches|
Quad stretch|Stretches|
Standing quad stretch|Stretches|
Kneeling hip flexor stretch|Stretches|
Calf stretch|Stretches|
Wall calf stretch|Stretches|
Ankle circles|Stretches|
IT band stretch|Stretches|
Piriformis stretch|Stretches|
Glute stretch|Stretches|
Adductor stretch|Stretches|
Side-lying quad stretch|Stretches|
Lat stretch|Stretches|
Lower back stretch|Stretches|
Knees to chest|Stretches|Apanasana
Supine twist|Twists|Supta Matsyendrasana
Reclining big-toe|Stretches|Supta Padangusthasana
Reclining big-toe, side|Stretches|
Reclining hand-to-foot|Stretches|
Legs up the wall|Inversions|Viparita Karani
Plow|Inversions|Halasana
Shoulderstand|Inversions|Salamba Sarvangasana
Supported shoulderstand|Inversions|
Headstand|Inversions|Sirsasana
Forearm stand|Inversions|Pincha Mayurasana
Handstand|Inversions|Adho Mukha Vrksasana
Crow|Arm balances|Bakasana
Side crow|Arm balances|Parsva Bakasana
Crane|Arm balances|Bakasana
Eight-angle|Arm balances|Astavakrasana
Firefly|Arm balances|Tittibhasana
Flying pigeon|Arm balances|Eka Pada Galavasana
Peacock|Arm balances|Mayurasana
Scale|Arm balances|Tolasana
Corpse|Breath and rest|Savasana
Supported corpse|Breath and rest|
Constructive rest|Breath and rest|
Alternate nostril breathing|Breath and rest|Nadi Shodhana
Breath of fire|Breath and rest|Kapalabhati
Victorious breath|Breath and rest|Ujjayi
Box breathing|Breath and rest|
Belly breathing|Breath and rest|
Seated meditation|Breath and rest|
Body scan|Breath and rest|
Sun salutation A|Flows|Surya Namaskar A
Sun salutation B|Flows|Surya Namaskar B
Moon salutation|Flows|Chandra Namaskar
Salute to the sun (basic)|Flows|
Vinyasa|Flows|
The hundred|Pilates|
Roll up|Pilates|
Roll over|Pilates|
Single-leg circles|Pilates|
Rolling like a ball|Pilates|
Single-leg stretch|Pilates|
Double-leg stretch|Pilates|
Scissors|Pilates|
Criss-cross|Pilates|
Spine stretch forward|Pilates|
Open-leg rocker|Pilates|
Corkscrew|Pilates|
Saw|Pilates|
Swan|Pilates|
Single-leg kick|Pilates|
Double-leg kick|Pilates|
Neck pull|Pilates|
Shoulder bridge|Pilates|
Spine twist|Pilates|
Jackknife|Pilates|
Side kick series|Pilates|
Teaser|Pilates|
Hip circles|Pilates|
Swimming|Pilates|
Leg pull front|Pilates|
Leg pull back|Pilates|
Kneeling side kick|Pilates|
Side bend|Pilates|
Boomerang|Pilates|
Seal|Pilates|
Crab|Pilates|
Rocking|Pilates|
Control balance|Pilates|
Push-up|Pilates|
Pelvic curl|Pilates|
Clamshell|Pilates|
Dead bug|Core|
Bird dog|Core|
Hollow hold|Core|
Mountain climber|Core|
Airplane|Balance|Dekasana
Bird of paradise|Balance|Svarga Dvijasana
Revolved hand-to-big-toe|Balance|Parivrtta Hasta Padangusthasana
Standing figure four|Balance|
Sugarcane|Balance|Ardha Chandra Chapasana
Tiptoe|Balance|Prapadasana
Big toe pose|Forward folds|Padangusthasana
Caterpillar|Forward folds|
Gorilla|Forward folds|Padahastasana
Tortoise|Forward folds|Kurmasana
Dragon|Hip openers|
Front splits|Hip openers|Hanumanasana
Mermaid|Hip openers|
Middle splits|Hip openers|Samakonasana
Shoelace|Hip openers|
Compass|Seated|Parivrtta Surya Yantrasana
Heron|Seated|Krounchasana
Marichi's pose|Seated|Marichyasana
King pigeon|Backbends|Kapotasana
One-legged wheel|Backbends|Eka Pada Urdhva Dhanurasana
Puppy|Backbends|Uttana Shishosana
Wild thing|Backbends|Camatkarasana
Noose|Twists|Pasasana
Twisted lizard|Twists|
Twisted low lunge|Twists|
Twisted puppy|Twists|
Rabbit|Inversions|Sasangasana
Scorpion|Inversions|Vrschikasana
Tripod headstand|Inversions|Sirsasana II
Baby crow|Arm balances|
Flying splits|Arm balances|Eka Pada Koundinyasana
Grasshopper|Arm balances|
Shoulder-pressing pose|Arm balances|Bhujapidasana
Knees-chest-chin|Core|Ashtanga Namaskara
Banana|Stretches|
Toe squat|Stretches|
Supported child's pose|Breath and rest|
"""

data class AsanaDef(val name: String, val group: String, val sanskrit: String)

val ASANA_GROUPS = listOf(
    "Standing", "Balance", "Seated", "Forward folds", "Hip openers", "Backbends", "Twists", "Inversions", "Arm balances", "Core", "Stretches", "Pilates", "Flows", "Breath and rest", "Mine",
)

val BUILT_IN_ASANAS: List<AsanaDef> = RAW.lines().map { it.trim() }.filter { it.isNotEmpty() }.map { line ->
    val p = line.split("|")
    AsanaDef(p.getOrElse(0) { "" }.trim(), p.getOrElse(1) { "" }.trim(), p.getOrElse(2) { "" }.trim())
}
