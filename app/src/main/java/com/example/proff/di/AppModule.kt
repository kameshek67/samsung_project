package com.example.proff.di

import com.example.proff.data.repository.AuthRepositoryImpl
import com.example.proff.data.repository.FeedRepositoryImpl
import com.example.proff.data.repository.SurveyRepositoryImpl
import com.example.proff.domain.repository.AuthRepository
import com.example.proff.domain.repository.FeedRepository
import com.example.proff.domain.repository.SurveyRepository
import com.example.proff.domain.usecase.GetFeedItemsUseCase
import com.example.proff.domain.usecase.GetSurveysUseCase
import com.example.proff.domain.usecase.GetTestDetailUseCase
import com.example.proff.domain.usecase.SubmitTestUseCase
import com.example.proff.presentation.screens.FeedViewModel
import com.example.proff.presentation.screens.SurveysViewModel
import com.example.proff.presentation.screens.auth.AuthViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

import com.example.proff.data.local.TokenManager
import com.example.proff.data.remote.AuthInterceptor
import com.example.proff.data.remote.ProffApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object AppModule {
    private const val BASE_URL = "https://api.proff.ssrit.xyz/"

    private val networkModule = module {
        single { TokenManager(get()) }
        
        single { AuthInterceptor(get()) }

        single {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            val builder = OkHttpClient.Builder()
                .addInterceptor(logging)
                .addInterceptor(get<AuthInterceptor>())

            try {
                val trustAllCerts = arrayOf<javax.net.ssl.TrustManager>(
                    object : javax.net.ssl.X509TrustManager {
                        override fun checkClientTrusted(chain: Array<out java.security.cert.X509Certificate>?, authType: String?) {}
                        override fun checkServerTrusted(chain: Array<out java.security.cert.X509Certificate>?, authType: String?) {}
                        override fun getAcceptedIssuers(): Array<java.security.cert.X509Certificate> = arrayOf()
                    }
                )
                val sslContext = javax.net.ssl.SSLContext.getInstance("SSL")
                sslContext.init(null, trustAllCerts, java.security.SecureRandom())
                builder.sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as javax.net.ssl.X509TrustManager)
                builder.hostnameVerifier { _, _ -> true }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            builder.build()
        }

        single {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(get())
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ProffApi::class.java)
        }
    }

    private val repositoryModule = module {
        single<AuthRepository> { AuthRepositoryImpl(get(), get()) }
        single<FeedRepository> { FeedRepositoryImpl(get()) }
        single<SurveyRepository> { SurveyRepositoryImpl(get()) }
    }

    private val useCaseModule = module {
        factory { GetFeedItemsUseCase(get()) }
        factory { GetSurveysUseCase(get()) }
        factory { GetTestDetailUseCase(get()) }
        factory { SubmitTestUseCase(get()) }
    }

    private val viewModelModule = module {
        viewModel { FeedViewModel(get()) }
        viewModel { SurveysViewModel(get(), get(), get()) }
        viewModel { AuthViewModel(get()) }
    }

    val modules = listOf(networkModule, repositoryModule, useCaseModule, viewModelModule)
}
