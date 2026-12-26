package com.projeto.mamaecontente.di

import android.content.Context
import androidx.room.Room
import com.google.gson.Gson
import com.projeto.mamaecontente.BuildConfig
import com.projeto.mamaecontente.data.local.AppDatabase
import com.projeto.mamaecontente.data.local.ArtesanatoCacheDao
import com.projeto.mamaecontente.data.local.EventoBazarCacheDao
import com.projeto.mamaecontente.data.local.LocalTransactionRunner
import com.projeto.mamaecontente.data.local.PendingVendaDao
import com.projeto.mamaecontente.data.local.RoomLocalTransactionRunner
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
import com.projeto.mamaecontente.data.sync.OfflineVendaSyncProcessor
import com.projeto.mamaecontente.data.sync.SyncScheduler
import com.projeto.mamaecontente.data.sync.WorkManagerSyncScheduler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import com.projeto.mamaecontente.network.AndroidNetworkMonitor
import com.projeto.mamaecontente.network.AuthInterceptor
import com.projeto.mamaecontente.network.NetworkMonitor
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
    fun provideRetrofit(okHttpClient: OkHttpClient, gson: Gson): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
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
    fun provideGson(): Gson = Gson()

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "mamae_contente_local.db")
            .addMigrations(AppDatabase.MIGRATION_1_2)
            .build()
    }

    @Provides
    @Singleton
    fun provideLocalTransactionRunner(database: AppDatabase): LocalTransactionRunner =
        RoomLocalTransactionRunner(database)

    @Provides
    fun provideArtesanatoCacheDao(database: AppDatabase): ArtesanatoCacheDao = database.artesanatoCacheDao()

    @Provides
    fun providePendingVendaDao(database: AppDatabase): PendingVendaDao = database.pendingVendaDao()

    @Provides
    fun provideEventoBazarCacheDao(database: AppDatabase): EventoBazarCacheDao = database.eventoBazarCacheDao()

    @Provides
    @Singleton
    fun provideSyncScheduler(impl: WorkManagerSyncScheduler): SyncScheduler = impl

    @Provides
    @Singleton
    fun provideNetworkMonitor(@ApplicationContext context: Context): NetworkMonitor =
        AndroidNetworkMonitor(context)

    @Provides
    @Singleton
    fun provideOfflineVendaRepository(
        pendingVendaDao: PendingVendaDao,
        artesanatoCacheDao: ArtesanatoCacheDao,
        transactionRunner: LocalTransactionRunner,
        syncScheduler: SyncScheduler,
        syncProcessor: OfflineVendaSyncProcessor,
        gson: Gson
    ): OfflineVendaRepository = OfflineVendaRepositoryImpl(
        pendingVendaDao, artesanatoCacheDao, transactionRunner, syncScheduler, syncProcessor, gson
    )

    @Provides
    @Singleton
    fun provideArtesanatoRepository(
        apiService: ArtesanatoApiService,
        cacheDao: ArtesanatoCacheDao,
        pendingVendaDao: PendingVendaDao,
        gson: Gson
    ): ArtesanatoRepository {
        return ArtesanatoRepositoryImpl(apiService, cacheDao, pendingVendaDao, gson)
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
    fun provideBazarRepository(
        apiService: EventoBazarApiService,
        pendingVendaDao: PendingVendaDao,
        artesanatoCacheDao: ArtesanatoCacheDao,
        eventoBazarCacheDao: EventoBazarCacheDao,
        transactionRunner: LocalTransactionRunner,
        syncScheduler: SyncScheduler,
        gson: Gson
    ): BazarRepository {
        return BazarRepositoryImpl(
            apiService, pendingVendaDao, artesanatoCacheDao, eventoBazarCacheDao, transactionRunner, syncScheduler, gson
        )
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

