package np.com.aadarshabashyal.yourhomelab.core.database.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import np.com.aadarshabashyal.yourhomelab.core.database.HomeLabDatabase
import np.com.aadarshabashyal.yourhomelab.core.database.dao.*
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideHomeLabDatabase(@ApplicationContext context: Context): HomeLabDatabase {
        return Room.databaseBuilder(
            context,
            HomeLabDatabase::class.java,
            "your_home_lab.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides fun provideNetworkDao(db: HomeLabDatabase): NetworkDao = db.networkDao()
    @Provides fun provideDeviceNodeDao(db: HomeLabDatabase): DeviceNodeDao = db.deviceNodeDao()
    @Provides fun provideFileStorageDao(db: HomeLabDatabase): FileStorageDao = db.fileStorageDao()
    @Provides fun provideTransferDao(db: HomeLabDatabase): TransferDao = db.transferDao()
    @Provides fun provideMessagingDao(db: HomeLabDatabase): MessagingDao = db.messagingDao()
    @Provides fun provideMonitoringDao(db: HomeLabDatabase): MonitoringDao = db.monitoringDao()
    @Provides fun provideNotificationAndSecurityDao(db: HomeLabDatabase): NotificationAndSecurityDao = db.notificationAndSecurityDao()
}
