package com.turkoglu.ezanvaktiapp.di

import com.turkoglu.ezanvaktiapp.data.local.AppDatabase
import com.turkoglu.ezanvaktiapp.data.local.buildAppDatabase
import com.turkoglu.ezanvaktiapp.data.local.seed.DatabaseSeeder
import com.turkoglu.ezanvaktiapp.data.remote.KtorClient
import com.turkoglu.ezanvaktiapp.data.remote.PrayerApiService
import com.turkoglu.ezanvaktiapp.data.remote.QuranApiService
import com.turkoglu.ezanvaktiapp.data.repository.DailyReadingRepository
import com.turkoglu.ezanvaktiapp.data.repository.HadithRepositoryImpl
import com.turkoglu.ezanvaktiapp.data.repository.PrayerRepositoryImpl
import com.turkoglu.ezanvaktiapp.data.repository.PreferencesRepository
import com.turkoglu.ezanvaktiapp.data.repository.QuranRepositoryImpl
import com.turkoglu.ezanvaktiapp.data.repository.TefsirRepositoryImpl
import com.turkoglu.ezanvaktiapp.domain.repository.HadithRepository
import com.turkoglu.ezanvaktiapp.domain.repository.PrayerRepository
import com.turkoglu.ezanvaktiapp.domain.repository.QuranRepository
import com.turkoglu.ezanvaktiapp.domain.repository.TefsirRepository
import com.turkoglu.ezanvaktiapp.domain.usecase.GetDailyTefsirAndHadithUseCase
import com.turkoglu.ezanvaktiapp.domain.usecase.GetNextPrayerTimeUseCase
import com.turkoglu.ezanvaktiapp.ui.viewmodel.DailyReadingViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.HadithViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.HomeViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.QuranViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.SettingsViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.TefsirViewModel
import com.turkoglu.ezanvaktiapp.ui.viewmodel.TrackingViewModel
import io.ktor.client.HttpClient
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformModule: Module

val networkModule = module {
    single<HttpClient> {
        KtorClient.createHttpClient(engine = get(), enableLogging = false)
    }
    singleOf(::PrayerApiService)
    singleOf(::QuranApiService)
}

val databaseModule = module {
    single<AppDatabase> { buildAppDatabase(get()) }
    single { get<AppDatabase>().prayerDao() }
    single { get<AppDatabase>().quranDao() }
    single { get<AppDatabase>().tefsirDao() }
    single { get<AppDatabase>().hadithDao() }
    single { get<AppDatabase>().dailyReadingDao() }
    singleOf(::DatabaseSeeder)
}

val repositoryModule = module {
    singleOf(::PreferencesRepository)
    singleOf(::DailyReadingRepository)
    singleOf(::PrayerRepositoryImpl).bind<PrayerRepository>()
    singleOf(::QuranRepositoryImpl).bind<QuranRepository>()
    singleOf(::TefsirRepositoryImpl).bind<TefsirRepository>()
    singleOf(::HadithRepositoryImpl).bind<HadithRepository>()
    factoryOf(::GetNextPrayerTimeUseCase)
    factoryOf(::GetDailyTefsirAndHadithUseCase)
}

val viewModelModule = module {
    viewModelOf(::HomeViewModel)
    viewModelOf(::DailyReadingViewModel)
    viewModelOf(::QuranViewModel)
    viewModelOf(::TefsirViewModel)
    viewModelOf(::HadithViewModel)
    viewModelOf(::TrackingViewModel)
    viewModelOf(::SettingsViewModel)
}

fun appModules() = listOf(
    platformModule,
    networkModule,
    databaseModule,
    repositoryModule,
    viewModelModule
)

private var koinInitialized = false

fun initKoin(config: KoinAppDeclaration? = null) {
    if (koinInitialized) return
    koinInitialized = true
    startKoin {
        config?.invoke(this)
        modules(appModules())
    }
}

/**
 * Convenience overload with no default arguments for direct Swift/ObjC interop.
 */
fun initKoinIos() {
    initKoin(null)
}
