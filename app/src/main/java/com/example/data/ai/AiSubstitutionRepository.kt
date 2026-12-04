package com.example.data.ai

import com.example.model.AppLanguage
import com.example.model.SubstitutionOption
import com.example.model.SubstitutionResult
import kotlinx.coroutines.delay

/**
 * Single AI abstraction interface for ingredient substitutions.
 * Backed by PlaceholderAiSubstitutionRepository when Firebase AI Logic is not enabled.
 */
interface AiSubstitutionRepository {
    suspend fun suggestSubstitutions(
        ingredientName: String,
        recipeTitle: String,
        language: AppLanguage
    ): SubstitutionResult
}

class PlaceholderAiSubstitutionRepository : AiSubstitutionRepository {

    override suspend fun suggestSubstitutions(
        ingredientName: String,
        recipeTitle: String,
        language: AppLanguage
    ): SubstitutionResult {
        delay(280)
        val normalized = ingredientName.trim().lowercase()
        val entry = findMatchingEntry(normalized)
        return when (language) {
            AppLanguage.ENGLISH -> SubstitutionResult(
                ingredient = ingredientName,
                options = entry.optionsEn,
                chefTip = entry.tipEn,
                isSamplePlaceholder = true
            )
            AppLanguage.HINDI -> SubstitutionResult(
                ingredient = ingredientName,
                options = entry.optionsHi,
                chefTip = entry.tipHi,
                isSamplePlaceholder = true
            )
            AppLanguage.TELUGU -> SubstitutionResult(
                ingredient = ingredientName,
                options = entry.optionsTe,
                chefTip = entry.tipTe,
                isSamplePlaceholder = true
            )
        }
    }

    private data class LocalizedSubEntry(
        val keywords: List<String>,
        val optionsEn: List<SubstitutionOption>,
        val optionsHi: List<SubstitutionOption>,
        val optionsTe: List<SubstitutionOption>,
        val tipEn: String,
        val tipHi: String,
        val tipTe: String
    )

    private fun findMatchingEntry(normalized: String): LocalizedSubEntry {
        return catalog.firstOrNull { entry ->
            entry.keywords.any { kw -> normalized.contains(kw) }
        } ?: defaultEntry(normalized)
    }

    private fun defaultEntry(ingredient: String) = LocalizedSubEntry(
        keywords = emptyList(),
        optionsEn = listOf(
            SubstitutionOption(
                substituteName = "Roasted Cumin + Coriander Spice Base",
                ratio = "1 : 1 by volume",
                flavorNote = "Sample suggestion: balances aroma in traditional curries and dals."
            ),
            SubstitutionOption(
                substituteName = "Fresh Ginger-Garlic & Lemon Finish",
                ratio = "3/4 tsp per 1 tsp",
                flavorNote = "Sample suggestion: lifts brightness if '$ingredient' is unavailable."
            )
        ),
        optionsHi = listOf(
            SubstitutionOption(
                substituteName = "भुना जीरा और धनिया मसाला आधार",
                ratio = "1 : 1 समान मात्रा",
                flavorNote = "नमूना सुझाव: पारंपरिक करी और दाल में सुगंध संतुलित करता है।"
            ),
            SubstitutionOption(
                substituteName = "ताज़ा अदरक-लहसुन और नींबू का रस",
                ratio = "1 चम्मच की जगह 3/4 चम्मच",
                flavorNote = "नमूना सुझाव: सामग्री न होने पर स्वाद को निखारता है।"
            )
        ),
        optionsTe = listOf(
            SubstitutionOption(
                substituteName = "వేయించిన జీలకర్ర మరియు ధనియాల పొడి",
                ratio = "1 : 1 సమాన పరిమాణం",
                flavorNote = "నమూనా సూచన: సంప్రదాయ కూరలు మరియు పప్పులో సువాసనను సమతుల్యం చేస్తుంది."
            ),
            SubstitutionOption(
                substituteName = "అల్లం-వెల్లుల్లి మరియు నిమ్మరసం",
                ratio = "1 చెంచాకు 3/4 చెంచా",
                flavorNote = "నమూనా సూచన: పదార్థం అందుబాటులో లేనప్పుడు రుచిని పెంచుతుంది."
            )
        ),
        tipEn = "Sample culinary guide shown. Connect Firebase AI Logic to unlock live Gemini substitutions tailored to your pantry.",
        tipHi = "यह नमूना सुझाव है। अपने किचन के अनुसार लाइव Gemini विकल्प पाने के लिए Firebase AI Logic सक्षम करें।",
        tipTe = "ఇది నమూనా సూచన మాత్రమే. మీ వంటగదికి తగిన లైవ్ Gemini ప్రత్యామ్నాయాల కోసం Firebase AI Logic ను కనెక్ట్ చేయండి."
    )

