package com.smartmuseum.wallpaperapp.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import com.google.gson.reflect.TypeToken
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableMap
import kotlinx.collections.immutable.toImmutableList
import kotlinx.collections.immutable.toImmutableMap
import java.lang.reflect.ParameterizedType
import java.lang.reflect.Type
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object JsonModule {

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder()
            .registerTypeHierarchyAdapter(
                ImmutableList::class.java,
                JsonDeserializer { json, typeOfT, context ->
                    val listType: Type = TypeToken.getParameterized(
                        List::class.java,
                        (typeOfT as ParameterizedType).actualTypeArguments[0]
                    ).type
                    val list: List<*> = context.deserialize(json, listType)
                    list.toImmutableList()
                }
            )
            .registerTypeHierarchyAdapter(
                ImmutableMap::class.java,
                JsonDeserializer { json, typeOfT, context ->
                    val args = (typeOfT as ParameterizedType).actualTypeArguments
                    val mapType: Type =
                        TypeToken.getParameterized(Map::class.java, args[0], args[1]).type
                    val map: Map<*, *> = context.deserialize(json, mapType)
                    map.toImmutableMap()
                }
            )
            .create()
    }
}
