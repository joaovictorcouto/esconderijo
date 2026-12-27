package br.com.esconderijo.app

import android.app.Application
import br.com.esconderijo.app.data.EsconderijoRepository
import br.com.esconderijo.app.data.local.EsconderijoDatabase

class EsconderijoApp : Application() {
    val database: EsconderijoDatabase by lazy {
        EsconderijoDatabase.getInstance(this)
    }

    val repository: EsconderijoRepository by lazy {
        EsconderijoRepository(database)
    }
}
