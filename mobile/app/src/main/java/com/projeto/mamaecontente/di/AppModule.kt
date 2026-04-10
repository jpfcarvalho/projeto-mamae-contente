package com.projeto.mamaecontente.di

import com.projeto.mamaecontente.BuildConfig
import com.projeto.mamaecontente.data.remote.FakeMamaeContenteApiService
import com.projeto.mamaecontente.data.remote.MamaeContenteApiService
import com.projeto.mamaecontente.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideApiService(retrofit: Retrofit): MamaeContenteApiService {
        return if (BuildConfig.USE_MOCK) {
            FakeMamaeContenteApiService()
        } else {
            retrofit.create(MamaeContenteApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideArtesanatoRepository(apiService: MamaeContenteApiService): ArtesanatoRepository {
        return ArtesanatoRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideItemDoacaoRepository(apiService: MamaeContenteApiService): ItemDoacaoRepository {
        return ItemDoacaoRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideImageUploadRepository(apiService: MamaeContenteApiService): ImageUploadRepository {
        return ImageUploadRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideBazarRepository(apiService: MamaeContenteApiService): BazarRepository {
        return BazarRepositoryImpl(apiService)
    }
}

