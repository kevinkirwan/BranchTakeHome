package com.kevinkirwansoftware.branchtakehome.di

import com.kevinkirwansoftware.branchtakehome.data.repository.DefaultTodoRepository
import com.kevinkirwansoftware.branchtakehome.data.repository.TodoRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindTodoRepository(impl: DefaultTodoRepository): TodoRepository
}
