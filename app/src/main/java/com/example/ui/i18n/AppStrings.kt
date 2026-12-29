package com.example.ui.i18n

import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf

data class AppStrings(
    val appTitle: String = "GigMate",
    val appTagline: String = "Universal Gig Worker Assistant",
    
    // Bottom Nav
    val navHome: String,
    val navEarnings: String,
    val navExpenses: String,
    val navAnalytics: String,
    val navProfile: String,

    // Status & Duty
    val onDuty: String,
    val offDuty: String,
    val startDuty: String,
    val endDuty: String,
    val shiftName: String,
    val targetGoal: String,

    // Dashboard Cards
    val todaysEarnings: String,
    val todaysDistance: String,
    val netProfit: String,
    val quickActions: String,
    val recentActivity: String,
    val vehicleCare: String,

    // Actions & Buttons
    val logEarning: String,
    val logExpense: String,
    val logFuel: String,
    val logCharging: String,
    val addVehicle: String,
    val addReminder: String,
    val addMaintenance: String,
    val save: String,
    val cancel: String,
    val close: String,
    val edit: String,
    val delete: String,
    val confirm: String,

    // Settings & Dialogs
    val settings: String,
    val appSettings: String,
    val language: String,
    val selectLanguage: String,
    val riderName: String,
    val vehicleModel: String,
    val vehicleRegNumber: String,
    val myVehicles: String,
    val appInformation: String,
    val backupAndRestore: String,
    val savePreferences: String,

    // Fuel & EV
    val fuelType: String,
    val mileage: String,
    val rangePerCharge: String,
    val chargingCost: String,
    val fuelPrice: String,
    val odometerReading: String,
    val currentOdometer: String,
    val litres: String,
    val unitsKwh: String,

    // Reminders & Vehicle Care
    val remindersAndPasses: String,
    val serviceHistory: String,
    val maintenanceCost: String,
    val upcomingReminders: String,
    val defaultVehicle: String,

    // Vehicles
    val vehicleBike: String,
    val vehicleScooty: String,
    val vehicleAuto: String,
    val vehicleCar: String,
    val vehicleEv: String,

    // Maintenance Presets
    val engineOil: String,
    val generalService: String,
    val tyreChange: String,
    val brakePads: String,
    val batteryCheck: String,
    val vehicleWash: String,
    val permitRenewal: String,
    val fitnessTest: String,
    val acService: String,
    val chainService: String,
    val chargerCheck: String
)

val EnglishStrings = AppStrings(
    navHome = "Home",
    navEarnings = "Earnings",
    navExpenses = "Expenses",
    navAnalytics = "Analytics",
    navProfile = "Profile",

    onDuty = "ON DUTY",
    offDuty = "OFF DUTY",
    startDuty = "START DUTY",
    endDuty = "END DUTY",
    shiftName = "Shift",
    targetGoal = "Daily Goal",

    todaysEarnings = "Today's Earnings",
    todaysDistance = "Today's Distance",
    netProfit = "Net Profit",
    quickActions = "Quick Actions",
    recentActivity = "Recent Activity",
    vehicleCare = "Vehicle Care & Fleet",

    logEarning = "Add Earning",
    logExpense = "Add Expense",
    logFuel = "Log Fuel",
    logCharging = "Log Charge",
    addVehicle = "Add Vehicle",
    addReminder = "Add Reminder",
    addMaintenance = "Log Service",
    save = "SAVE",
    cancel = "Cancel",
    close = "Close",
    edit = "Edit",
    delete = "Delete",
    confirm = "Confirm",

    settings = "Settings",
    appSettings = "APP & RIDER SETTINGS",
    language = "Language",
    selectLanguage = "Select Language",
    riderName = "Rider / Worker Name",
    vehicleModel = "Vehicle Model",
    vehicleRegNumber = "Registration Number",
    myVehicles = "My Vehicles",
    appInformation = "App Information",
    backupAndRestore = "Backup & Restore",
    savePreferences = "SAVE PREFERENCES",

    fuelType = "Fuel Type",
    mileage = "Mileage (KM/L)",
    rangePerCharge = "Range (KM/Charge)",
    chargingCost = "Charging Cost (₹/kWh)",
    fuelPrice = "Fuel Price (₹/L)",
    odometerReading = "Odometer KM",
    currentOdometer = "Current Odometer",
    litres = "Litres",
    unitsKwh = "kWh / Units",

    remindersAndPasses = "Reminders & Passes",
    serviceHistory = "Service History",
    maintenanceCost = "Maintenance Cost",
    upcomingReminders = "Upcoming Reminders",
    defaultVehicle = "DEFAULT",

    vehicleBike = "Bike",
    vehicleScooty = "Scooty",
    vehicleAuto = "Auto",
    vehicleCar = "Car",
    vehicleEv = "EV (Electric)",

    engineOil = "🛢 Engine Oil",
    generalService = "🔧 General Service",
    tyreChange = "🛞 Tyre Change",
    brakePads = "🛑 Brake Pads",
    batteryCheck = "🔋 Battery Check",
    vehicleWash = "🧽 Vehicle Wash",
    permitRenewal = "📄 Permit Renewal",
    fitnessTest = "📋 Fitness Test",
    acService = "❄️ AC Service",
    chainService = "⛓ Chain Service",
    chargerCheck = "🔌 Charger Check"
)

