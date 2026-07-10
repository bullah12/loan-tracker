package com.squared.ledger.data.repository;

import android.content.Context;
import com.squared.ledger.data.local.dao.ContactDao;
import com.squared.ledger.data.local.dao.TransactionDao;
import com.squared.ledger.data.remote.LedgerSyncService;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;
import kotlinx.coroutines.CoroutineScope;

@ScopeMetadata("javax.inject.Singleton")
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava",
    "cast",
    "deprecation"
})
public final class LedgerRepository_Factory implements Factory<LedgerRepository> {
  private final Provider<ContactDao> contactDaoProvider;

  private final Provider<TransactionDao> transactionDaoProvider;

  private final Provider<LedgerSyncService> syncProvider;

  private final Provider<CoroutineScope> appScopeProvider;

  private final Provider<Context> contextProvider;

  public LedgerRepository_Factory(Provider<ContactDao> contactDaoProvider,
      Provider<TransactionDao> transactionDaoProvider, Provider<LedgerSyncService> syncProvider,
      Provider<CoroutineScope> appScopeProvider, Provider<Context> contextProvider) {
    this.contactDaoProvider = contactDaoProvider;
    this.transactionDaoProvider = transactionDaoProvider;
    this.syncProvider = syncProvider;
    this.appScopeProvider = appScopeProvider;
    this.contextProvider = contextProvider;
  }

  @Override
  public LedgerRepository get() {
    return newInstance(contactDaoProvider.get(), transactionDaoProvider.get(), syncProvider.get(), appScopeProvider.get(), contextProvider.get());
  }

  public static LedgerRepository_Factory create(Provider<ContactDao> contactDaoProvider,
      Provider<TransactionDao> transactionDaoProvider, Provider<LedgerSyncService> syncProvider,
      Provider<CoroutineScope> appScopeProvider, Provider<Context> contextProvider) {
    return new LedgerRepository_Factory(contactDaoProvider, transactionDaoProvider, syncProvider, appScopeProvider, contextProvider);
  }

  public static LedgerRepository newInstance(ContactDao contactDao, TransactionDao transactionDao,
      LedgerSyncService sync, CoroutineScope appScope, Context context) {
    return new LedgerRepository(contactDao, transactionDao, sync, appScope, context);
  }
}
