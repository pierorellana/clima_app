package com.viamatica.climaapp.env.config

object Environment {

    const val DEV = "DEV"
    const val QA = "QA"
    const val PROD = "PROD"

    var config: BaseConfig = DevConfig
        private set

    fun initConfig(environment: String) {
        config = getConfig(environment)
    }

    private fun getConfig(environment: String): BaseConfig {
        return when (environment.uppercase()) {
            QA -> QaConfig
            PROD -> ProdConfig
            else -> DevConfig
        }
    }
}