    private val catalog = listOf(
        LocalizedSubEntry(
            keywords = listOf("ghee", "घी", "నెయ్యి"),
            optionsEn = listOf(
                SubstitutionOption("Cold-Pressed Sesame or Coconut Oil", "1 : 1", "Sample: Ideal for South Indian tempering & festive sweets."),
                SubstitutionOption("Unsalted Cultured Butter", "1 tbsp + 1/4 tsp extra", "Sample: Simmer briefly to evaporate water for nutty depth.")
            ),
            optionsHi = listOf(
                SubstitutionOption("कच्ची घानी तिल या नारियल का तेल", "1 : 1", "नमूना: दक्षिण भारतीय तड़के और मिठाइयों के लिए उत्तम।"),
                SubstitutionOption("बिना नमक वाला मक्खन", "1 बड़ा चम्मच + थोड़ा अधिक", "नमूना: धीमी आंच पर पकाने से घी जैसा स्वाद आता है।")
            ),
            optionsTe = listOf(
                SubstitutionOption("నువ్వుల నూనె లేదా కొబ్బరి నూనె", "1 : 1", "నమూనా: దక్షిణ భారత తాలింపు మరియు పిండివంటలకు సరిపోతుంది."),
                SubstitutionOption("ఉప్పు లేని వెన్న", "1 టేబుల్ స్పూన్ + కొంచెం అదనంగా", "నమూనా: తక్కువ మంటపై కాచితే నెయ్యి లాంటి రుచి వస్తుంది.")
            ),
            tipEn = "Add a pinch of roasted cumin in tempering to mimic ghee's aroma.",
            tipHi = "घी जैसी खुशबू के लिए तड़के में चुटकी भर भुना जीरा डालें।",
            tipTe = "నెయ్యి సువాసన కోసం తాలింపులో చిటికెడు జీలకర్ర వేయండి."
        ),
        LocalizedSubEntry(
            keywords = listOf("tamarind", "इमली", "చింతపండు"),
            optionsEn = listOf(
                SubstitutionOption("Amchur (Dry Mango Powder) + Warm Water", "1 tsp per 1 tbsp pulp", "Sample: Delivers clean tang without darkening gravies."),
                SubstitutionOption("Kokum Petals or Fresh Lime Juice", "1 : 1.25", "Sample: Add lime juice off the flame at the end.")
            ),
            optionsHi = listOf(
                SubstitutionOption("अमचूर पाउडर + गुनगुना पानी", "1 बड़ा चम्मच गूदे की जगह 1 छोटा चम्मच", "नमूना: रंग गहरा किए बिना खट्टापन देता है।"),
                SubstitutionOption("कोकम या ताज़ा नींबू का रस", "1 : 1.25", "नमूना: गैस बंद करने के बाद अंत में नींबू मिलाएं।")
            ),
            optionsTe = listOf(
                SubstitutionOption("ఆమ్‌చూర్ (ఎండిన మామిడి పొడి) + గోరువెచ్చని నీరు", "1 టేబుల్ స్పూన్ గుజ్జుకు 1 టీస్పూన్", "నమూనా: కూర రంగు మారకుండా చక్కటి పులుపు ఇస్తుంది."),
                SubstitutionOption("కోకుం లేదా తాజా నిమ్మరసం", "1 : 1.25", "నమూనా: వంట పూర్తయ్యాక స్టవ్ ఆపి నిమ్మరసం కలపండి.")
            ),
            tipEn = "Balance tangy substitutes with a tiny pinch of jaggery.",
            tipHi = "खट्टेपन को संतुलित करने के लिए चुटकी भर गुड़ मिलाएं।",
            tipTe = "పులుపును సమతుల్యం చేయడానికి చిటికెడు బెల్లం కలపండి."
        ),
        LocalizedSubEntry(
            keywords = listOf("hing", "asafoetida", "हींग", "ఇంగువ"),
            optionsEn = listOf(
                SubstitutionOption("Crushed Garlic & Shallot Pinch", "1 clove per 1/4 tsp hing", "Sample: Recreates the savory allium umami in tadka."),
                SubstitutionOption("Toasted Fenugreek + Onion Powder", "1/4 tsp + 1/4 tsp", "Sample: Keeps the dish satvik without garlic.")
            ),
            optionsHi = listOf(
                SubstitutionOption("कुटा हुआ लहसुन और छोटा प्याज़", "1/4 चम्मच हींग की जगह 1 कली", "नमूना: तड़के में गहरा उमामी स्वाद लाता है।"),
                SubstitutionOption("भुनी मेथी + प्याज़ पाउडर", "1/4 + 1/4 चम्मच", "नमूना: दाल और सब्ज़ी में खुशबू बनाए रखता है।")
            ),
            optionsTe = listOf(
                SubstitutionOption("దంచిన వెల్లుల్లి మరియు చిన్న ఉల్లిపాయ", "1/4 టీస్పూన్ ఇంగువకు 1 రెబ్బ", "నమూనా: తాలింపులో మంచి రుచిని అందిస్తుంది."),
                SubstitutionOption("వేయించిన మెంతులు + ఉల్లిపొడి", "1/4 + 1/4 టీస్పూన్", "నమూనా: వెల్లుల్లి లేకుండా సాత్విక రుచి ఇస్తుంది.")
            ),
            tipEn = "Bloom the substitute gently in warm oil for 10 seconds before adding dal.",
            tipHi = "दाल डालने से पहले विकल्प को हल्के गरम तेल में 10 सेकंड भूनें।",
            tipTe = "పప్పు వేసే ముందు నూనెలో 10 సెకన్లు తక్కువ మంటపై వేయించండి."
        ),
        LocalizedSubEntry(
            keywords = listOf("curry leaves", "कड़ी पत्ता", "కరివేపాకు"),
            optionsEn = listOf(
                SubstitutionOption("Fresh Lime Zest + Bay Leaf", "1/2 tsp zest + 1 bay leaf", "Sample: Captures the citrusy herbal top note."),
                SubstitutionOption("Cilantro Stems + Mustard Seeds", "1 tbsp finely chopped stems", "Sample: Adds fresh green aroma to tempering.")
            ),
            optionsHi = listOf(
                SubstitutionOption("नींबू का छिलका + तेज़ पत्ता", "1/2 चम्मच ज़ेस्ट + 1 तेज़ पत्ता", "नमूना: ताज़ी खट्टी-हर्बल खुशबू देता है।"),
                SubstitutionOption("बारीक कटे धनिया के डंठल", "1 बड़ा चम्मच", "नमूना: तड़के में हरियाली और ताज़गी लाता है।")
            ),
            optionsTe = listOf(
                SubstitutionOption("నిమ్మ తొక్క తురుము + బిర్యానీ ఆకు", "1/2 టీస్పూన్ తురుము + 1 ఆకు", "నమూనా: సువాసన మరియు తాజాదనాన్ని ఇస్తుంది."),
                SubstitutionOption("సన్నగా తరిగిన కొత్తిమీర కాడలు", "1 టేబుల్ స్పూన్", "నమూనా: తాలింపుకు మంచి పచ్చని సువాసన తెస్తుంది.")
            ),
            tipEn = "Dry-roast bay leaf lightly before tempering for best aroma.",
            tipHi = "तेज़ पत्ते को हल्का सूखा भूनने से सुगंध बढ़ जाती है।",
            tipTe = "బిర్యానీ ఆకును కొద్దిగా వేయిస్తే మంచి వాసన వస్తుంది."
        ),
        LocalizedSubEntry(
            keywords = listOf("saffron", "केसर", "కుంకుమపువ్వు"),
            optionsEn = listOf(
                SubstitutionOption("Pinch of Turmeric + Rose Water", "1/8 tsp turmeric + 1/2 tsp rose water", "Sample: Matches golden hue and floral aroma in biryani & kheer."),
                SubstitutionOption("Green Cardamom + Nutmeg", "1/4 tsp freshly ground", "Sample: Ideal for festive milk desserts.")
            ),
            optionsHi = listOf(
                SubstitutionOption("चुटकी भर हल्दी + गुलाब जल", "1/8 चम्मच हल्दी + 1/2 चम्मच गुलाब जल", "नमूना: बिरयानी और खीर में सुनहरा रंग व महक देता है।"),
                SubstitutionOption("हरी इलायची + जायफल", "1/4 चम्मच पिसी हुई", "नमूना: त्यौहारी मिठाइयों के लिए बेहतरीन।")
            ),
            optionsTe = listOf(
                SubstitutionOption("చిటికెడు పసుపు + రోజ్ వాటర్", "1/8 టీస్పూన్ పసుపు + 1/2 టీస్పూన్ రోజ్ వాటర్", "నమూనా: బిర్యానీ మరియు పాయసానికి బంగారు రంగు, సువాసన ఇస్తుంది."),
                SubstitutionOption("యాలకులు + జాజికాయ పొడి", "1/4 టీస్పూన్", "నమూనా: పండుగ స్వీట్లలో అద్భుతంగా ఉంటుంది.")
            ),
            tipEn = "Steep spices in 2 tbsp warm milk before folding into rice.",
            tipHi = "चावल में मिलाने से पहले मसालों को 2 चम्मच गरम दूध में भिगोएं।",
            tipTe = "అన్నంలో కలిపే ముందు 2 చెంచాల వెచ్చని పాలలో నానబెట్టండి."
        ),
        LocalizedSubEntry(
            keywords = listOf("jaggery", "गुड़", "బెల్లం"),
            optionsEn = listOf(
                SubstitutionOption("Dark Brown Sugar + Pinch of Cinnamon", "1 : 1", "Sample: Preserves warm molasses notes in sambar and payasam."),
                SubstitutionOption("Date Syrup or Coconut Sugar", "3/4 cup per 1 cup", "Sample: Unrefined caramel sweetness.")
            ),
            optionsHi = listOf(
                SubstitutionOption("डार्क ब्राउन शुगर + चुटकी दालचीनी", "1 : 1", "नमूना: सांभर और पायसम में गुड़ जैसा गहरा स्वाद देता है।"),
                SubstitutionOption("खजूर का सिरप या नारियल शक्कर", "1 कप की जगह 3/4 कप", "नमूना: प्राकृतिक कैरामेल मिठास।")
            ),
            optionsTe = listOf(
                SubstitutionOption("డార్క్ బ్రౌన్ షుగర్ + చిటికెడు దాల్చిన చెక్క", "1 : 1", "నమూనా: సాంబార్ మరియు పాయసంలో బెల్లం లాంటి రుచిని ఇస్తుంది."),
                SubstitutionOption("ఖర్జూర సిరప్ లేదా కొబ్బరి చక్కెర", "1 కప్పుకు 3/4 కప్పు", "నమూనా: సహజమైన కారామెల్ తీపి.")
            ),
            tipEn = "Dissolve sweeteners in a spoon of warm water before stirring into sambar.",
            tipHi = "सांभर में डालने से पहले गुनगुने पानी में घोल लें।",
            tipTe = "సాంబార్‌లో కలిపే ముందు కొద్దిగా గోరువెచ్చని నీటిలో కరిగించండి."
        ),
        LocalizedSubEntry(
            keywords = listOf("paneer", "पनीर", "పనీర్", "cream", "क्रीम", "మీగడ"),
            optionsEn = listOf(
                SubstitutionOption("Cashew Cream (Soaked & Blended)", "1/2 cup soaked cashews", "Sample: Silky dairy-free richness for North Indian gravies."),
                SubstitutionOption("Extra-Firm Pressed Tofu", "1 : 1 cubes", "Sample: Pan-sear in spiced oil so it absorbs masala well.")
            ),
            optionsHi = listOf(
                SubstitutionOption("काजू क्रीम (भिगोकर पिसा हुआ)", "1/2 कप भीगे काजू", "नमूना: उत्तर भारतीय ग्रेवी में मखमली गाढ़ापन लाता है।"),
                SubstitutionOption("एक्स्ट्रा-फर्म टोफू", "1 : 1 टुकड़े", "नमूना: मसालेदार तेल में हल्का भूनकर डालें।")
            ),
            optionsTe = listOf(
                SubstitutionOption("జీడిపప్పు క్రీమ్ (నానబెట్టి రుబ్బినది)", "1/2 కప్పు నానబెట్టిన జీడిపప్పు", "నమూనా: గ్రేవీకి క్రీమీ టెక్స్చర్ ఇస్తుంది."),
                SubstitutionOption("గట్టి టోఫు ముక్కలు", "1 : 1 ముక్కలు", "నమూనా: మసాలా నూనెలో కాస్త వేయించి వాడండి.")
            ),
            tipEn = "Simmer gently after adding cashew cream to avoid scorching.",
            tipHi = "काजू क्रीम डालने के बाद धीमी आंच पर पकाएं।",
            tipTe = "జీడిపప్పు పేస్ట్ వేసిన తర్వాత తక్కువ మంటపై ఉడికించండి."
        )
    )
}
