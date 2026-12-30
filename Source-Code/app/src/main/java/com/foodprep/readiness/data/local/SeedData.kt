package com.foodprep.readiness.data.local

import com.foodprep.readiness.domain.model.ChecklistCategory
import com.foodprep.readiness.domain.model.EmergencyRecipe
import com.foodprep.readiness.domain.model.FoodCategory
import com.foodprep.readiness.domain.model.FoodItem
import com.foodprep.readiness.domain.model.FuelRequirement
import com.foodprep.readiness.domain.model.PotabilityStatus
import com.foodprep.readiness.domain.model.ReadinessChecklistItem
import com.foodprep.readiness.domain.model.StorageLocation
import com.foodprep.readiness.domain.model.WaterContainerType
import com.foodprep.readiness.domain.model.WaterReserve
import java.time.LocalDate

object SeedData {

    fun starterFoodItems(today: LocalDate = LocalDate.now()): List<FoodItem> = listOf(
        FoodItem(
            name = "Long-Grain White Rice",
            category = FoodCategory.GRAINS,
            quantity = 4,
            unitLabel = "2 kg bag",
            minStock = 2,
            caloriesPerUnit = 7200,
            servingsPerUnit = 40,
            proteinGramsPerUnit = 140,
            carbsGramsPerUnit = 1600,
            fatGramsPerUnit = 14,
            expirationDate = today.plusMonths(36),
            storageLocation = StorageLocation.BASEMENT,
            noCookReady = false,
            isFavorite = true,
            notes = "Sealed in Mylar with oxygen absorbers."
        ),
        FoodItem(
            name = "Rolled Oats",
            category = FoodCategory.GRAINS,
            quantity = 3,
            unitLabel = "1 kg canister",
            minStock = 2,
            caloriesPerUnit = 3800,
            servingsPerUnit = 25,
            proteinGramsPerUnit = 130,
            carbsGramsPerUnit = 660,
            fatGramsPerUnit = 65,
            expirationDate = today.plusDays(24),
            storageLocation = StorageLocation.MAIN_PANTRY,
            noCookReady = true,
            notes = "Works for cold-soak overnight oats without stove."
        ),
        FoodItem(
            name = "Canned Black Beans",
            category = FoodCategory.CANNED,
            quantity = 12,
            unitLabel = "425 g can",
            minStock = 6,
            caloriesPerUnit = 380,
            servingsPerUnit = 3,
            proteinGramsPerUnit = 24,
            carbsGramsPerUnit = 68,
            fatGramsPerUnit = 2,
            expirationDate = today.plusMonths(18),
            storageLocation = StorageLocation.MAIN_PANTRY,
            noCookReady = true,
            isFavorite = true,
            notes = "Pull-tab lids. Eat straight or mix with rice."
        ),
        FoodItem(
            name = "Canned Tuna in Olive Oil",
            category = FoodCategory.PROTEIN,
            quantity = 10,
            unitLabel = "140 g can",
            minStock = 6,
            caloriesPerUnit = 260,
            servingsPerUnit = 2,
            proteinGramsPerUnit = 32,
            carbsGramsPerUnit = 0,
            fatGramsPerUnit = 15,
            expirationDate = today.plusDays(5),
            storageLocation = StorageLocation.MAIN_PANTRY,
            noCookReady = true,
            notes = "Rotate this week into weekday lunches."
        ),
        FoodItem(
            name = "Creamy Peanut Butter",
            category = FoodCategory.FATS_OILS,
            quantity = 4,
            unitLabel = "500 g jar",
            minStock = 2,
            caloriesPerUnit = 2950,
            servingsPerUnit = 16,
            proteinGramsPerUnit = 125,
            carbsGramsPerUnit = 100,
            fatGramsPerUnit = 250,
            expirationDate = today.plusMonths(9),
            storageLocation = StorageLocation.COOL_SHELF,
            noCookReady = true,
            isFavorite = true,
            notes = "High calorie density, zero preparation needed."
        ),
        FoodItem(
            name = "Freeze-Dried Vegetable Chili",
            category = FoodCategory.FREEZE_DRIED,
            quantity = 6,
            unitLabel = "pouch",
            minStock = 4,
            caloriesPerUnit = 640,
            servingsPerUnit = 2,
            proteinGramsPerUnit = 30,
            carbsGramsPerUnit = 98,
            fatGramsPerUnit = 14,
            expirationDate = today.plusYears(10),
            storageLocation = StorageLocation.GO_BAG,
            noCookReady = false,
            isFavorite = true,
            notes = "Just add boiling water; resealable pouch."
        ),
        FoodItem(
            name = "Red Lentils (Dry)",
            category = FoodCategory.PROTEIN,
            quantity = 3,
            unitLabel = "1 kg bag",
            minStock = 2,
            caloriesPerUnit = 3520,
            servingsPerUnit = 20,
            proteinGramsPerUnit = 240,
            carbsGramsPerUnit = 630,
            fatGramsPerUnit = 11,
            expirationDate = today.plusMonths(20),
            storageLocation = StorageLocation.BASEMENT,
            noCookReady = false,
            notes = "Cooks quickly in 15 min, saves fuel."
        ),
        FoodItem(
            name = "Whole Milk Powder",
            category = FoodCategory.DAIRY,
            quantity = 2,
            unitLabel = "800 g tin",
            minStock = 2,
            caloriesPerUnit = 3960,
            servingsPerUnit = 24,
            proteinGramsPerUnit = 210,
            carbsGramsPerUnit = 304,
            fatGramsPerUnit = 216,
            expirationDate = today.plusDays(18),
            storageLocation = StorageLocation.COOL_SHELF,
            noCookReady = true,
            notes = "Keep tightly sealed; great with rolled oats."
        ),
        FoodItem(
            name = "Extra Virgin Olive Oil",
            category = FoodCategory.FATS_OILS,
            quantity = 2,
            unitLabel = "1 L bottle",
            minStock = 1,
            caloriesPerUnit = 8100,
            servingsPerUnit = 65,
            proteinGramsPerUnit = 0,
            carbsGramsPerUnit = 0,
            fatGramsPerUnit = 910,
            expirationDate = today.minusDays(4),
            storageLocation = StorageLocation.MAIN_PANTRY,
            noCookReady = true,
            notes = "Check smell before using; replace soon."
        ),
        FoodItem(
            name = "Canned Mixed Vegetables",
            category = FoodCategory.PRODUCE,
            quantity = 8,
            unitLabel = "400 g can",
            minStock = 4,
            caloriesPerUnit = 160,
            servingsPerUnit = 3,
            proteinGramsPerUnit = 8,
            carbsGramsPerUnit = 30,
            fatGramsPerUnit = 1,
            expirationDate = today.plusMonths(14),
            storageLocation = StorageLocation.MAIN_PANTRY,
            noCookReady = true,
            notes = "Liquid inside cans can also hydrate meals."
        ),
        FoodItem(
            name = "Energy & Protein Bars",
            category = FoodCategory.SNACKS,
            quantity = 2,
            unitLabel = "12-bar box",
            minStock = 2,
            caloriesPerUnit = 2880,
            servingsPerUnit = 12,
            proteinGramsPerUnit = 180,
            carbsGramsPerUnit = 300,
            fatGramsPerUnit = 108,
            expirationDate = today.plusMonths(6),
            storageLocation = StorageLocation.CAR_KIT,
            noCookReady = true,
            notes = "Packed for rapid evacuation or power cuts."
        ),
        FoodItem(
            name = "Whole Wheat Crackers",
            category = FoodCategory.GRAINS,
            quantity = 3,
            unitLabel = "400 g box",
            minStock = 2,
            caloriesPerUnit = 1840,
            servingsPerUnit = 14,
            proteinGramsPerUnit = 40,
            carbsGramsPerUnit = 280,
            fatGramsPerUnit = 62,
            expirationDate = today.plusMonths(5),
            storageLocation = StorageLocation.GO_BAG,
            noCookReady = true,
            notes = "Pairs with peanut butter or canned tuna."
        ),
        FoodItem(
            name = "Iodized Sea Salt & Spices",
            category = FoodCategory.ESSENTIALS,
            quantity = 1,
            unitLabel = "kit",
            minStock = 1,
            caloriesPerUnit = 120,
            servingsPerUnit = 120,
            proteinGramsPerUnit = 0,
            carbsGramsPerUnit = 0,
            fatGramsPerUnit = 0,
            expirationDate = today.plusYears(5),
            storageLocation = StorageLocation.MAIN_PANTRY,
            noCookReady = true,
            notes = "Salt, black pepper, garlic powder, chili flakes."
        ),
        FoodItem(
            name = "Raw Honey",
            category = FoodCategory.SNACKS,
            quantity = 1,
            unitLabel = "500 g jar",
            minStock = 1,
            caloriesPerUnit = 1520,
            servingsPerUnit = 24,
            proteinGramsPerUnit = 2,
            carbsGramsPerUnit = 412,
            fatGramsPerUnit = 0,
            expirationDate = today.plusYears(10),
            storageLocation = StorageLocation.COOL_SHELF,
            noCookReady = true,
            notes = "Indefinite shelf life when kept sealed and dry."
        )
    )

