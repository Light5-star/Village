package village.xuhh.`fun`.di

import village.xuhh.`fun`.api.*
import village.xuhh.`fun`.viewmodel.AuthViewModel
import village.xuhh.`fun`.viewmodel.HomeViewModel
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {
    // TokenManager
    single { TokenManager() }

    // HTTP Client
    single { HttpClientFactory(get()).create() }

    // API Services
    single { AuthApi(get()) }
    single { HomeApi(get()) }
    single { AttractionApi(get()) }
    single { ProductApi(get()) }
    single { NewsApi(get()) }
    single { ForumApi(get()) }
    single { ActivityApi(get()) }

    // ViewModels
    factory { AuthViewModel(get(), get()) }
    factory { HomeViewModel(get()) }
}