val HindiStrings = AppStrings(
    navHome = "मुख्य पृष्ठ",
    navEarnings = "कमाई",
    navExpenses = "खर्च",
    navAnalytics = "विश्लेषण",
    navProfile = "प्रोफ़ाइल",

    onDuty = "ड्यूटी पर",
    offDuty = "ड्यूटी समाप्त",
    startDuty = "ड्यूटी शुरू करें",
    endDuty = "ड्यूटी समाप्त करें",
    shiftName = "शिफ्ट",
    targetGoal = "दैनिक लक्ष्य",

    todaysEarnings = "आज की कमाई",
    todaysDistance = "आज की दूरी",
    netProfit = "शुद्ध लाभ",
    quickActions = "त्वरित कार्य",
    recentActivity = "हाल के लेन-देन",
    vehicleCare = "वाहन देखभाल और फ़्लीट",

    logEarning = "कमाई जोड़ें",
    logExpense = "खर्च जोड़ें",
    logFuel = "ईंधन भरें",
    logCharging = "चार्ज लॉग करें",
    addVehicle = "वाहन जोड़ें",
    addReminder = "रिमाइंडर जोड़ें",
    addMaintenance = "सर्विस लॉग करें",
    save = "सहेजें",
    cancel = "रद्द करें",
    close = "बंद करें",
    edit = "संपादन",
    delete = "हटाएं",
    confirm = "पुष्टि करें",

    settings = "सेटिंग्स",
    appSettings = "ऐप और राइडर सेटिंग्स",
    language = "भाषा",
    selectLanguage = "भाषा चुनें",
    riderName = "राइडर / कार्यकर्ता नाम",
    vehicleModel = "वाहन मॉडल",
    vehicleRegNumber = "पंजीकरण संख्या",
    myVehicles = "मेरे वाहन",
    appInformation = "ऐप जानकारी",
    backupAndRestore = "बैकअप और पुनर्प्राप्ति",
    savePreferences = "वरीयताएं सहेजें",

    fuelType = "ईंधन प्रकार",
    mileage = "माइलेज (किमी/लीटर)",
    rangePerCharge = "रेंज (किमी/चार्ज)",
    chargingCost = "चार्जिंग लागत (₹/यूनिट)",
    fuelPrice = "ईंधन मूल्य (₹/लीटर)",
    odometerReading = "ओडोमीटर किमी",
    currentOdometer = "वर्तमान ओडोमीटर",
    litres = "लीटर",
    unitsKwh = "यूनिट / kWh",

    remindersAndPasses = "रिमाइंडर्स और पास",
    serviceHistory = "सर्विस इतिहास",
    maintenanceCost = "रखरखाव लागत",
    upcomingReminders = "आगामी रिमाइंडर्स",
    defaultVehicle = "मुख्य",

    vehicleBike = "बाइक",
    vehicleScooty = "स्कूटी",
    vehicleAuto = "ऑटो",
    vehicleCar = "कार",
    vehicleEv = "ईवी (इलेक्ट्रिक)",

    engineOil = "🛢 इंजन ऑयल",
    generalService = "🔧 सामान्य सर्विस",
    tyreChange = "🛞 टायर बदलना",
    brakePads = "🛑 ब्रेक पैड",
    batteryCheck = "🔋 बैटरी जांच",
    vehicleWash = "🧽 वाहन धुलाई",
    permitRenewal = "📄 परमिट नवीनीकरण",
    fitnessTest = "📋 फिटनेस टेस्ट",
    acService = "❄️ एसी सर्विस",
    chainService = "⛓ चेन सर्विस",
    chargerCheck = "🔌 चार्जर जांच"
)