    fun starterWaterReserves(today: LocalDate = LocalDate.now()): List<WaterReserve> = listOf(
        WaterReserve(
            label = "Basement Blue Jug #1",
            containerType = WaterContainerType.JUG_5_GAL,
            liters = 20.0,
            potability = PotabilityStatus.POTABLE,
            storageLocation = StorageLocation.BASEMENT,
            lastTreatedDate = today.minusDays(45),
            treatmentCycleDays = 180,
            notes = "BPA-free food-grade jerry can."
        ),
        WaterReserve(
            label = "Basement Blue Jug #2",
            containerType = WaterContainerType.JUG_5_GAL,
            liters = 20.0,
            potability = PotabilityStatus.POTABLE,
            storageLocation = StorageLocation.BASEMENT,
            lastTreatedDate = today.minusDays(192),
            treatmentCycleDays = 180,
            notes = "Rotate & re-treat with Aquamira drops."
        ),
        WaterReserve(
            label = "Bottled Spring Water Cases (×3)",
            containerType = WaterContainerType.BOTTLED_CASE,
            liters = 36.0,
            potability = PotabilityStatus.POTABLE,
            storageLocation = StorageLocation.COOL_SHELF,
            lastTreatedDate = today.minusDays(30),
            treatmentCycleDays = 365,
            notes = "Sealed 500 ml bottles for fast distribution."
        ),
        WaterReserve(
            label = "Collapsible Utility Tank",
            containerType = WaterContainerType.COLLAPSIBLE,
            liters = 40.0,
            potability = PotabilityStatus.NEEDS_TREATMENT,
            storageLocation = StorageLocation.BASEMENT,
            lastTreatedDate = today.minusDays(60),
            treatmentCycleDays = 120,
            notes = "Boil or filter before drinking."
        ),
        WaterReserve(
            label = "Vehicle Emergency Pouches",
            containerType = WaterContainerType.EMERGENCY_POUCH,
            liters = 6.0,
            potability = PotabilityStatus.POTABLE,
            storageLocation = StorageLocation.CAR_KIT,
            lastTreatedDate = today.minusDays(20),
            treatmentCycleDays = 365,
            notes = "Foil pouches resistant to temperature swings."
        )
    )

