package com.ekhtiary.app

/** Simple in-app translation so the language can be switched instantly (Arabic / English). */
class Str(private val ar: Boolean) {
    private fun t(en: String, arabic: String) = if (ar) arabic else en

    val appName = t("Ekhtiary", "اختياري")
    val back = t("Back", "رجوع")
    val home = t("Laptops", "الأجهزة")
    val compare = t("Compare", "المقارنة")
    val searchHint = t("Search by brand or model", "ابحث باسم الشركة أو الموديل")
    val noResults = t("No laptops match your search.", "لا توجد أجهزة مطابقة للبحث.")
    val addCompare = t("Add to compare", "أضف للمقارنة")
    val removeCompare = t("Remove", "إزالة")
    val compareEmpty = t(
        "Pick two or more laptops from the list to compare them here.",
        "اختر جهازين أو أكثر من القائمة لمقارنتهم هنا."
    )
    val price = t("Price", "السعر")
    val cpu = t("Processor", "المعالج")
    val ram = t("RAM", "الرام")
    val storage = t("Storage", "التخزين")
    val gpu = t("Graphics", "كارت الشاشة")
    val display = t("Display", "الشاشة")
    val currency = t("EGP", "ج.م")
    val specs = t("Specifications", "المواصفات")
    val buyFrom = t("Where to buy (demo links)", "أماكن الشراء (روابط تجريبية)")
    val demoLink = t("Demo link – add a real product URL", "رابط تجريبي – أضف رابط منتج حقيقي")
    val reviews = t("Reviews", "التقييمات")
    val noReviews = t("No reviews yet. Be the first!", "لا توجد تقييمات بعد. كن أول من يقيّم!")
    val addReview = t("Add your review", "أضف تقييمك")
    val yourName = t("Your name", "اسمك")
    val yourComment = t("Your comment", "تعليقك")
    val yourRating = t("Your rating (1-5)", "تقييمك (من 1 إلى 5)")
    val submit = t("Save review", "حفظ التقييم")
    val anonymous = t("Anonymous", "مجهول")
    val average = t("Average", "المتوسط")
    val demoNote = t(
        "Sample data – prices and specs are for demonstration only.",
        "بيانات تجريبية – الأسعار والمواصفات للعرض فقط."
    )
    fun selectedCount(n: Int) = t("$n selected", "تم اختيار $n")

    val tagline = t("Compare. Choose. Buy with confidence.", "قارن. اختر. اشترِ بثقة.")
    val loginTitle = t("Login", "تسجيل الدخول")
    val username = t("Username", "اسم المستخدم")
    val password = t("Password", "كلمة المرور")
    val loginBtn = t("Login", "دخول")
    val wrongCreds = t("Wrong username or password.", "اسم المستخدم أو كلمة المرور غير صحيحة.")
    val logout = t("Logout", "خروج")
    val rateApp = t("Rate us", "قيّمنا")
    val feedbackTitle = t("Rate this project", "قيّم المشروع")
    val feedbackName = t("Your name", "اسمك")
    val deviceType = t("Your device type (e.g. Samsung A54)", "نوع جهازك (مثال: Samsung A54)")
    val feedbackRating = t("Your rating out of 5", "تقييمك من 5")
    val feedbackSubmit = t("Send rating", "إرسال التقييم")
    val thanks = t("Thank you for your rating!", "شكراً على تقييمك!")
    val allFeedback = t("Ratings received", "التقييمات المستلمة")
    val noFeedback = t("No ratings yet.", "لا توجد تقييمات بعد.")
}
