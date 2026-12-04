package com.example.data

import com.example.data.local.RecipeEntity
import com.example.data.local.serializeIngredients
import com.example.data.local.serializeSteps
import com.example.model.RecipeIngredient
import com.example.model.RecipeStep

object SeedRecipes {
    fun initialRecipes(): List<RecipeEntity> = listOf(
        RecipeEntity(
            titleEn = "Hyderabadi Dum Biryani",
            titleHi = "हैदराबादी दम बिरयानी",
            titleTe = "హైదరాబాదీ దమ్ బిర్యానీ",
            regionEn = "Telangana • Royal Feast",
            regionHi = "तेलंगाना • शाही पकवान",
            regionTe = "తెలంగాణ • రాజభోజనం",
            categoryKey = "rice_dal",
            descriptionEn = "Fragrant aged basmati rice slow-cooked on dum with saffron milk, caramelized onions, mint, and warm whole spices in a sealed copper handi.",
            descriptionHi = "केसर दूध, भुने प्याज़, पुदीना और साबुत गरम मसालों के साथ तांबे की हांडी में धीमी आंच पर दम की गई सुगंधित बासमती बिरयानी।",
            descriptionTe = "కుంకుమపువ్వు పాలు, వేయించిన ఉల్లిపాయలు, పుదీనా మరియు మసాలా దినుసులతో దమ్‌పై నెమ్మదిగా ఉడికించిన సుగంధభరిత బాస్మతి బిర్యానీ.",
            prepMinutes = 35,
            cookMinutes = 45,
            servings = 4,
            difficultyKey = "festive",
            imageKey = "biryani",
            isFavorite = true,
            ingredientsJson = serializeIngredients(
                listOf(
                    RecipeIngredient("Aged Basmati Rice", "बासमती चावल", "బాస్మతి బియ్యం", 2.0, "cups", "कप", "కప్పులు", "grains", "Soaked 30 mins", "30 मिनट भिगोए हुए", "30 నిమిషాలు నానబెట్టినవి"),
                    RecipeIngredient("Ghee", "शुद्ध घी", "నెయ్యి", 3.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "dairy"),
                    RecipeIngredient("Onions (Birista)", "प्याज़ (तले हुए)", "ఉల్లిపాయలు (వేయించినవి)", 3.0, "large", "बड़े", "పెద్దవి", "produce", "Thinly sliced", "पतले कटे हुए", "సన్నగా తరిగినవి"),
                    RecipeIngredient("Thick Curd / Yogurt", "गाढ़ा दही", "గట్టి పెరుగు", 1.0, "cup", "कप", "కప్పు", "dairy"),
                    RecipeIngredient("Saffron Strands", "केसर के धागे", "కుంకుమపువ్వు", 1.0, "pinch", "चुटकी", "చిటికెడు", "spices", "Steeped in warm milk", "गुनगुने दूध में भीगा", "వెచ్చని పాలలో నానబెట్టినది"),
                    RecipeIngredient("Fresh Mint Leaves", "ताज़ा पुदीना", "పుదీనా ఆకులు", 0.5, "cup", "कप", "కప్పు", "produce"),
                    RecipeIngredient("Whole Garam Masala", "साबुत गरम मसाला", "బిర్యానీ మసాలా దినుసులు", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "spices", "Cardamom, cloves, bay leaf", "इलायची, लौंग, तेज़ पत्ता", "యాలకులు, లవంగాలు, ఆకు"),
                    RecipeIngredient("Roasted Cashews", "भुने काजू", "వేయించిన జీడిపప్పు", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "other")
                )
            ),
            stepsJson = serializeSteps(
                listOf(
                    RecipeStep(
                        "Fry thinly sliced onions in ghee until deep golden brown to make crisp birista; reserve half for layering.",
                        "घी में पतले कटे प्याज़ को सुनहरा भूरा होने तक भूनें और आधा हिस्सा सजावट के लिए अलग रखें।",
                        "సన్నగా తరిగిన ఉల్లిపాయలను నెయ్యిలో బంగారు రంగు వచ్చేవరకు వేయించి సగం పక్కన పెట్టండి.",
                        timerMinutes = 12
                    ),
                    RecipeStep(
                        "Marinate vegetables or protein with yogurt, ginger-garlic paste, mint, spices, and half the fried onions.",
                        "दही, अदरक-लहसुन पेस्ट, पुदीना, मसाले और आधे तले प्याज़ के साथ मिश्रण को मैरिनेट करें।",
                        "పెరుగు, అల్లం-వెల్లుల్లి పేస్ట్, పుదీనా, మసాలాలు మరియు సగం వేయించిన ఉల్లిపాయలతో మారినేట్ చేయండి.",
                        timerMinutes = 15
                    ),
                    RecipeStep(
                        "Parboil soaked basmati rice with whole spices until 70% cooked, then drain gently.",
                        "भिगोए हुए बासमती चावल को साबुत मसालों के साथ 70% पकने तक उबालें और छान लें।",
                        "నానబెట్టిన బాస్మతి బియ్యాన్ని మసాలా దినుసులతో 70% ఉడికించి నీరు వడకట్టండి.",
                        timerMinutes = 8
                    ),
                    RecipeStep(
                        "Layer rice over the spiced base, drizzle saffron milk and ghee, seal the handi lid, and steam on low dum.",
                        "मसालेदार आधार पर चावल की परत लगाएं, केसर दूध और घी डालें, ढक्कन बंद कर धीमी आंच पर दम दें।",
                        "మసాలా పొరపై అన్నం వేసి కుంకుమపువ్వు పాలు, నెయ్యి చల్లి మూత బిగించి తక్కువ మంటపై దమ్ చేయండి.",
                        timerMinutes = 18
                    )
                )
            )
        ),
        RecipeEntity(
            titleEn = "Crispy Masala Dosa & Sambar",
            titleHi = "क्रिस्पी मसाला डोसा और सांभर",
            titleTe = "క్రిస్పీ మసాలా దోస & సాంబార్",
            regionEn = "Karnataka & Tamil Nadu • Classic",
            regionHi = "दक्षिण भारत • पारंपरिक नाश्ता",
            regionTe = "దక్షిణ భారతదేశం • సంప్రదాయ టిఫిన్",
            categoryKey = "south",
            descriptionEn = "Golden fermented rice-lentil crepes folded around spiced turmeric potato masala, served with tangy drumstick sambar.",
            descriptionHi = "हल्दी-आलू मसाले से भरा सुनहरा खस्ता डोसा, खट्टे सहजन सांभर और ताज़ी नारियल चटनी के साथ।",
            descriptionTe = "పసుపు బంగాళాదుంప మసాలా కూరతో బంగారు రంగు క్రిస్పీ దోస, రుచికరమైన మునగకాయ సాంబార్‌తో.",
            prepMinutes = 25,
            cookMinutes = 20,
            servings = 4,
            difficultyKey = "medium",
            imageKey = "dosa",
            isFavorite = true,
            ingredientsJson = serializeIngredients(
                listOf(
                    RecipeIngredient("Fermented Dosa Batter", "खमीर उठा डोसा बैटर", "దోస పిండి", 3.0, "cups", "कप", "కప్పులు", "grains"),
                    RecipeIngredient("Boiled Potatoes", "उबले आलू", "ఉడికించిన బంగాళాదుంపలు", 4.0, "medium", "मध्यम", "మధ్యస్థం", "produce", "Lightly mashed", "हल्के मसले हुए", "మెత్తగా నలిపినవి"),
                    RecipeIngredient("Toor Dal", "अरहर / तूर दाल", "కందిపప్పు", 0.5, "cup", "कप", "కప్పు", "grains"),
                    RecipeIngredient("Tamarind Pulp", "इमली का गूदा", "చింతపండు గుజ్జు", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "spices"),
                    RecipeIngredient("Curry Leaves", "कड़ी पत्ता", "కరివేపాకు", 15.0, "leaves", "पत्ते", "ఆకులు", "produce"),
                    RecipeIngredient("Asafoetida (Hing)", "हींग", "ఇంగువ", 0.25, "tsp", "छोटा चम्मच", "టీస్పూన్", "spices"),
                    RecipeIngredient("Ghee", "घी", "నెయ్యి", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "dairy"),
                    RecipeIngredient("Sambar Powder", "सांभर मसाला", "సాంబార్ పొడి", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "spices")
                )
            ),
            stepsJson = serializeSteps(
                listOf(
                    RecipeStep(
                        "Pressure cook toor dal with turmeric until soft, then simmer with tamarind water, sambar powder, and vegetables.",
                        "तूर दाल को हल्दी के साथ पकाएं, फिर इमली का पानी, सांभर मसाला और सब्ज़ियां डालकर उबालें।",
                        "కందిపప్పును పసుపుతో మెత్తగా ఉడికించి చింతపండు రసం, సాంబార్ పొడి, కూరగాయలతో మరగనివ్వండి.",
                        timerMinutes = 12
                    ),
                    RecipeStep(
                        "Temper mustard seeds, curry leaves, hing, and onions in oil; fold in mashed potatoes and turmeric.",
                        "तेल में राई, कड़ी पत्ता, हींग और प्याज़ का तड़का लगाएं; हल्दी और मसले आलू मिलाएं।",
                        "నూనెలో ఆవాలు, కరివేపాకు, ఇంగువ, ఉల్లిపాయ వేయించి బంగాళాదుంప ముద్ద, పసుపు కలపండి.",
                        timerMinutes = 6
                    ),
                    RecipeStep(
                        "Spread batter thinly on a hot cast-iron tawa, drizzle ghee, fill with potato masala, and fold crisply.",
                        "गरम तवे पर पतला बैटर फैलाएं, घी लगाएं, आलू मसाला रखें और कुरकुरा मोड़ें।",
                        "వేడి పెనంపై పల్చగా పిండి వేసి నెయ్యి వేసి మధ్యలో మసాలా పెట్టి క్రిస్పీగా మడవండి.",
                        timerMinutes = 4
                    )
                )
            )
        ),
        RecipeEntity(
            titleEn = "Pesarattu & Ginger Chutney",
            titleHi = "पेसरट्टू और अदरक चटनी",
            titleTe = "పెసరట్టు & అల్లం పచ్చడి",
            regionEn = "Andhra Pradesh • Morning Tradition",
            regionHi = "आंध्र प्रदेश • पौष्टिक नाश्ता",
            regionTe = "ఆంధ్రప్రదేశ్ • ఆరోగ్యకర అల్పాహారం",
            categoryKey = "south",
            descriptionEn = "Protein-rich green moong dal crepes topped with finely chopped onions, cumin, and green chilies, paired with sweet-spicy allam pachadi.",
            descriptionHi = "हरे मूंग दाल से बना पौष्टिक डोसा, बारीक प्याज़-जीरे और तीखी-मीठी अदरक चटनी के साथ।",
            descriptionTe = "పెసలతో చేసిన ఆరోగ్యకరమైన పెసరట్టు, ఉల్లిపాయ జీలకర్రతో మరియు తీపి-కారం అల్లం పచ్చడితో.",
            prepMinutes = 20,
            cookMinutes = 15,
            servings = 4,
            difficultyKey = "easy",
            imageKey = "dosa",
            ingredientsJson = serializeIngredients(
                listOf(
                    RecipeIngredient("Whole Green Moong Dal", "साबुत हरी मूंग दाल", "పచ్చ పెసలు", 1.5, "cups", "कप", "కప్పులు", "grains", "Soaked 4 hours", "4 घंटे भीगी हुई", "4 గంటలు నానబెట్టినవి"),
                    RecipeIngredient("Raw Rice", "कच्चा चावल", "బియ్యం", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "grains"),
                    RecipeIngredient("Fresh Ginger", "ताज़ा अदरक", "పచ్చి అల్లం", 3.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "produce"),
                    RecipeIngredient("Jaggery", "गुड़", "బెల్లం", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "spices"),
                    RecipeIngredient("Tamarind", "इमली", "చింతపండు", 1.0, "tbsp", "बड़ा चम्मच", "టేబుల్ స్పూన్", "spices"),
                    RecipeIngredient("Red Onions", "लाल प्याज़", "ఉల్లిపాయలు", 2.0, "medium", "मध्यम", "మధ్యస్థం", "produce"),
                    RecipeIngredient("Cumin Seeds", "जीरा", "జీలకర్ర", 1.0, "tsp", "छोटा चम्मच", "టీస్పూన్", "spices")
                )
            ),
            stepsJson = serializeSteps(
                listOf(
                    RecipeStep(
                        "Grind soaked green moong dal with rice, ginger, and green chili into a smooth, vibrant green batter.",
                        "भीगी मूंग दाल को चावल, अदरक और हरी मिर्च के साथ चिकना पीस लें।",
                        "నానబెట్టిన పెసలను బియ్యం, అల్లం, పచ్చిమిర్చితో మెత్తగా రుబ్బుకోండి.",
                        timerMinutes = 5
                    ),
                    RecipeStep(
                        "Sauté ginger, red chilies, tamarind, and jaggery; grind into silky sweet-tangy allam chutney.",
                        "अदरक, लाल मिर्च, इमली और गुड़ भूनकर खट्टी-मीठी चटनी पीस लें।",
                        "అల్లం, ఎండుమిర్చి, చింతపండు వేయించి బెల్లంతో అల్లం పచ్చడి రుబ్బండి.",
                        timerMinutes = 6
                    ),
                    RecipeStep(
                        "Spread pesarattu on a hot griddle, scatter chopped onions and cumin seeds, and roast until crisp.",
                        "तवे पर पेसरट्टू फैलाएं, कटा प्याज़ और जीरा छिड़ककर कुरकुरा सेकें।",
                        "పెనంపై పెసరట్టు వేసి ఉల్లిపాయ, జీలకర్ర చల్లి దోరగా కాల్చండి.",
                        timerMinutes = 5
                    )
                )
            )
        ),
        RecipeEntity(
            titleEn = "Gutti Vankaya Kura",
            titleHi = "गुत्ती वंकया (भरवां मसाला बैंगन)",
            titleTe = "గుత్తి వంకాయ కూర",
            regionEn = "Andhra & Telangana • Heritage Curry",
            regionHi = "आंध्र • पारंपरिक करी",
            regionTe = "తెలుగు లోగిళ్ళ ప్రత్యేక వంటకం",
            categoryKey = "south",
            descriptionEn = "Tender baby purple eggplants stuffed with roasted sesame, peanut, coconut, and tamarind spice paste, simmered gently until glossy.",
            descriptionHi = "भुने तिल, मूंगफली, नारियल और इमली के मसाले से भरे छोटे बैंगन की शाही आंध्र करी।",
            descriptionTe = "వేయించిన నువ్వులు, పల్లీలు, కొబ్బరి మరియు చింతపండు మసాలాతో నింపిన గుత్తి వంకాయ కూర.",
            prepMinutes = 20,
            cookMinutes = 30,
            servings = 4,
            difficultyKey = "medium",
            imageKey = "thali",
            ingredientsJson = serializeIngredients(
                listOf(
                    RecipeIngredient("Baby Purple Eggplants", "छोटे बैंगन", "లేత గుత్తి వంకాయలు", 10.0, "pieces", "नग", "కాయలు", "produce", "Slit in cross", "चार भाग में चीरा", "నాలుగు భాగాలుగా చీల్చినవి"),
                    RecipeIngredient("Roasted Peanuts", "भुनी मूंगफली", "వేయించిన పల్లీలు", 3.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "other"),
                    RecipeIngredient("White Sesame Seeds", "सफेद तिल", "తెల్ల నువ్వులు", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "spices"),
                    RecipeIngredient("Dry Coconut", "सूखा नारियल", "ఎండు కొబ్బరి", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "produce"),
                    RecipeIngredient("Tamarind", "इमली", "చింతపండు", 1.5, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "spices"),
                    RecipeIngredient("Curry Leaves", "कड़ी पत्ता", "కరివేపాకు", 12.0, "leaves", "पत्ते", "ఆకులు", "produce"),
                    RecipeIngredient("Coriander Seeds", "साबुत धनिया", "ధనియాలు", 1.0, "tbsp", "बड़ा चम्मच", "టేబుల్ స్పూన్", "spices")
                )
            ),
            stepsJson = serializeSteps(
                listOf(
                    RecipeStep(
                        "Dry-roast peanuts, sesame seeds, coriander, and coconut; grind with tamarind and chili into thick stuffing paste.",
                        "मूंगफली, तिल, धनिया और नारियल भूनकर इमली व लाल मिर्च के साथ गाढ़ा पेस्ट पीस लें।",
                        "పల్లీలు, నువ్వులు, ధనియాలు, కొబ్బరి వేయించి చింతపండు, కారం కలిపి ముద్దగా రుబ్బండి.",
                        timerMinutes = 8
                    ),
                    RecipeStep(
                        "Stuff the spiced paste generously into slit baby brinjals and arrange in a wide heavy pan with oil.",
                        "कटे बैंगन में मसाला भरें और चौड़े पैन में तेल के साथ सजाएं।",
                        "వంకాయలలో మసాలా ముద్ద కూరి వెడల్పాటి బాణలిలో నూనెతో పేర్చండి.",
                        timerMinutes = 6
                    ),
                    RecipeStep(
                        "Cover and slow-simmer, turning gently every few minutes until eggplants are tender and oil separates.",
                        "ढककर धीमी आंच पर पकाएं और बीच-बीच में पलटें जब तक बैंगन नरम न हो जाएं।",
                        "మూత పెట్టి తక్కువ మంటపై మధ్యమధ్యలో తిప్పుతూ వంకాయలు మెత్తబడేవరకు మగ్గనివ్వండి.",
                        timerMinutes = 18
                    )
                )
            )
        ),
        RecipeEntity(
            titleEn = "Slow-Simmered Dal Makhani",
            titleHi = "दाल मखनी",
            titleTe = "దాల్ మఖనీ",
            regionEn = "Punjab • Comfort Classic",
            regionHi = "पंजाब • पारंपरिक स्वाद",
            regionTe = "పంజాబ్ • సంప్రదాయ పప్పు",
            categoryKey = "north",
            descriptionEn = "Whole black urad lentils simmered gently with vine-ripened tomato puree, ginger, butter, and kasuri methi for velvety richness.",
            descriptionHi = "टमाटर प्यूरी, अदरक, मक्खन और कसूरी मेथी के साथ धीमी आंच पर पकी मखमली साबुत काली उड़द दाल।",
            descriptionTe = "టమాటా ప్యూరీ, అల్లం, వెన్న మరియు కసూరి మేతితో నెమ్మదిగా ఉడికించిన క్రీమీ నల్ల మినపప్పు.",
            prepMinutes = 20,
            cookMinutes = 50,
            servings = 4,
            difficultyKey = "medium",
            imageKey = "thali",
            ingredientsJson = serializeIngredients(
                listOf(
                    RecipeIngredient("Whole Black Urad Dal", "साबुत काली उड़द दाल", "పొట్టు మినపప్పు", 1.0, "cup", "कप", "కప్పు", "grains", "Soaked overnight", "रात भर भीगी हुई", "రాత్రంతా నానబెట్టినది"),
                    RecipeIngredient("Red Kidney Beans (Rajma)", "राजमा", "రాజ్మా", 0.25, "cup", "कप", "కప్పు", "grains"),
                    RecipeIngredient("Tomato Puree", "टमाटर प्यूरी", "టమాటా ప్యూరీ", 1.5, "cups", "कप", "కప్పులు", "produce"),
                    RecipeIngredient("Unsalted Butter", "मक्खन", "వెన్న", 3.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "dairy"),
                    RecipeIngredient("Fresh Cream", "ताज़ी क्रीम", "ఫ్రెష్ క్రీమ్", 3.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "dairy"),
                    RecipeIngredient("Kasuri Methi", "कसूरी मेथी", "కసూరి మేతి", 1.0, "tbsp", "बड़ा चम्मच", "టేబుల్ స్పూన్", "spices"),
                    RecipeIngredient("Kashmiri Red Chili", "कश्मीरी लाल मिर्च", "కాశ్మీరీ కారం", 1.5, "tsp", "छोटे चम्मच", "టీస్పూన్లు", "spices")
                )
            ),
            stepsJson = serializeSteps(
                listOf(
                    RecipeStep(
                        "Simmer soaked urad dal and rajma until creamy and tender, lightly mashing a few lentils against the pot.",
                        "भीगी उड़द दाल और राजमा को नरम होने तक पकाएं और हल्का मसल लें।",
                        "నానబెట్టిన మినపప్పు మరియు రాజ్మాను మెత్తగా ఉడికించి కొద్దిగా మెదపండి.",
                        timerMinutes = 25
                    ),
                    RecipeStep(
                        "Cook butter, ginger-garlic, Kashmiri chili, and fresh tomato puree until glossy and rich.",
                        "मक्खन में अदरक-लहसुन, कश्मीरी मिर्च और टमाटर प्यूरी को गाढ़ा होने तक भूनें।",
                        "వెన్నలో అల్లం-వెల్లుల్లి, కాశ్మీరీ కారం మరియు టమాటా ప్యూరీని చిక్కబడే వరకు ఉడికించండి.",
                        timerMinutes = 12
                    ),
                    RecipeStep(
                        "Combine dal with masala, simmer on low heat with crushed kasuri methi, and swirl in fresh cream.",
                        "दाल को मसाले में मिलाएं, धीमी आंच पर कसूरी मेथी के साथ पकाएं और क्रीम मिलाएं।",
                        "పప్పును మసాలాలో కలిపి తక్కువ మంటపై కసూరి మేతి, క్రీమ్‌తో ఉడికించండి.",
                        timerMinutes = 15
                    )
                )
            )
        ),
        RecipeEntity(
            titleEn = "Saffron Pistachio Kheer",
            titleHi = "केसर पिस्ता खीर",
            titleTe = "కుంకుమపువ్వు పిస్తా పాయసం",
            regionEn = "Pan-India • Festive Dessert",
            regionHi = "भारत • त्यौहार की मिठास",
            regionTe = "సంప్రదాయ పండుగ తీపి వంటకం",
            categoryKey = "sweets",
            descriptionEn = "Creamy slow-reduced whole milk rice pudding infused with Kashmiri saffron, crushed green cardamom, pistachios, and rose petals.",
            descriptionHi = "केसर, हरी इलायची, पिस्ता और गुलाब की पंखुड़ियों से सजी गाढ़ी मलाईदार पारंपरिक चावल की खीर।",
            descriptionTe = "కుంకుమపువ్వు, యాలకులు, పిస్తా మరియు గులాబీ రేకులతో చేసిన కమ్మని సంప్రదాయ పాయసం.",
            prepMinutes = 10,
            cookMinutes = 35,
            servings = 4,
            difficultyKey = "easy",
            imageKey = "kheer",
            isFavorite = true,
            ingredientsJson = serializeIngredients(
                listOf(
                    RecipeIngredient("Full-Cream Milk", "फुल क्रीम दूध", "చిక్కటి పాలు", 4.0, "cups", "कप", "కప్పులు", "dairy"),
                    RecipeIngredient("Gobindobhog / Basmati Rice", "छोटे सुगंधित चावल", "చిన్న బాస్మతి బియ్యం", 0.3, "cup", "कप", "కప్పు", "grains"),
                    RecipeIngredient("Saffron Strands", "केसर", "కుంకుమపువ్వు", 1.0, "pinch", "चुटकी", "చిటికెడు", "spices"),
                    RecipeIngredient("Green Cardamom", "हरी इलायची", "యాలకులు", 4.0, "pods", "दाने", "కాయలు", "spices", "Freshly crushed", "ताज़ी कुटी हुई", "దంచినవి"),
                    RecipeIngredient("Jaggery or Sugar", "गुड़ या चीनी", "బెల్లం లేదా చక్కెర", 0.5, "cup", "कप", "కప్పు", "other"),
                    RecipeIngredient("Pistachios & Almonds", "पिस्ता और बादाम", "పిస్తా మరియు బాదం", 3.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "other"),
                    RecipeIngredient("Ghee", "घी", "నెయ్యి", 1.0, "tsp", "छोटा चम्मच", "టీస్పూన్", "dairy")
                )
            ),
            stepsJson = serializeSteps(
                listOf(
                    RecipeStep(
                        "Lightly toast soaked drained rice in 1 tsp ghee for 2 minutes until fragrant.",
                        "भीगे चावल को 1 चम्मच घी में 2 मिनट हल्का भूनें।",
                        "నానబెట్టిన బియ్యాన్ని 1 టీస్పూన్ నెయ్యిలో 2 నిమిషాలు దోరగా వేయించండి.",
                        timerMinutes = 3
                    ),
                    RecipeStep(
                        "Bring milk to a gentle boil, add rice, and simmer on low flame stirring often until thickened.",
                        "दूध उबालें, चावल डालें और धीमी आंच पर गाढ़ा होने तक चलाते हुए पकाएं।",
                        "పాలు మరిగించి బియ్యం వేసి తక్కువ మంటపై చిక్కబడే వరకు కలుపుతూ ఉడికించండి.",
                        timerMinutes = 25
                    ),
                    RecipeStep(
                        "Stir in saffron milk, crushed cardamom, sweetener, and roasted pistachios; serve warm or chilled.",
                        "केसर दूध, कुटी इलायची, मिठास और भुने पिस्ता मिलाएं; गरम या ठंडा परोसें।",
                        "కుంకుమపువ్వు పాలు, యాలకుల పొడి, చక్కెర, పిస్తా కలిపి వేడిగా లేదా చల్లగా వడ్డించండి.",
                        timerMinutes = 5
                    )
                )
            )
        ),
        RecipeEntity(
            titleEn = "Pindi Chole & Bhature",
            titleHi = "पिंडी छोले भटूरे",
            titleTe = "పిండి చోలే భటూరే",
            regionEn = "North India • Weekend Special",
            regionHi = "उत्तर भारत • खास व्यंजन",
            regionTe = "ఉత్తర భారత ప్రత్యేక వంటకం",
            categoryKey = "north",
            descriptionEn = "Spiced dark-tea-infused chickpeas tossed with roasted anardana, amchur, and ginger juliennes, paired with fluffy puffed bhature.",
            descriptionHi = "चायपत्ती से पके काले मसालेदार छोले, अनारदाना और अदरक के लच्छों के साथ फूले-फूले भटूरे।",
            descriptionTe = "టీ ఆకులతో ఉడికించిన మసాలా శనగలు, దానిమ్మ గింజల పొడి మరియు ఉబ్బిన భటూరే.",
            prepMinutes = 30,
            cookMinutes = 35,
            servings = 4,
            difficultyKey = "medium",
            imageKey = "thali",
            ingredientsJson = serializeIngredients(
                listOf(
                    RecipeIngredient("Kabuli Chana (Chickpeas)", "काबुली चना", "తెల్ల శనగలు", 1.5, "cups", "कप", "కప్పులు", "grains", "Soaked 8 hours", "8 घंटे भीगे हुए", "8 గంటలు నానబెట్టినవి"),
                    RecipeIngredient("Black Tea Bag", "काली चायपत्ती", "టీ పొడి ప్యాకెట్", 1.0, "bag", "पाउच", "ప్యాకెట్", "other"),
                    RecipeIngredient("Amchur (Dry Mango)", "अमचूर पाउडर", "ఆమ్‌చూర్ పొడి", 1.5, "tsp", "छोटे चम्मच", "టీస్పూన్లు", "spices"),
                    RecipeIngredient("Anardana Powder", "अनारदाना पाउडर", "దానిమ్మ గింజల పొడి", 1.0, "tbsp", "बड़ा चम्मच", "టేబుల్ స్పూన్", "spices"),
                    RecipeIngredient("All-Purpose Flour", "मैदा", "మైదా పిండి", 2.0, "cups", "कप", "కప్పులు", "grains"),
                    RecipeIngredient("Yogurt", "दही", "పెరుగు", 0.25, "cup", "कप", "కప్పు", "dairy"),
                    RecipeIngredient("Ghee", "घी", "నెయ్యి", 2.0, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "dairy")
                )
            ),
            stepsJson = serializeSteps(
                listOf(
                    RecipeStep(
                        "Boil soaked chickpeas with a tea bag, bay leaf, and salt until tender; reserve the dark broth.",
                        "भीगे छोले को चायपत्ती और नमक के साथ नरम होने तक उबालें।",
                        "నానబెట్టిన శనగలను టీ బ్యాగ్, ఉప్పుతో మెత్తగా ఉడికించండి.",
                        timerMinutes = 20
                    ),
                    RecipeStep(
                        "Toss warm chickpeas with chole masala, amchur, anardana, and pour over sizzling ghee-ginger tempering.",
                        "गरम छोलों में मसाला, अमचूर, अनारदाना मिलाएं और ऊपर से घी-अदरक का तड़का डालें।",
                        "శనగలలో చోలే మసాలా, ఆమ్‌చూర్ కలిపి వేడి నెయ్యి అల్లం తాలింపు వేయండి.",
                        timerMinutes = 8
                    ),
                    RecipeStep(
                        "Roll rested yogurt-flour dough into ovals and deep-fry in hot oil until golden and puffed.",
                        "गूंथे मैदे की लोई बेलकर गरम तेल में सुनहरा और फूला होने तक तलें।",
                        "నానిన పిండిని పూరీల్లా ఒత్తి వేడి నూనెలో ఉబ్బే వరకు వేయించండి.",
                        timerMinutes = 8
                    )
                )
            )
        ),
        RecipeEntity(
            titleEn = "Andhra Gongura Pappu",
            titleHi = "आंध्र गोंगुरा दाल",
            titleTe = "ఆంధ్ర గోంగూర పప్పు",
            regionEn = "Andhra Pradesh • Everyday Soul",
            regionHi = "आंध्र प्रदेश • रोज़मर्रा का स्वाद",
            regionTe = "ఆంధ్రప్రదేశ్ • నిత్య సంప్రదాయ వంట",
            categoryKey = "rice_dal",
            descriptionEn = "Tangy red sorrel leaves wilted into creamy yellow toor dal and finished with crisp garlic, dried red chili, and curry leaf tadka.",
            descriptionHi = "खट्टे लाल गोंगुरा पत्तों और तूर दाल का मेल, लहसुन, सूखी लाल मिर्च और कड़ी पत्ते के तड़के के साथ।",
            descriptionTe = "పుల్లని ఎర్ర గోంగూర ఆకులను కందిపప్పుతో ఉడికించి వెల్లుల్లి, ఎండుమిర్చి తాలింపుతో వడ్డించే కమ్మని పప్పు.",
            prepMinutes = 15,
            cookMinutes = 25,
            servings = 4,
            difficultyKey = "easy",
            imageKey = "thali",
            ingredientsJson = serializeIngredients(
                listOf(
                    RecipeIngredient("Toor Dal", "तूर दाल", "కందిపప్పు", 1.0, "cup", "कप", "కప్పు", "grains"),
                    RecipeIngredient("Fresh Gongura (Sorrel)", "ताज़ा गोंगुरा पत्ता", "ఎర్ర గోంగూర ఆకులు", 2.0, "cups", "कप", "కప్పులు", "produce"),
                    RecipeIngredient("Garlic Cloves", "लहसुन की कलियाँ", "వెల్లుల్లి రెబ్బలు", 6.0, "cloves", "कलियाँ", "రెబ్బలు", "produce"),
                    RecipeIngredient("Dried Red Chilies", "सूखी लाल मिर्च", "ఎండుమిర్చి", 3.0, "pieces", "नग", "కాయలు", "spices"),
                    RecipeIngredient("Curry Leaves", "कड़ी पत्ता", "కరివేపాకు", 10.0, "leaves", "पत्ते", "ఆకులు", "produce"),
                    RecipeIngredient("Asafoetida (Hing)", "हींग", "ఇంగువ", 0.25, "tsp", "छोटा चम्मच", "టీస్పూన్", "spices"),
                    RecipeIngredient("Ghee", "शुद्ध घी", "నెయ్యి", 1.5, "tbsp", "बड़े चम्मच", "టేబుల్ స్పూన్లు", "dairy")
                )
            ),
            stepsJson = serializeSteps(
                listOf(
                    RecipeStep(
                        "Pressure-cook washed toor dal with turmeric and green chilies until soft and creamy.",
                        "धुली तूर दाल को हल्दी और हरी मिर्च के साथ नरम होने तक पकाएं।",
                        "కడిగిన కందిపప్పును పసుపు, పచ్చిమిర్చితో మెత్తగా ఉడికించండి.",
                        timerMinutes = 12
                    ),
                    RecipeStep(
                        "Wilt washed gongura leaves in a pan for 4 minutes, mash lightly, and fold into warm dal with salt.",
                        "गोंगुरा पत्तों को 4 मिनट पकाकर मसलें और नमक के साथ दाल में मिलाएं।",
                        "గోంగూర ఆకులను 4 నిమిషాలు మగ్గించి మెత్తగా నలిపి పప్పులో ఉప్పుతో కలపండి.",
                        timerMinutes = 5
                    ),
                    RecipeStep(
                        "Sizzle ghee with crushed garlic, mustard seeds, dried red chilies, hing, and curry leaves; pour over dal.",
                        "घी में कुटा लहसुन, राई, सूखी मिर्च, हींग और कड़ी पत्ते का तड़का लगाकर दाल पर डालें।",
                        "నెయ్యిలో దంచిన వెల్లుల్లి, ఆవాలు, ఎండుమిర్చి, ఇంగువ, కరివేపాకు వేయించి పప్పులో కలపండి.",
                        timerMinutes = 3
                    )
                )
            )
        )
    )
}