    fun starterChecklistItems(): List<ReadinessChecklistItem> = listOf(
        // Power & Cooking
        ReadinessChecklistItem(
            category = ChecklistCategory.POWER_COOKING,
            title = "Manual can opener (plus backup)",
            detail = "Essential when electric openers cannot run.",
            isChecked = true
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.POWER_COOKING,
            title = "Portable camp stove & 4 fuel canisters",
            detail = "Use outdoors or with proper ventilation only.",
            isChecked = true
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.POWER_COOKING,
            title = "Waterproof matches & butane lighters",
            detail = "Store inside a sealed zip bag.",
            isChecked = false
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.POWER_COOKING,
            title = "Power bank (20,000 mAh) kept charged",
            detail = "Top up every 90 days.",
            isChecked = true
        ),
        // Water Purification
        ReadinessChecklistItem(
            category = ChecklistCategory.WATER_PURIFICATION,
            title = "Gravity or squeeze water filter",
            detail = "Rated to 0.1 micron for bacteria & protozoa.",
            isChecked = true
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.WATER_PURIFICATION,
            title = "Water purification tablets (50+ count)",
            detail = "Backup chemical treatment for boil advisories.",
            isChecked = false
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.WATER_PURIFICATION,
            title = "Food-grade siphon pump & hose",
            detail = "Useful for 55-gallon drums or jugs.",
            isChecked = false
        ),
        // Food Safety & Storage
        ReadinessChecklistItem(
            category = ChecklistCategory.FOOD_SAFETY,
            title = "FIFO shelf labels & permanent marker",
            detail = "Always move oldest items to the front.",
            isChecked = true
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.FOOD_SAFETY,
            title = "Fridge & freezer thermometer",
            detail = "Discard perishables above 4°C (40°F) after 4 hrs.",
            isChecked = false
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.FOOD_SAFETY,
            title = "Mylar bags & oxygen absorbers",
            detail = "Extends dry grain storage past 10 years.",
            isChecked = true
        ),
        // First Aid & Hygiene
        ReadinessChecklistItem(
            category = ChecklistCategory.FIRST_AID,
            title = "Oral rehydration salts / electrolytes",
            detail = "Critical during heat waves or stomach illness.",
            isChecked = true
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.FIRST_AID,
            title = "Biodegradable soap & sanitizing wipes",
            detail = "Maintain safe food handling without running water.",
            isChecked = true
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.FIRST_AID,
            title = "Heavy-duty trash bags & zip seals",
            detail = "Waste containment and dry food protection.",
            isChecked = false
        ),
        // Go-Bag
        ReadinessChecklistItem(
            category = ChecklistCategory.GO_BAG,
            title = "3-day no-cook food rations packed",
            detail = "Bars, nut butter, tuna pouches, dried fruit.",
            isChecked = true
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.GO_BAG,
            title = "Stainless steel bottle & nested cup",
            detail = "Can boil water directly over heat if needed.",
            isChecked = false
        ),
        ReadinessChecklistItem(
            category = ChecklistCategory.GO_BAG,
            title = "Printed emergency contact & allergy card",
            detail = "Include dietary restrictions for every member.",
            isChecked = false
        )
    )

    val emergencyRecipes: List<EmergencyRecipe> = listOf(
        EmergencyRecipe(
            id = "overnight-powerout-oats",
            name = "No-Cook Power-Out Oats",
            summary = "Creamy, energy-dense breakfast prepared using cold soak with zero stove fuel.",
            fuel = FuelRequirement.COLD_SOAK,
            prepMinutes = 5,
            servings = 2,
            caloriesPerServing = 490,
            waterLitersNeeded = 0.4,
            requiredKeywords = listOf("oats", "milk", "honey", "peanut"),
            ingredients = listOf(
                "1 cup rolled oats",
                "3 tbsp whole milk powder + 300 ml potable water",
                "2 tbsp peanut butter",
                "1 tbsp raw honey"
            ),
            steps = listOf(
                "Whisk whole milk powder into clean potable water until smooth.",
                "Stir in rolled oats and raw honey inside a lidded jar or mug.",
                "Let soak covered for 30–60 minutes (or overnight).",
                "Top with peanut butter and serve immediately."
            )
        ),
        EmergencyRecipe(
            id = "black-bean-tuna-bowl",
            name = "No-Cook Protein Power Bowl",
            summary = "High-protein blackout lunch straight from pull-tab pantry cans.",
            fuel = FuelRequirement.NO_COOK,
            prepMinutes = 5,
            servings = 2,
            caloriesPerServing = 440,
            waterLitersNeeded = 0.0,
            requiredKeywords = listOf("black beans", "tuna", "olive oil", "salt"),
            ingredients = listOf(
                "1 can black beans (drained, save liquid for broth if needed)",
                "1 can tuna in olive oil",
                "1 tbsp olive oil",
                "Pinch of salt, pepper, or chili flakes"
            ),
            steps = listOf(
                "Open pull-tab cans safely using a manual opener if needed.",
                "Drain black beans and flake tuna on top with its oil.",
                "Season with salt and spices, mix thoroughly, and serve with crackers."
            )
        ),
        EmergencyRecipe(
            id = "cracker-energy-platters",
            name = "Evacuation Energy Stacks",
            summary = "Fast, morale-boosting no-cook meal built for go-bags or vehicle kits.",
            fuel = FuelRequirement.NO_COOK,
            prepMinutes = 3,
            servings = 2,
            caloriesPerServing = 410,
            waterLitersNeeded = 0.0,
            requiredKeywords = listOf("crackers", "peanut", "honey"),
            ingredients = listOf(
                "12 whole wheat crackers",
                "3 tbsp creamy peanut butter",
                "1 tbsp raw honey"
            ),
            steps = listOf(
                "Spread peanut butter evenly across whole wheat crackers.",
                "Drizzle with raw honey for quick glucose + sustained fat energy.",
                "Pack flat in a zip bag for travel or eat immediately."
            )
        ),
        EmergencyRecipe(
            id = "single-burner-rice-beans",
            name = "One-Pot Camp Stove Rice & Beans",
            summary = "Complete amino-acid staple dinner engineered to minimize camp stove fuel.",
            fuel = FuelRequirement.SINGLE_BURNER,
            prepMinutes = 25,
            servings = 4,
            caloriesPerServing = 520,
            waterLitersNeeded = 0.9,
            requiredKeywords = listOf("rice", "black beans", "vegetables", "salt"),
            ingredients = listOf(
                "1.5 cups long-grain white rice",
                "1 can black beans",
                "1 can mixed vegetables (include liquid)",
                "1 tsp iodized salt & spices"
            ),
            steps = listOf(
                "Combine rice, vegetable liquid, and enough water to reach ~900 ml total.",
                "Bring to a gentle boil, lower flame, cover tightly, and simmer 15 minutes.",
                "Fold in drained black beans, mixed vegetables, and spices; turn off burner.",
                "Let steam covered for 5 minutes to finish cooking with residual heat."
            )
        ),
        EmergencyRecipe(
            id = "quick-red-lentil-dal",
            name = "15-Minute Red Lentil Stew",
            summary = "Warm, comforting protein stew with rapid cook time to preserve propane.",
            fuel = FuelRequirement.SINGLE_BURNER,
            prepMinutes = 18,
            servings = 4,
            caloriesPerServing = 390,
            waterLitersNeeded = 1.1,
            requiredKeywords = listOf("lentils", "vegetables", "olive oil", "salt"),
            ingredients = listOf(
                "1.5 cups dry red lentils",
                "1 can mixed vegetables",
                "2 tbsp olive oil",
                "1 tsp salt, garlic powder & chili flakes"
            ),
            steps = listOf(
                "Rinse red lentils briefly if water permits, or sort by hand.",
                "Boil 1.1 L water with lentils, salt, and spices for 12–15 minutes.",
                "Stir in canned mixed vegetables and olive oil for extra calories.",
                "Serve warm over rice or scoop with crackers."
            )
        ),
        EmergencyRecipe(
            id = "boil-only-chili-bowl",
            name = "Hot Pouch Freeze-Dried Chili",
            summary = "Zero-cleanup boil-only emergency meal ideal during freezing outages.",
            fuel = FuelRequirement.BOIL_ONLY,
            prepMinutes = 10,
            servings = 2,
            caloriesPerServing = 380,
            waterLitersNeeded = 0.5,
            requiredKeywords = listOf("freeze-dried", "crackers"),
            ingredients = listOf(
                "1 pouch freeze-dried vegetable chili",
                "450–500 ml boiling potable water",
                "Crushed whole wheat crackers for crunch"
            ),
            steps = listOf(
                "Remove and discard the oxygen absorber packet from the pouch.",
                "Pour boiling water directly into the pouch and stir thoroughly.",
                "Seal zipper tightly and wait 9–10 minutes (wrap in a towel to retain heat).",
                "Top with crushed crackers and eat straight from the pouch."
            )
        )
    )

