package ander.somnus.wear

import android.app.Application
import ander.somnus.wear.data.SettingsRepository

/**
 * Clase de Aplicación personalizada para Somnus.
 * Se usa para inicializar componentes singleton, como nuestro Repositorio.
 */
class SomnusApplication : Application() {

    // Creamos una instancia 'lazy' (perezosa) del repositorio.
    // Solo se creará una vez, la primera vez que se acceda a ella.
    // Esto es una forma simple y efectiva de inyección de dependencias.
    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(this)
    }

    override fun onCreate() {
        super.onCreate()
        // Aquí podríamos inicializar otras cosas si fuera necesario
    }
}