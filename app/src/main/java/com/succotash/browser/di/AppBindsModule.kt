package com.succotash.browser.di

import com.succotash.browser.adblock.allowlist.AllowListModel
import com.succotash.browser.adblock.allowlist.SessionAllowListModel
import com.succotash.browser.adblock.source.HostsDataSourceProvider
import com.succotash.browser.adblock.source.PreferencesHostsDataSourceProvider
import com.succotash.browser.database.adblock.HostsDatabase
import com.succotash.browser.database.adblock.HostsRepository
import com.succotash.browser.database.allowlist.AdBlockAllowListDatabase
import com.succotash.browser.database.allowlist.AdBlockAllowListRepository
import com.succotash.browser.database.bookmark.BookmarkDatabase
import com.succotash.browser.database.bookmark.BookmarkRepository
import com.succotash.browser.database.downloads.DownloadsDatabase
import com.succotash.browser.database.downloads.DownloadsRepository
import com.succotash.browser.database.history.HistoryDatabase
import com.succotash.browser.database.history.HistoryRepository
import com.succotash.browser.download.DelegatingFileDownloader
import com.succotash.browser.download.FileDownloader
import com.succotash.browser.resources.DefaultNumberFormatter
import com.succotash.browser.resources.DefaultResourceProvider
import com.succotash.browser.resources.NumberFormatter
import com.succotash.browser.resources.ResourceProvider
import com.succotash.browser.settings.adblock.DefaultHostsFileUpdater
import com.succotash.browser.settings.adblock.HostsFileUpdater
import com.succotash.browser.settings.licenses.DefaultDependenciesRepository
import com.succotash.browser.settings.licenses.DependenciesRepository
import com.succotash.browser.settings.navigation.DefaultSettingsNavigator
import com.succotash.browser.settings.navigation.SettingsNavigator
import com.succotash.browser.ssl.SessionSslWarningPreferences
import com.succotash.browser.ssl.SslWarningPreferences
import com.succotash.browser.useragent.DefaultUserAgentProvider
import com.succotash.browser.useragent.UserAgentProvider
import dagger.Binds
import dagger.Module

/**
 * Dependency injection module used to bind implementations to interfaces.
 */
@Module
interface AppBindsModule {

    @Binds
    fun bindsBookmarkModel(bookmarkDatabase: BookmarkDatabase): BookmarkRepository

    @Binds
    fun bindsDownloadsModel(downloadsDatabase: DownloadsDatabase): DownloadsRepository

    @Binds
    fun bindsHistoryModel(historyDatabase: HistoryDatabase): HistoryRepository

    @Binds
    fun bindsAdBlockAllowListModel(adBlockAllowListDatabase: AdBlockAllowListDatabase): AdBlockAllowListRepository

    @Binds
    fun bindsAllowListModel(sessionAllowListModel: SessionAllowListModel): AllowListModel

    @Binds
    fun bindsSslWarningPreferences(sessionSslWarningPreferences: SessionSslWarningPreferences): SslWarningPreferences

    @Binds
    fun bindsHostsRepository(hostsDatabase: HostsDatabase): HostsRepository

    @Binds
    fun bindsHostsDataSourceProvider(preferencesHostsDataSourceProvider: PreferencesHostsDataSourceProvider): HostsDataSourceProvider

    @Binds
    fun bindsResourceProvider(defaultResourceProvider: DefaultResourceProvider): ResourceProvider

    @Binds
    fun bindsHostsFileUpdater(hostsFileUpdater: DefaultHostsFileUpdater): HostsFileUpdater

    @Binds
    fun bindsNumberFormatter(defaultNumberFormatter: DefaultNumberFormatter): NumberFormatter

    @Binds
    fun bindsFileDownloader(delegatingFileDownloader: DelegatingFileDownloader): FileDownloader

    @Binds
    fun bindsUserAgentProvider(defaultUserAgentProvider: DefaultUserAgentProvider): UserAgentProvider

    @Binds
    fun bindsSettingsNavigator(defaultSettingsNavigator: DefaultSettingsNavigator): SettingsNavigator

    @Binds
    fun bindsDependenciesRepository(defaultDependenciesRepository: DefaultDependenciesRepository): DependenciesRepository
}
