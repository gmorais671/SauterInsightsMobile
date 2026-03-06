package com.sauter.insights.di

import com.sauter.insights.data.remote.AlphaVantageApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://www.alphavantage.co/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAlphaVantageApi(retrofit: Retrofit): AlphaVantageApi {
        return retrofit.create(AlphaVantageApi::class.java)
    }
}

/*
@Module e @InstallIn: Dizem ao Hilt que este objeto provê dependências que devem durar enquanto o App estiver vivo (SingletonComponent).
@Provides: Ensina o Hilt a criar objetos que não são classes nossas (como o Retrofit, que vem de uma biblioteca externa).
@Singleton: Garante que o app use a mesma instância do Retrofit e da API em todo lugar, economizando memória e recursos.
 */