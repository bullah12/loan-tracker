package com.squared.ledger.ui.quickadd;

import androidx.lifecycle.SavedStateHandle;
import com.squared.ledger.data.repository.LedgerRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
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
public final class QuickAddViewModel_Factory implements Factory<QuickAddViewModel> {
  private final Provider<LedgerRepository> repositoryProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public QuickAddViewModel_Factory(Provider<LedgerRepository> repositoryProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.repositoryProvider = repositoryProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public QuickAddViewModel get() {
    return newInstance(repositoryProvider.get(), savedStateHandleProvider.get());
  }

  public static QuickAddViewModel_Factory create(Provider<LedgerRepository> repositoryProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new QuickAddViewModel_Factory(repositoryProvider, savedStateHandleProvider);
  }

  public static QuickAddViewModel newInstance(LedgerRepository repository,
      SavedStateHandle savedStateHandle) {
    return new QuickAddViewModel(repository, savedStateHandle);
  }
}
