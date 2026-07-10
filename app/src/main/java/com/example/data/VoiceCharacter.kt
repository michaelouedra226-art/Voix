package com.example.data

data class VoiceCharacter(
    val name: String,
    val gender: String, // "Féminine", "Masculine", "Neutre"
    val description: String
) {
    val genderColorHex: Long
        get() = when (gender) {
            "Féminine" -> 0xFFEC4899 // Pink-500
            "Masculine" -> 0xFF3B82F6 // Blue-500
            else -> 0xFF10B981 // Emerald-500
        }
}

object VoiceData {
    val voices = listOf(
        VoiceCharacter("Kore", "Féminine", "Voix chaleureuse, posée, style livre audio."),
        VoiceCharacter("Zephyr", "Neutre", "Voix aérienne, calme et subtile."),
        VoiceCharacter("Fenrir", "Masculine", "Voix grave, puissante et narrative."),
        VoiceCharacter("Leda", "Féminine", "Voix douce, mélodieuse et apaisante."),
        VoiceCharacter("Aeolus", "Masculine", "Voix dynamique, claire et articulée."),
        VoiceCharacter("Puck", "Neutre", "Voix espiègle, vive et enjouée."),
        VoiceCharacter("Charon", "Masculine", "Voix sombre, profonde et mystérieuse."),
        VoiceCharacter("Terra", "Féminine", "Voix terrestre, naturelle et rassurante."),
        VoiceCharacter("Helios", "Masculine", "Voix radieuse, chaleureuse et lumineuse."),
        VoiceCharacter("Selene", "Féminine", "Voix mystique, nocturne et poétique."),
        VoiceCharacter("Orion", "Masculine", "Voix d'aventurier, héroïque et confiante."),
        VoiceCharacter("Aura", "Féminine", "Voix subtile, légère et éthérée."),
        VoiceCharacter("Hermes", "Neutre", "Voix rapide, persuasive et commerciale."),
        VoiceCharacter("Atlas", "Masculine", "Voix robuste, sage et posée."),
        VoiceCharacter("Freya", "Féminine", "Voix royale, déterminée et confiante."),
        VoiceCharacter("Loki", "Neutre", "Voix malicieuse, changeante et théâtrale."),
        VoiceCharacter("Odin", "Masculine", "Voix d'ancien, faisant autorité et solennelle."),
        VoiceCharacter("Juno", "Féminine", "Voix maternelle, douce et protectrice."),
        VoiceCharacter("Titan", "Masculine", "Voix colossale, résonnante et théâtrale."),
        VoiceCharacter("Iris", "Féminine", "Voix joyeuse, pétillante et colorée."),
        VoiceCharacter("Chronos", "Masculine", "Voix du temps, lente et pondérée."),
        VoiceCharacter("Muse", "Féminine", "Voix inspirante, artistique et lyrique."),
        VoiceCharacter("Nyx", "Neutre", "Voix murmurée de la nuit, douce et intime."),
        VoiceCharacter("Astra", "Féminine", "Voix stellaire, claire et futuriste."),
        VoiceCharacter("Apollo", "Masculine", "Voix artistique, chantante et mélodieuse."),
        VoiceCharacter("Hestia", "Féminine", "Voix intime du foyer, réconfortante."),
        VoiceCharacter("Triton", "Masculine", "Voix aquatique, fluide et profonde."),
        VoiceCharacter("Gaia", "Féminine", "Voix mère de la nature, harmonieuse."),
        VoiceCharacter("Janus", "Neutre", "Voix double, équilibrée et réfléchie."),
        VoiceCharacter("Echo", "Féminine", "Voix douce avec une légère résonance.")
    )
}
