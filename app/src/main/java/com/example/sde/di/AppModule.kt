package com.example.sde.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * وحدة الحقن الرئيسية. ستُضاف إليها قواعد البيانات والمحركات في المراحل اللاحقة.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule
