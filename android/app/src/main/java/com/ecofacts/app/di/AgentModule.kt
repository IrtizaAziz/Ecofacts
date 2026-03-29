package com.ecofacts.app.di

import com.ecofacts.app.BuildConfig
import com.ecofacts.app.agents.CuratorAgent
import com.ecofacts.app.agents.VisionAgent
import com.google.ai.client.generativeai.GenerativeModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

/**
 * Hilt module for providing AI Agent dependencies.
 * @author Irtiza Aziz
 * @author Irtiza Aziz
 */
@Module
@InstallIn(SingletonComponent::class)
object AgentModule {

    @Provides
    @Singleton
    fun provideVisionAgent(client: com.ecofacts.app.data.remote.WaterfallGeminiClient): VisionAgent {
        return VisionAgent(client)
    }

    @Provides
    @Singleton
    fun provideCuratorAgent(client: com.ecofacts.app.data.remote.WaterfallGeminiClient): CuratorAgent {
        return CuratorAgent(client)
    }
}
