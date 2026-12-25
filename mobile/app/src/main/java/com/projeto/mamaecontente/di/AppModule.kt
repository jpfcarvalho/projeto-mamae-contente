package com.projeto.mamaecontente.di

import com.projeto.mamaecontente.BuildConfig
import com.projeto.mamaecontente.data.remote.AdminApiService
import com.projeto.mamaecontente.data.remote.ArtesanatoApiService
import com.projeto.mamaecontente.data.remote.CaixaApiService
import com.projeto.mamaecontente.data.remote.VendaApiService
import com.projeto.mamaecontente.data.remote.DoacaoApiService
import com.projeto.mamaecontente.data.remote.DoacaoFinanceiraApiService
import com.projeto.mamaecontente.data.remote.EventoBazarApiService
import com.projeto.mamaecontente.data.remote.GestanteApiService
import com.projeto.mamaecontente.data.remote.KitApiService
import com.projeto.mamaecontente.data.remote.UploadApiService
import com.projeto.mamaecontente.data.repository.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.projeto.mamaecontente.network.AuthInterceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor())
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideArtesanatoApiService(retrofit: Retrofit): ArtesanatoApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeArtesanatoApiService()
        } else {
            retrofit.create(ArtesanatoApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideDoacaoApiService(retrofit: Retrofit): DoacaoApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeDoacaoApiService()
        } else {
            retrofit.create(DoacaoApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideEventoBazarApiService(retrofit: Retrofit): EventoBazarApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeEventoBazarApiService()
        } else {
            retrofit.create(EventoBazarApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideUploadApiService(retrofit: Retrofit): UploadApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeUploadApiService()
        } else {
            retrofit.create(UploadApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideArtesanatoRepository(apiService: ArtesanatoApiService): ArtesanatoRepository {
        return ArtesanatoRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideItemDoacaoRepository(apiService: DoacaoApiService): ItemDoacaoRepository {
        return ItemDoacaoRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideImageUploadRepository(apiService: UploadApiService): ImageUploadRepository {
        return ImageUploadRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideBazarRepository(apiService: EventoBazarApiService): BazarRepository {
        return BazarRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideCaixaApiService(retrofit: Retrofit): CaixaApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeCaixaApiService()
        } else {
            retrofit.create(CaixaApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideDoacaoFinanceiraApiService(retrofit: Retrofit): DoacaoFinanceiraApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeDoacaoFinanceiraApiService()
        } else {
            retrofit.create(DoacaoFinanceiraApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideVendaApiService(retrofit: Retrofit): VendaApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeVendaApiService()
        } else {
            retrofit.create(VendaApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideAdminApiService(retrofit: Retrofit): AdminApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeAdminApiService()
        } else {
            retrofit.create(AdminApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideGestanteApiService(retrofit: Retrofit): GestanteApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeGestanteApiService()
        } else {
            retrofit.create(GestanteApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideKitApiService(retrofit: Retrofit): KitApiService {
        return if (BuildConfig.USE_MOCK) {
            com.projeto.mamaecontente.data.remote.fake.FakeKitApiService()
        } else {
            retrofit.create(KitApiService::class.java)
        }
    }

    @Provides
    @Singleton
    fun provideCaixaRepository(apiService: CaixaApiService): CaixaRepository {
        return CaixaRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideDoacaoFinanceiraRepository(apiService: DoacaoFinanceiraApiService): DoacaoFinanceiraRepository {
        return DoacaoFinanceiraRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideVendaRepository(apiService: VendaApiService): VendaRepository {
        return VendaRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideAdminRepository(apiService: AdminApiService): AdminRepository {
        return AdminRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideGestanteRepository(apiService: GestanteApiService): GestanteRepository {
        return GestanteRepositoryImpl(apiService)
    }

    @Provides
    @Singleton
    fun provideKitRepository(apiService: KitApiService): KitRepository {
        return KitRepositoryImpl(apiService)
    }
}

