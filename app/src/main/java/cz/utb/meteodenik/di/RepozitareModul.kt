package cz.utb.meteodenik.di

import cz.utb.meteodenik.data.MestaRepository
import cz.utb.meteodenik.data.MestaRepositoryImpl
import cz.utb.meteodenik.data.MeteoApi
import cz.utb.meteodenik.data.MeteoRepository
import cz.utb.meteodenik.data.MeteoRepositoryImpl
import cz.utb.meteodenik.data.Sit
import cz.utb.meteodenik.data.db.MestoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepozitareModul {

    @Provides
    @Singleton
    fun meteoApi(): MeteoApi = Sit.meteoApi

    @Provides
    @Singleton
    fun meteoRepository(api: MeteoApi): MeteoRepository = MeteoRepositoryImpl(api)

    @Provides
    @Singleton
    fun mestaRepository(dao: MestoDao): MestaRepository = MestaRepositoryImpl(dao)
}