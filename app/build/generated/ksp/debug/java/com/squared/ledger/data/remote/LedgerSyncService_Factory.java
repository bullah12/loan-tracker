package com.squared.ledger.data.remote;

import android.content.Context;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class LedgerSyncService_Factory implements Factory<LedgerSyncService> {
  private final Provider<Context> contextProvider;

  public LedgerSyncService_Factory(Provider<Context> contextProvider) {
    this.contextProvider = contextProvider;
  }

  @Override
  public LedgerSyncService get() {
    return newInstance(contextProvider.get());
  }

  public static LedgerSyncService_Factory create(Provider<Context> contextProvider) {
    return new LedgerSyncService_Factory(contextProvider);
  }

  public static LedgerSyncService newInstance(Context context) {
    return new LedgerSyncService(context);
  }
}
