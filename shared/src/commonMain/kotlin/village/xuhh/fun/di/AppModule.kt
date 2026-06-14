package village.xuhh.`fun`.di

import village.xuhh.`fun`.api.*
import village.xuhh.`fun`.viewmodel.AuthViewModel
import village.xuhh.`fun`.viewmodel.HomeViewModel
import village.xuhh.`fun`.viewmodel.CartViewModel
import village.xuhh.`fun`.viewmodel.OrderViewModel
import village.xuhh.`fun`.viewmodel.AddressViewModel
import village.xuhh.`fun`.viewmodel.ProfileViewModel
import org.koin.core.module.Module
import org.koin.dsl.module

val appModule: Module = module {
    // Storage & TokenManager
    single { TokenStorage() }
    single { TokenManager(get()) }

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
    single { ActivityRegistrationApi(get()) }
    single { ChatApi(get()) }
    single { DiseaseApi(get()) }
    single { CartApi(get()) }
    single { OrderApi(get()) }
    single { AddressApi(get()) }

    // ViewModels
    factory { AuthViewModel(get(), get()) }
    factory { HomeViewModel(get()) }
    factory { CartViewModel(get()) }
    factory { OrderViewModel(get()) }
    factory { AddressViewModel(get()) }
    factory { ProfileViewModel(get(), get()) }
}
