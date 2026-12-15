package com.wizlabs.photofit.data

/** Passport photo sizes. Only countries whose own government page for photo requirements loads and states the size are kept (India, USA, UK, Canada); others were removed for the Play government-information policy. Users can copy and edit. */
object IdPresets {
    const val GROUP = "id"
    val group = PresetGroup(GROUP, "ID / Passport")

    /** Head height as a share of the photo height, used to auto-fit the face. */
    val headRatio = mapOf("id-us" to 0.6f, "id-uk" to 0.72f, "id-in-passport" to 0.7f, "id-canada" to 0.5f)

    private fun mm(id: String, name: String, w: Float, h: Float, bg: Bg, kbMax: Int? = null, dpi: Int = 300, px: IntSz? = null, hint: String? = null, url: String? = null) =
        Preset(id, GROUP, name, listOf(Part(PartKind.PHOTO, "Photo", SizeSpec(px = px, phys = w to h, unit = LenUnit.MM, dpi = dpi), null, kbMax,
            background = bg, hint = hint)), Confidence.MEDIUM, remarks = "Size from the official page linked above (checked 2026-12-15). Rules change: check it before you print or upload.", officialUrl = url)

    val all = listOf(
        mm("id-in-passport", "India passport (35 × 45 mm)", 35f, 45f, Bg.WHITE, hint = "White background, face 70-80 %", url = "https://www.passportindia.gov.in/psp/FaqApplicationForm"),
        mm("id-us", "USA passport / visa (2 × 2 in)", 51f, 51f, Bg.WHITE, kbMax = 240, px = IntSz(600, 600), hint = "600 × 600 px, under 240 KB for online", url = "https://travel.state.gov/content/travel/en/passports/how-apply/photos.html"),
        mm("id-uk", "UK passport / visa (35 × 45 mm)", 35f, 45f, Bg.LIGHT, url = "https://www.gov.uk/photos-for-passports"),
        mm("id-canada", "Canada passport / visa (50 × 70 mm)", 50f, 70f, Bg.WHITE, url = "https://www.canada.ca/en/immigration-refugees-citizenship/services/canadian-passports/photos.html"),
        mm("id-passport-in-std", "Passport size, India (3.5 × 4.5 cm)", 35f, 45f, Bg.WHITE, url = "https://www.passportindia.gov.in/psp/FaqApplicationForm"),
    )
}