val OdiaStrings = AppStrings(
    navHome = "ମୁଖ୍ୟ ପୃଷ୍ଠା",
    navEarnings = "ଆୟ",
    navExpenses = "ଖର୍ଚ୍ଚ",
    navAnalytics = "ବିଶ୍ଳେଷଣ",
    navProfile = "ପ୍ରୋଫାଇଲ୍",

    onDuty = "ଡିଉଟିରେ ଅଛନ୍ତି",
    offDuty = "ଡିଉଟି ବନ୍ଦ",
    startDuty = "ଡିଉଟି ଆରମ୍ଭ କରନ୍ତୁ",
    endDuty = "ଡିଉଟି ଶେଷ କରନ୍ତୁ",
    shiftName = "ଶିଫ୍ଟ",
    targetGoal = "ଦୈନିକ ଲକ୍ଷ୍ୟ",

    todaysEarnings = "ଆଜିର ରୋଜଗାର",
    todaysDistance = "ଆଜିର ଦୂରତା",
    netProfit = "ନିଟ୍ ଲାଭ",
    quickActions = "ଦ୍ରୁତ କାର୍ଯ୍ୟ",
    recentActivity = "ସମ୍ପ୍ରତି କାରବାର",
    vehicleCare = "ଗାଡି ଯତ୍ନ ଓ ରକ୍ଷଣାବେକ୍ଷଣ",

    logEarning = "ଆୟ ଯୋଡନ୍ତୁ",
    logExpense = "ଖର୍ଚ୍ଚ ଯୋଡନ୍ତୁ",
    logFuel = "ଇନ୍ଧନ ପୁରାନ୍ତୁ",
    logCharging = "ଚାର୍ଜ ଲଗ୍ କରନ୍ତୁ",
    addVehicle = "ଗାଡି ଯୋଡନ୍ତୁ",
    addReminder = "ରିମାଇଣ୍ଡର ଯୋଡନ୍ତୁ",
    addMaintenance = "ସର୍ଭିସ୍ ଲଗ୍ କରନ୍ତୁ",
    save = "ସଂରକ୍ଷଣ କରନ୍ତୁ",
    cancel = "ରଦ୍ଦ କରନ୍ତୁ",
    close = "ବନ୍ଦ କରନ୍ତୁ",
    edit = "ସମ୍ପାଦନା",
    delete = "ଲିଭାନ୍ତୁ",
    confirm = "ନିଶ୍ଚିତ କରନ୍ତୁ",

    settings = "ସେଟିଂସ",
    appSettings = "ଆପ୍ ଓ ରାଇଡର୍ ସେଟିଂସ",
    language = "ଭାଷା",
    selectLanguage = "ଭାଷା ବାଛନ୍ତୁ",
    riderName = "ରାଇଡର୍ / କର୍ମଚାରୀ ନାମ",
    vehicleModel = "ଗାଡି ମଡେଲ୍",
    vehicleRegNumber = "ଗାଡି ନମ୍ବର",
    myVehicles = "ମୋର ଗାଡିଗୁଡିକ",
    appInformation = "ଆପ୍ ସୂଚନା",
    backupAndRestore = "ବ୍ୟାକଅପ୍ ଓ ପୁନରୁଦ୍ଧାର",
    savePreferences = "ସଂରକ୍ଷଣ କରନ୍ତୁ",

    fuelType = "ଇନ୍ଧନ ପ୍ରକାର",
    mileage = "ମାଇଲେଜ୍ (କିମି/ଲିଟର)",
    rangePerCharge = "ରେଞ୍ଜ (କିମି/ଚାର୍ଜ)",
    chargingCost = "ଚାର୍ଜିଂ ଖର୍ଚ୍ଚ (₹/ୟୁନିଟ୍)",
    fuelPrice = "ଇନ୍ଧନ ଦର (₹/ଲିଟର)",
    odometerReading = "ଓଡୋମିଟର କିମି",
    currentOdometer = "ବର୍ତ୍ତମାନ ଓଡୋମିଟର",
    litres = "ଲିଟର",
    unitsKwh = "ୟୁନିଟ୍ / kWh",

    remindersAndPasses = "ରିମାଇଣ୍ଡର ଓ ପାସ୍",
    serviceHistory = "ସର୍ଭିସ୍ ଇତିହାସ",
    maintenanceCost = "ରକ୍ଷଣାବେକ୍ଷଣ ଖର୍ଚ୍ଚ",
    upcomingReminders = "ଆଗାମୀ ରିମାଇଣ୍ଡର",
    defaultVehicle = "ମୁଖ୍ୟ",

    vehicleBike = "ବାଇକ୍",
    vehicleScooty = "ସ୍କୁଟି",
    vehicleAuto = "ଅଟୋ",
    vehicleCar = "କାର୍",
    vehicleEv = "ଇଭି (ଇଲେକ୍ଟ୍ରିକ୍)",

    engineOil = "🛢 ଇଞ୍ଜିନ୍ ଅଏଲ୍",
    generalService = "🔧 ସାଧାରଣ ସର୍ଭିସ୍",
    tyreChange = "🛞 ଟାୟାର ବଦଳ",
    brakePads = "🛑 ବ୍ରେକ୍ ପ୍ୟାଡ୍",
    batteryCheck = "🔋 ବ୍ୟାଟେରୀ ଯାଞ୍ଚ",
    vehicleWash = "🧽 ଗାଡି ସଫା/ଧୋଇବା",
    permitRenewal = "📄 ପରମିଟ୍ ନବୀକରଣ",
    fitnessTest = "📋 ଫିଟନେସ୍ ଟେଷ୍ଟ",
    acService = "❄️ ଏସି ସର୍ଭିସ୍",
    chainService = "⛓ ଚେନ୍ ସର୍ଭିସ୍",
    chargerCheck = "🔌 ଚାର୍ଜର ଯାଞ୍ଚ"
)

fun getAppStrings(language: AppLanguage): AppStrings {
    return when (language) {
        AppLanguage.ENGLISH -> EnglishStrings
        AppLanguage.HINDI -> HindiStrings
        AppLanguage.ODIA -> OdiaStrings
    }
}

val LocalAppLanguage = compositionLocalOf { AppLanguage.ENGLISH }
val LocalAppStrings = compositionLocalOf { EnglishStrings }
