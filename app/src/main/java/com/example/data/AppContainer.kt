package com.example.data

import android.content.Context

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: PlaygroundDatabase = PlaygroundDatabase.getInstance(appContext)
    val prefsStore: UserPrefsStore = UserPrefsStore(appContext)
    val repository: PlaygroundRepository = PlaygroundRepository(appContext, database, prefsStore)
}
