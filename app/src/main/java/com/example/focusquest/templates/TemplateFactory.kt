package com.example.focusquest.game.templates

class TemplateFactory {
    fun getTemplate(hobby: String): GameTemplate {
        return when (hobby) {
            "Soccer" -> SoccerTemplate()
            "Cooking" -> CookingTemplate()
            "Music" -> MusicTemplate()
            "Art" -> ArtTemplate()
            "Farming" -> FarmingTemplate()
            "Athletics" -> AthleticsTemplate()
            else -> SoccerTemplate()
        }
    }
}