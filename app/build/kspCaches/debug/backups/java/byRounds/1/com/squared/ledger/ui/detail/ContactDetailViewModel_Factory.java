package com.squared.ledger.ui.detail;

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
public final class ContactDetailViewModel_Factory implements Factory<ContactDetailViewModel> {
  private final Provider<LedgerRepository> repositoryProvider;

  private final Provider<SavedStateHandle> savedStateHandleProvider;

  public ContactDetailViewModel_Factory(Provider<LedgerRepository> repositoryProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    this.repositoryProvider = repositoryProvider;
    this.savedStateHandleProvider = savedStateHandleProvider;
  }

  @Override
  public ContactDetailViewModel get() {
    return newInstance(repositoryProvider.get(), savedStateHandleProvider.get());
  }

  public static ContactDetailViewModel_Factory create(Provider<LedgerRepository> repositoryProvider,
      Provider<SavedStateHandle> savedStateHandleProvider) {
    return new ContactDetailViewModel_Factory(repositoryProvider, savedStateHandleProvider);
  }

  public static ContactDetailViewModel newInstance(LedgerRepository repository,
      SavedStateHandle savedStateHandle) {
    return new ContactDetailViewModel(repository, savedStateHandle);
  }
}