    val preparationGuides: List<com.foodprep.readiness.domain.model.PreparationGuide> = listOf(
        com.foodprep.readiness.domain.model.PreparationGuide(
            id = "fifo-rotation",
            title = "FIFO Pantry Rotation",
            subtitle = "Zero-waste shelf system for emergency food",
            readTimeMinutes = 3,
            categoryTag = "Storage",
            steps = listOf(
                "Place newest purchases behind existing cans and bags so oldest dates always sit in front.",
                "Write purchase month and expiry year in large bold ink on lids and pouches.",
                "Inspect your Expiry Alerts list once a month and cook items inside your warning window.",
                "Restock every rotated item immediately during your next grocery trip."
            ),
            keyTip = "Aim to eat 10% of your emergency pantry every month as part of normal meals so nothing goes stale.",
            targetRoute = "pantry",
            actionLabel = "Open Pantry"
        ),
        com.foodprep.readiness.domain.model.PreparationGuide(
            id = "water-purification",
            title = "Safe Water Purification",
            subtitle = "Boil, filter & chemical treatment ratios",
            readTimeMinutes = 4,
            categoryTag = "Hydration",
            steps = listOf(
                "If water is cloudy, pre-filter it through a clean cloth or coffee filter first.",
                "Bring clear water to a full rolling boil for 1 minute (3 minutes above 2,000 m).",
                "For chemical backup, follow purification tablet instructions and wait 30 minutes.",
                "Store potable water in food-grade BPA-free containers and rotate tap water every 6 months."
            ),
            keyTip = "Keep at least 3.8 L (1 gallon) per person per day for drinking and basic sanitation.",
            targetRoute = "water",
            actionLabel = "Manage Water"
        ),
        com.foodprep.readiness.domain.model.PreparationGuide(
            id = "power-out-safety",
            title = "Power-Outage Food Safety",
            subtitle = "Fridge, freezer & no-cook sequencing",
            readTimeMinutes = 3,
            categoryTag = "Safety",
            steps = listOf(
                "Keep refrigerator and freezer doors closed: a fridge holds cold ~4 hours; a full freezer ~48 hours.",
                "Eat fresh perishables first, then pantry cans and no-cook pouches to save stove fuel.",
                "Discard meat, dairy, and leftovers kept above 4°C (40°F) for more than 2 hours.",
                "Always operate camp stoves outdoors or near strong cross-ventilation to prevent CO buildup."
            ),
            keyTip = "Freeze a few plastic water bottles now—they keep freezers cold longer and melt into drinking water.",
            targetRoute = "plans",
            actionLabel = "View No-Cook Meals"
        ),
        com.foodprep.readiness.domain.model.PreparationGuide(
            id = "go-bag-72h",
            title = "72-Hour Go-Bag Essentials",
            subtitle = "Pack lightweight calories for fast evacuation",
            readTimeMinutes = 5,
            categoryTag = "Evacuation",
            steps = listOf(
                "Select dense no-cook rations (nut butter, protein bars, crackers, tuna pouches).",
                "Target 2,000+ kcal per adult per day with low-sodium options to reduce thirst.",
                "Add a manual can opener, utensils, nested steel cup, and electrolyte packets.",
                "Include printed allergy notes, emergency contacts, and review every 6 months."
            ),
            keyTip = "Pack two small bags instead of one heavy pack so every household member can carry essentials comfortably.",
            targetRoute = "checklist",
            actionLabel = "Open Kit Checklist"
        )
    )
}
